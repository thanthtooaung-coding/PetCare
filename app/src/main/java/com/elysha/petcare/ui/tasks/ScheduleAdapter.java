package com.elysha.petcare.ui.tasks;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.color.MaterialColors;

import java.time.LocalDate;
import java.util.Objects;

/** Rows of the daily and weekly schedule: day headers and the same task cards as in the task list. */
class ScheduleAdapter extends ListAdapter<ScheduleRow, RecyclerView.ViewHolder> {
    interface Listener extends TaskAdapter.Listener {
        void onOpenRoutine(String routineId);
    }

    private final Listener listener;

    ScheduleAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<ScheduleRow>() {
            @Override
            public boolean areItemsTheSame(@NonNull ScheduleRow a, @NonNull ScheduleRow b) {
                return a.key().equals(b.key());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ScheduleRow a, @NonNull ScheduleRow b) {
                if (a.type != b.type || a.total != b.total || a.done != b.done) return false;
                CareTask x = a.task;
                CareTask y = b.task;
                return x == null || (x.isCompleted() == y.isCompleted() && Objects.equals(x.getTitle(), y.getTitle())
                        && Objects.equals(x.getPetName(), y.getPetName()) && Objects.equals(x.getDueAt(), y.getDueAt())
                        && Objects.equals(x.getCategory(), y.getCategory()));
            }
        });
        this.listener = listener;
    }

    /** Null for a header and for a routine occurrence without a task: those can't be swiped. */
    CareTask taskAt(int position) {
        ScheduleRow row = getItem(position);
        return row.type == ScheduleRow.Type.TASK ? row.task : null;
    }

    @Override
    public int getItemViewType(int position) {
        ScheduleRow.Type t = getItem(position).type;
        return t == ScheduleRow.Type.TASK || t == ScheduleRow.Type.PLANNED ? R.layout.item_task
                : t == ScheduleRow.Type.DAY ? R.layout.item_schedule_day : R.layout.item_schedule_nothing;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false);
        return viewType == R.layout.item_task ? new TaskAdapter.Holder(v) : new RecyclerView.ViewHolder(v) { };
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int position) {
        ScheduleRow row = getItem(position);
        Context c = h.itemView.getContext();
        if (row.type == ScheduleRow.Type.DAY) {
            boolean today = row.day.equals(LocalDate.now());
            TextView label = h.itemView.findViewById(R.id.day_label);
            label.setText(today ? c.getString(R.string.schedule_today_fmt, UiUtils.formatWeekday(row.day)) : UiUtils.formatWeekday(row.day));
            label.setTextColor(MaterialColors.getColor(label, today
                    ? androidx.appcompat.R.attr.colorPrimary : com.google.android.material.R.attr.colorOnSurface));
            ((TextView) h.itemView.findViewById(R.id.day_count)).setText(row.total == 0 ? ""
                    : c.getString(R.string.schedule_done_fmt, row.done, row.total));
            return;
        }
        if (row.type == ScheduleRow.Type.NOTHING) return;
        TaskAdapter.Holder t = (TaskAdapter.Holder) h;
        TaskAdapter.bind(t, row.task, listener);
        t.due.setText(UiUtils.formatTime(c, row.task.getDueAt())); // the day is in the header
        boolean planned = row.type == ScheduleRow.Type.PLANNED;
        t.check.setVisibility(planned ? View.INVISIBLE : View.VISIBLE);
        if (planned) {
            com.elysha.petcare.ui.common.StatusStyle.show(t.status, c.getString(R.string.schedule_planned), R.drawable.ic_routines,
                    R.color.secondary_container, R.color.on_secondary_container);
            h.itemView.setContentDescription(c.getString(R.string.task_cd_fmt, row.task.getTitle(), c.getString(R.string.schedule_planned)));
            h.itemView.setOnClickListener(v -> listener.onOpenRoutine(row.task.getRoutineId()));
        }
    }
}
