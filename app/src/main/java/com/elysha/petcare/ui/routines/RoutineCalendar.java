package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.schedule.SchedulePeriod;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

final class RoutineCalendar {
    private final View root;
    private final Context context;
    private final LinearLayout dates;
    private final Consumer<LocalDate> select;

    RoutineCalendar(View root, Consumer<LocalDate> select) {
        this.root = root;
        context = root.getContext();
        this.select = select;
        dates = root.findViewById(R.id.routine_dates);
        for (int i = 0; i < 7; i++) {
            LayoutInflater.from(context).inflate(R.layout.routine_date, dates, true);
        }
    }

    void clear(LocalDate day) {
        text(R.id.routine_month, day.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())));
        text(R.id.routine_agenda_label, "");
        for (LocalDate date : new SchedulePeriod(SchedulePeriod.Mode.WEEK, day).days()) {
            bindDate(ScheduleRow.day(date, 0, 0), day);
        }
    }

    List<ScheduleRow> show(List<ScheduleRow> week, LocalDate day, boolean calendar, Date now) {
        List<ScheduleRow> agenda = new ArrayList<>();
        int done = 0;
        for (ScheduleRow row : week) {
            if (row.type == ScheduleRow.Type.DAY && calendar) bindDate(row, day);
            if (!row.day.equals(day)) continue;
            if (row.task != null) agenda.add(row);
            if (row.type == ScheduleRow.Type.DAY) done = row.done;
        }
        String score = context.getString(R.string.schedule_done_fmt, done, agenda.size());
        String label = day.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()));
        if (calendar) {
            text(R.id.routine_month, day.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault())));
            text(R.id.routine_agenda_label, agenda.isEmpty() ? label : context.getString(R.string.routine_day_label, label, score));
        } else {
            text(R.id.routine_today, context.getString(R.string.schedule_today_fmt,
                    day.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))));
            text(R.id.routine_score, agenda.isEmpty() ? context.getString(R.string.routine_none_today) : score);
            LinearProgressIndicator progress = root.findViewById(R.id.routine_progress);
            progress.setVisibility(agenda.isEmpty() ? View.GONE : View.VISIBLE);
            progress.setProgressCompat(100 * done / Math.max(1, agenda.size()), true);
            String next = context.getString(agenda.isEmpty() ? R.string.routine_open_day : R.string.routine_all_done);
            for (ScheduleRow row : agenda) {
                CareTask t = row.task;
                if (t.isCompleted()) continue;
                next = t.getDueAt().before(now) ? context.getString(R.string.routine_late, t.getTitle())
                        : context.getString(R.string.routine_due, t.getTitle(), UiUtils.formatTime(context, t.getDueAt()));
                break;
            }
            text(R.id.routine_next, next);
        }
        return agenda;
    }

    private void text(int id, String value) {
        ((TextView) root.findViewById(id)).setText(value);
    }

    private void bindDate(ScheduleRow row, LocalDate day) {
        LocalDate date = row.day;
        View cell = dates.getChildAt(date.getDayOfWeek().getValue() - 1);
        boolean selected = day.equals(date);
        boolean today = date.equals(LocalDate.now());
        int background = selected ? R.color.primary : today ? R.color.primary_container : R.color.surface_container;
        int ink = ContextCompat.getColor(context, selected ? R.color.on_primary
                : today ? R.color.on_primary_container : R.color.on_surface);
        cell.setBackgroundTintList(ContextCompat.getColorStateList(context, background));
        TextView name = cell.findViewById(R.id.day_name);
        TextView number = cell.findViewById(R.id.day_number);
        name.setText(date.getDayOfWeek().getDisplayName(TextStyle.NARROW, Locale.getDefault()));
        number.setText(String.valueOf(date.getDayOfMonth()));
        name.setTextColor(ink);
        number.setTextColor(ink);
        View dot = cell.findViewById(R.id.day_dot);
        dot.setVisibility(row.total == 0 ? View.INVISIBLE : View.VISIBLE);
        dot.setBackgroundTintList(ColorStateList.valueOf(selected ? ink : ContextCompat.getColor(context, R.color.primary)));
        cell.setContentDescription(context.getString(R.string.routine_day_cd,
                date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                context.getString(R.string.schedule_done_fmt, row.done, row.total)));
        cell.setSelected(selected);
        cell.setOnClickListener(v -> select.accept(date));
    }
}
