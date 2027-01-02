package com.elysha.petcare.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.cloud.CloudinaryClient;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;

/**
 * Loads pet photos from their Cloudinary URL off the main thread. Requests ask the CDN for a small rendition;
 * results are kept in memory, and the process-wide HTTP response cache (installed in PetCareApp) keeps them on disk.
 */
public class ImageLoader {
    private final ExecutorService executor;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> cache;

    public ImageLoader(ExecutorService executor) {
        this.executor = executor;
        int bytes = (int) (Runtime.getRuntime().maxMemory() / 16);
        this.cache = new LruCache<String, Bitmap>(bytes) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };
    }

    /** Shows the photo, or the paw placeholder if there is none or it cannot be loaded. */
    public void load(ImageView view, String url, int targetPx) {
        load(view, url, targetPx, R.drawable.ic_pet_placeholder);
    }

    /** Species artwork stays visible until a real photo is ready, including on offline reads. */
    public void loadPet(ImageView view, String url, int targetPx, String species) {
        load(view, url, targetPx, petPlaceholder(species));
    }

    private static int petPlaceholder(String species) {
        if (species == null) return R.drawable.ic_pet_placeholder;
        return switch (species) {
            case "Dog" -> R.drawable.avatar_dog;
            case "Cat" -> R.drawable.avatar_cat;
            case "Bird" -> R.drawable.avatar_bird;
            case "Rabbit" -> R.drawable.avatar_rabbit;
            case "Fish" -> R.drawable.avatar_fish;
            case "Reptile" -> R.drawable.avatar_reptile;
            case "Small pet" -> R.drawable.avatar_small_pet;
            default -> R.drawable.ic_pet_placeholder;
        };
    }

    private void load(ImageView view, String url, int targetPx, int placeholder) {
        view.setTag(R.id.image_loader_tag, url);
        if (url == null || url.isEmpty()) {
            showPlaceholder(view, placeholder);
            return;
        }
        String key = url + "@" + targetPx;
        Bitmap cached = cache.get(key);
        if (cached != null) {
            view.setImageBitmap(cached);
            view.setPadding(0, 0, 0, 0);
            return;
        }
        showPlaceholder(view, placeholder);
        executor.execute(() -> {
            Bitmap bmp = download(CloudinaryClient.thumbUrl(url, targetPx));
            if (bmp != null) cache.put(key, bmp);
            main.post(() -> {
                if (!url.equals(view.getTag(R.id.image_loader_tag))) return;
                if (bmp != null) {
                    view.setImageBitmap(bmp);
                    view.setPadding(0, 0, 0, 0);
                } else {
                    showPlaceholder(view, placeholder);
                }
            });
        });
    }

    private static Bitmap download(String url) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            if (c.getResponseCode() != 200) return null;
            try (InputStream in = c.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                byte[] data = out.toByteArray();
                return BitmapFactory.decodeByteArray(data, 0, data.length);
            }
        } catch (java.io.IOException | RuntimeException | OutOfMemoryError e) {
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private void showPlaceholder(ImageView view, int placeholder) {
        view.setImageResource(placeholder);
        view.setPadding(0, 0, 0, 0);
    }

    public void clearMemory() {
        cache.evictAll();
    }
}
