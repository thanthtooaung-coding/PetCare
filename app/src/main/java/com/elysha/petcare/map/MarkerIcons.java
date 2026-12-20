package com.elysha.petcare.map;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.elysha.petcare.data.model.PlaceCategory;

/** Draws the category pins used on the map: a coloured teardrop with a white ring and the category icon. */
public final class MarkerIcons {
    private MarkerIcons() {
    }

    public static String imageName(PlaceCategory c) {
        return "pin-" + c.name();
    }

    public static Bitmap create(Context context, PlaceCategory category) {
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        float d = dm.density;
        int w = Math.round(46 * d);
        int h = Math.round(58 * d);
        Bitmap bmp = Bitmap.createBitmap(dm, w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        float cx = w / 2f;
        float r = 19 * d;
        float cy = 2.5f * d + r + 1.5f * d;
        Path pin = new Path();
        pin.addCircle(cx, cy, r, Path.Direction.CW);
        Path tail = new Path();
        tail.moveTo(cx - 10 * d, cy + r * 0.72f);
        tail.lineTo(cx, h - 2f * d);
        tail.lineTo(cx + 10 * d, cy + r * 0.72f);
        tail.close();
        pin.op(tail, Path.Op.UNION);

        Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(4 * d);
        ring.setStrokeJoin(Paint.Join.ROUND);
        ring.setColor(Color.WHITE);
        canvas.drawPath(pin, ring);
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(ContextCompat.getColor(context, category.color));
        canvas.drawPath(pin, fill);

        Drawable icon = ContextCompat.getDrawable(context, category.icon);
        if (icon != null) {
            icon = DrawableCompat.wrap(icon.mutate());
            DrawableCompat.setTint(icon, Color.WHITE);
            int s = Math.round(22 * d);
            icon.setBounds(Math.round(cx - s / 2f), Math.round(cy - s / 2f), Math.round(cx + s / 2f), Math.round(cy + s / 2f));
            icon.draw(canvas);
        }
        return bmp;
    }
}
