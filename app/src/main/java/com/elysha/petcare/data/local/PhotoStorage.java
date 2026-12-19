package com.elysha.petcare.data.local;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import java.util.UUID;

/**
 * Pet photos live in the app's private storage (filesDir/pet_photos). Only the relative path is
 * stored in Firestore, so photos are device-specific and are not synchronised.
 */
public class PhotoStorage {
    public static final String DIR = "pet_photos";
    public static final String THUMB_DIR = "thumbs";
    private static final int MAX_EDGE_PX = 1280;
    private static final int JPEG_QUALITY = 85;

    private final Context context;

    public PhotoStorage(Context context) {
        this.context = context.getApplicationContext();
    }

    private File photoDir() {
        File d = new File(context.getFilesDir(), DIR);
        if (!d.exists() && !d.mkdirs()) {
            // directory may have been created concurrently
        }
        return d;
    }

    private File thumbDir() {
        File d = new File(context.getCacheDir(), THUMB_DIR);
        if (!d.exists() && !d.mkdirs()) {
            // ignore
        }
        return d;
    }

    /**
     * Copies a picked image into private storage, scaled down so a huge photo never has to be held
     * in memory at full size. Blocking: call from a background thread.
     *
     * @return the relative path to store in Firestore
     */
    public String importPhoto(Uri source) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = resolver.openInputStream(source)) {
            if (in == null) throw new IOException("Cannot open image");
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw new IOException("Not a readable image");

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_EDGE_PX);
        Bitmap bitmap;
        try (InputStream in = resolver.openInputStream(source)) {
            if (in == null) throw new IOException("Cannot open image");
            bitmap = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bitmap == null) throw new IOException("Image could not be decoded");

        String relative = DIR + "/" + UUID.randomUUID() + ".jpg";
        File out = new File(context.getFilesDir(), relative);
        File parent = out.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            // ignore: FileOutputStream will fail below if it truly cannot be created
        }
        try (FileOutputStream fos = new FileOutputStream(out)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)) {
                throw new IOException("Could not save image");
            }
        } catch (IOException e) {
            //noinspection ResultOfMethodCallIgnored
            out.delete();
            throw e;
        } finally {
            bitmap.recycle();
        }
        return relative;
    }

    /** Resolves a stored relative path safely; null if it would escape the photo directory. */
    public File resolve(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) return null;
        try {
            File base = photoDir().getCanonicalFile();
            File f = new File(context.getFilesDir(), relativePath).getCanonicalFile();
            return f.getPath().startsWith(base.getPath() + File.separator) ? f : null;
        } catch (IOException e) {
            return null;
        }
    }

    public boolean exists(String relativePath) {
        File f = resolve(relativePath);
        return f != null && f.isFile();
    }

    public void delete(String relativePath) {
        File f = resolve(relativePath);
        if (f != null && f.exists() && !f.delete()) {
            f.deleteOnExit();
        }
        if (relativePath != null) {
            File t = thumbFile(relativePath, 0);
            File[] thumbs = thumbDir().listFiles();
            if (thumbs != null) {
                String prefix = t.getName().substring(0, t.getName().lastIndexOf('_') + 1);
                for (File th : thumbs) {
                    if (th.getName().startsWith(prefix)) //noinspection ResultOfMethodCallIgnored
                        th.delete();
                }
            }
        }
    }

    /**
     * Decodes a small version of the photo. Never loads the full-size file. Returns null when the
     * file is missing or corrupted. Blocking: call from a background thread.
     */
    public Bitmap loadScaled(String relativePath, int targetPx) {
        File f = resolve(relativePath);
        if (f == null || !f.isFile()) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, targetPx);
            return BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
        } catch (RuntimeException | OutOfMemoryError e) {
            return null;
        }
    }

    private File thumbFile(String relativePath, int px) {
        return new File(thumbDir(), Integer.toHexString(relativePath.hashCode()) + "_" + px + ".jpg");
    }

    /** Removes cached thumbnails and photo files that no pet references any more. */
    public int clearCache(Set<String> referencedPaths) {
        int removed = 0;
        File[] thumbs = thumbDir().listFiles();
        if (thumbs != null) {
            for (File t : thumbs) if (t.delete()) removed++;
        }
        File[] photos = photoDir().listFiles();
        if (photos != null) {
            for (File p : photos) {
                String rel = DIR + "/" + p.getName();
                if (referencedPaths == null || !referencedPaths.contains(rel)) {
                    if (p.delete()) removed++;
                }
            }
        }
        return removed;
    }

    /** Powers-of-two sample size so the longest edge ends up at least {@code targetPx}. */
    public static int sampleSize(int width, int height, int targetPx) {
        int size = 1;
        int longest = Math.max(width, height);
        while (longest / (size * 2) >= targetPx) size *= 2;
        return size;
    }
}
