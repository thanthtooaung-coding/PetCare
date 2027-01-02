package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.schedule.RoutineHistory;
import com.elysha.petcare.ui.common.StatusStyle;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.color.MaterialColors;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

/** Shows completions, week strips or month summaries. */
class HistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<?> rows = new ArrayList<>();

    @android.annotation.SuppressLint("NotifyDataSetChanged") // switching between days and weeks replaces every row
    void show(List<?> rows) {
        this.rows = rows;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() { return rows.size(); }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof TaskCompletion ? R.layout.item_history_entry : R.layout.item_history_week;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new RecyclerView.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false)) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int position) {
        View v = h.itemView;
        Context c = v.getContext();
        LocalDate today = LocalDate.now();
        if (rows.get(position) instanceof TaskCompletion) {
            TaskCompletion t = (TaskCompletion) rows.get(position);
            LocalDate day = DateUtils.toLocalDate(t.getCompletedAt(), ZoneId.systemDefault());
            ((TextView) v.findViewById(R.id.history_day)).setText(day.equals(today) ? c.getString(R.string.stat_today)
                    : day.equals(today.minusDays(1)) ? c.getString(R.string.history_yesterday)
                    : day.getYear() == today.getYear() ? UiUtils.formatWeekday(day) : UiUtils.formatDay(day));
            v.findViewById(R.id.rail_above).setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
            v.findViewById(R.id.rail_below).setVisibility(position == rows.size() - 1 ? View.INVISIBLE : View.VISIBLE);
            StatusStyle.apply(v.findViewById(R.id.history_status), TaskStatus.COMPLETED);
            String done = UiUtils.formatTime(c, t.getCompletedAt());
            ((TextView) v.findViewById(R.id.history_time)).setText(t.getDueAt() == null ? c.getString(R.string.history_time_fmt, done)
                    : c.getString(R.string.history_times_fmt, done, UiUtils.formatTime(c, t.getDueAt())));
            return;
        }
        if (rows.get(position) instanceof RoutineHistory.Month) {
            RoutineHistory.Month month = (RoutineHistory.Month) rows.get(position);
            v.findViewById(R.id.week_strip).setVisibility(View.GONE);
            ((TextView) v.findViewById(R.id.week_label)).setText(month.month.format(
                    DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())));
            String total = c.getResources().getQuantityString(R.plurals.history_total, month.completed(), month.completed());
            ((TextView) v.findViewById(R.id.week_count)).setText(total + "\n"
                    + c.getString(R.string.routine_history_days, month.distinctDays()));
            return;
        }
        v.findViewById(R.id.week_strip).setVisibility(View.VISIBLE);
        RoutineHistory.Week w = (RoutineHistory.Week) rows.get(position);
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        ((TextView) v.findViewById(R.id.week_label)).setText(w.monday.equals(monday) ? c.getString(R.string.history_this_week)
                : w.monday.equals(monday.minusDays(7)) ? c.getString(R.string.history_last_week)
                : c.getString(R.string.schedule_range_fmt, UiUtils.formatDay(w.monday), UiUtils.formatDay(w.monday.plusDays(6))));
        ((TextView) v.findViewById(R.id.week_count)).setText(c.getResources().getQuantityString(R.plurals.history_week_count, w.count, w.count));
        WeekStrip.show(v.findViewById(R.id.week_strip), w, MaterialColors.getColor(v, com.google.android.material.R.attr.colorOnSurfaceVariant));
    }
}
