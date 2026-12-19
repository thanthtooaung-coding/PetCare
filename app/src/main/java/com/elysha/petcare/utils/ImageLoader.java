package com.elysha.petcare.utils;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.local.PhotoStorage;

import java.util.concurrent.ExecutorService;

/** Loads pet photos off the main thread with a small in-memory cache. */
public class ImageLoader {
    private final PhotoStorage storage;
    private final ExecutorService executor;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final LruCache<String, Bitmap> cache;

    public ImageLoader(PhotoStorage storage, ExecutorService executor) {
        this.storage = storage;
        this.executor = executor;
        int bytes = (int) (Runtime.getRuntime().maxMemory() / 16);
        this.cache = new LruCache<String, Bitmap>(bytes) {
            @Override
            protected int sizeOf(String key, Bitmap value) {
                return value.getByteCount();
            }
        };
    }

    /** Shows the photo, or the paw placeholder if there is none or it cannot be read. */
    public void load(ImageView view, String relativePath, int targetPx) {
        view.setTag(R.id.image_loader_tag, relativePath);
        if (relativePath == null || relativePath.isEmpty()) {
            showPlaceholder(view);
            return;
        }
        String key = relativePath + "@" + targetPx;
        Bitmap cached = cache.get(key);
        if (cached != null) {
            view.setImageBitmap(cached);
            view.setPadding(0, 0, 0, 0);
            return;
        }
        showPlaceholder(view);
        executor.execute(() -> {
            Bitmap bmp = storage.loadScaled(relativePath, targetPx);
            if (bmp != null) cache.put(key, bmp);
            main.post(() -> {
                if (!relativePath.equals(view.getTag(R.id.image_loader_tag))) return;
                if (bmp != null) {
                    view.setImageBitmap(bmp);
                    view.setPadding(0, 0, 0, 0);
                } else {
                    showPlaceholder(view);
                }
            });
        });
    }

    private void showPlaceholder(ImageView view) {
        view.setImageResource(R.drawable.ic_pets);
        int pad = (int) (view.getResources().getDisplayMetrics().density * 12);
        view.setPadding(pad, pad, pad, pad);
    }

    public void clearMemory() {
        cache.evictAll();
    }
}
