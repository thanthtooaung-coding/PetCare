package com.elysha.petcare.data.cloud;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Scales a picked image down and encodes it as JPEG before it is uploaded. Blocking. */
public final class PhotoCodec {
    private static final int MAX_EDGE_PX = 1280;
    private static final int JPEG_QUALITY = 85;

    private PhotoCodec() {
    }

    public static byte[] toUploadJpeg(Context context, Uri source) throws IOException {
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
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) throw new IOException("Could not encode image");
            return out.toByteArray();
        } finally {
            bitmap.recycle();
        }
    }

    /** Powers-of-two sample size so the longest edge ends up at least {@code targetPx}. */
    public static int sampleSize(int width, int height, int targetPx) {
        int size = 1;
        int longest = Math.max(width, height);
        while (longest / (size * 2) >= targetPx) size *= 2;
        return size;
    }
}
