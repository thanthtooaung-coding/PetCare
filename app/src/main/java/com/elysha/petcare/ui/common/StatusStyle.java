package com.elysha.petcare.ui.common;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.widget.TextView;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.utils.UiUtils;

/** The small status label: always an icon and a word, so the colour is never the only sign. */
public final class StatusStyle {
    private StatusStyle() {
    }

    public static void apply(TextView label, TaskStatus status) {
        String text = UiUtils.statusLabel(label.getContext(), status);
        switch (status) {
            case COMPLETED:
                show(label, text, R.drawable.ic_check, R.color.success, R.color.on_success);
                break;
            case OVERDUE:
                show(label, text, R.drawable.ic_allergy, R.color.error_container, R.color.on_error_container);
                break;
            default:
                show(label, text, R.drawable.ic_schedule, R.color.warning_container, R.color.on_warning_container);
        }
    }

    public static void show(TextView label, CharSequence text, int icon, int background, int ink) {
        int color = ContextCompat.getColor(label.getContext(), ink);
        int size = Math.round(14 * label.getResources().getDisplayMetrics().density);
        Drawable d = AppCompatResources.getDrawable(label.getContext(), icon).mutate();
        d.setTint(color);
        d.setBounds(0, 0, size, size);
        label.setText(text);
        label.setTextColor(color);
        label.setCompoundDrawablesRelative(d, null, null, null);
        label.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(label.getContext(), background)));
    }
}
