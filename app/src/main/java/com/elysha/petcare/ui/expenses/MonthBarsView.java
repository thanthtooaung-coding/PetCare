package com.elysha.petcare.ui.expenses;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.google.android.material.color.MaterialColors;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongFunction;

/** Spending per month as bars in one colour; the current month is stronger. The amount is written on every bar. */
public class MonthBarsView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp = getResources().getDisplayMetrics().density;
    private Map<YearMonth, Long> data = new LinkedHashMap<>();
    private LongFunction<String> label = String::valueOf;

    public MonthBarsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        text.setTypeface(getResources().getFont(R.font.jakarta));
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);
    }

    /** {@code shortLabel} writes an amount for above a bar, {@code fullLabel} for screen readers. */
    void show(Map<YearMonth, Long> data, LongFunction<String> shortLabel, LongFunction<String> fullLabel) {
        this.data = data;
        this.label = shortLabel;
        List<String> spoken = new ArrayList<>();
        for (Map.Entry<YearMonth, Long> e : data.entrySet()) {
            spoken.add(name(e.getKey(), TextStyle.FULL) + ": " + fullLabel.apply(e.getValue()));
        }
        setContentDescription(getContext().getString(R.string.exp_chart_cd, String.join(", ", spoken)));
        invalidate();
    }

    private static String name(YearMonth m, TextStyle style) {
        return m.getMonth().getDisplayName(style, Locale.getDefault());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (data.isEmpty()) return;
        long max = 1;
        for (long v : data.values()) max = Math.max(max, v);
        float line = text.getFontSpacing();
        float top = line + 6 * dp;
        float base = getHeight() - line - 6 * dp;
        float slot = (float) getWidth() / data.size();
        float width = Math.min(slot * 0.55f, 48 * dp);
        int strong = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        int soft = MaterialColors.layer(MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurfaceContainer), strong, 0.45f);
        int ink = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        int muted = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant);
        int i = 0;
        for (Map.Entry<YearMonth, Long> e : data.entrySet()) {
            boolean current = i == data.size() - 1;
            float x = slot * i + slot / 2;
            long v = e.getValue();
            float h = v == 0 ? 0 : Math.max(3 * dp, (base - top) * v / max);
            bar.setColor(current ? strong : soft);
            float r = Math.min(10 * dp, h);
            Path p = new Path();
            p.addRoundRect(new RectF(x - width / 2, base - h, x + width / 2, base), new float[]{r, r, r, r, 0, 0, 0, 0}, Path.Direction.CW);
            canvas.drawPath(p, bar);
            text.setColor(ink);
            text.setFakeBoldText(current);
            if (v > 0) canvas.drawText(label.apply(v), x, base - h - 5 * dp, text);
            text.setColor(muted);
            canvas.drawText(name(e.getKey(), TextStyle.SHORT), x, getHeight() - 4 * dp, text);
            i++;
        }
        bar.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutlineVariant));
        canvas.drawRect(0, base, getWidth(), base + dp, bar);
    }
}
