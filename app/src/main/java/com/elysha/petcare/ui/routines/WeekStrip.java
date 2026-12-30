package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.elysha.petcare.R;
import com.elysha.petcare.schedule.RoutineHistory;
import com.elysha.petcare.utils.UiUtils;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/** Monday to Sunday with a check on the days the routine was completed. An empty circle only means "nothing recorded". */
final class WeekStrip {
    private WeekStrip() {
    }

    static void show(ViewGroup strip, RoutineHistory.Week week, int textColor) {
        Context c = strip.getContext();
        if (strip.getChildCount() == 0) {
            for (int i = 0; i < 7; i++) LayoutInflater.from(c).inflate(R.layout.view_week_day, strip);
        }
        for (int i = 0; i < 7; i++) {
            LocalDate day = week.monday.plusDays(i);
            boolean done = week.doneOn(day);
            View cell = strip.getChildAt(i);
            TextView name = cell.findViewById(R.id.week_day_name);
            name.setText(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            name.setTextColor(textColor);
            ImageView mark = cell.findViewById(R.id.week_day_mark);
            mark.setBackgroundResource(done ? R.drawable.bg_day_done : R.drawable.bg_day_open);
            mark.setImageResource(done ? R.drawable.ic_check : 0);
            cell.setContentDescription(c.getString(done ? R.string.history_day_done_cd : R.string.history_day_open_cd, UiUtils.formatWeekday(day)));
        }
    }
}
