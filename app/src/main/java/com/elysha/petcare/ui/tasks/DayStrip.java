package com.elysha.petcare.ui.tasks;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.elysha.petcare.R;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.color.MaterialColors;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Monday to Sunday above the schedule. In the daily view a tap opens that day, in the weekly view it jumps to it. */
final class DayStrip {
    private DayStrip() {
    }

    /** {@code rows} may be null: then no day gets a dot (the daily view only knows the tasks of one day). */
    static void show(ViewGroup strip, LocalDate selected, List<ScheduleRow> rows, Consumer<LocalDate> onPick) {
        Context c = strip.getContext();
        if (strip.getChildCount() == 0) {
            for (int i = 0; i < 7; i++) LayoutInflater.from(c).inflate(R.layout.view_schedule_day, strip);
        }
        Map<LocalDate, Integer> totals = new HashMap<>();
        if (rows != null) for (ScheduleRow r : rows) if (r.type == ScheduleRow.Type.DAY) totals.put(r.day, r.total);
        LocalDate monday = selected.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            boolean on = day.equals(selected);
            int total = totals.getOrDefault(day, 0);
            View cell = strip.getChildAt(i);
            ((TextView) cell.findViewById(R.id.strip_name)).setText(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            TextView number = cell.findViewById(R.id.strip_number);
            number.setText(String.valueOf(day.getDayOfMonth()));
            number.setBackgroundResource(on ? R.drawable.bg_day_done : day.equals(today) ? R.drawable.bg_day_open : 0);
            number.setTextColor(MaterialColors.getColor(number, on ? com.google.android.material.R.attr.colorOnPrimary : com.google.android.material.R.attr.colorOnSurface));
            cell.findViewById(R.id.strip_dot).setVisibility(total > 0 ? View.VISIBLE : View.INVISIBLE);
            cell.setSelected(on);
            cell.setContentDescription(rows == null ? UiUtils.formatWeekday(day)
                    : c.getResources().getQuantityString(R.plurals.schedule_day_cd, total, UiUtils.formatWeekday(day), total));
            cell.setOnClickListener(v -> onPick.accept(day));
        }
    }
}
