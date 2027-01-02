package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.schedule.ScheduleRow;
import com.elysha.petcare.ui.common.CategoryStyle;
import com.elysha.petcare.ui.common.StatusStyle;
import com.elysha.petcare.utils.UiUtils;

import java.util.Date;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class RoutineAgendaAdapter extends ListAdapter<ScheduleRow, RoutineAgendaAdapter.Holder> {
    private final Consumer<ScheduleRow> open;
    private final BiConsumer<CareTask, Boolean> complete;

    RoutineAgendaAdapter(Consumer<ScheduleRow> open, BiConsumer<CareTask, Boolean> complete) {
        super(new DiffUtil.ItemCallback<ScheduleRow>() {
            @Override public boolean areItemsTheSame(@NonNull ScheduleRow a, @NonNull ScheduleRow b) {
                return a.key().equals(b.key());
            }

            @Override public boolean areContentsTheSame(@NonNull ScheduleRow a, @NonNull ScheduleRow b) {
                // The overdue label also depends on the clock.
                return false;
            }
        });
        this.open = open;
        this.complete = complete;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_routine_agenda, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        ScheduleRow row = getItem(position);
        CareTask task = row.task;
        Context c = h.itemView.getContext();
        CategoryStyle.apply(h.itemView.findViewById(R.id.routine_icon), task.getCategory());
        h.title.setText(task.getTitle());
        h.detail.setText(c.getString(R.string.routine_day_label, task.getPetName(), UiUtils.formatTime(c, task.getDueAt())));
        boolean planned = row.type == ScheduleRow.Type.PLANNED;
        h.check.setVisibility(planned ? View.GONE : View.VISIBLE);
        if (planned) {
            StatusStyle.show(h.status, c.getString(R.string.schedule_planned), R.drawable.ic_event,
                    R.color.primary_container, R.color.on_primary_container);
        } else {
            StatusStyle.apply(h.status, TaskStatus.of(task, new Date()));
            h.check.setContentDescription(c.getString(R.string.routine_check_cd, task.getTitle()));
            h.check.setChecked(task.isCompleted());
            h.check.setOnClickListener(v -> complete.accept(task, h.check.isChecked()));
        }
        h.itemView.setOnClickListener(v -> open.accept(row));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title, detail, status;
        final CheckBox check;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.agenda_title);
            detail = v.findViewById(R.id.agenda_detail);
            status = v.findViewById(R.id.agenda_status);
            check = v.findViewById(R.id.agenda_check);
        }
    }
}
