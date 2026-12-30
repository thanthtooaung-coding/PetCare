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
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.Date;
import java.util.Objects;

public class TaskAdapter extends ListAdapter<CareTask, TaskAdapter.Holder> {
    public interface Listener {
        void onOpen(CareTask task);

        void onToggle(CareTask task, boolean completed);
    }

    private final Listener listener;

    public TaskAdapter(Listener listener) {
        super(new DiffUtil.ItemCallback<CareTask>() {
            @Override
            public boolean areItemsTheSame(@NonNull CareTask a, @NonNull CareTask b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull CareTask a, @NonNull CareTask b) {
                return a.isCompleted() == b.isCompleted()
                        && Objects.equals(a.getTitle(), b.getTitle())
                        && Objects.equals(a.getPetName(), b.getPetName())
                        && Objects.equals(a.getDueAt(), b.getDueAt())
                        && Objects.equals(a.getCategory(), b.getCategory())
                        && Objects.equals(a.getPriority(), b.getPriority());
            }
        });
        this.listener = listener;
    }

    public CareTask taskAt(int position) {
        return getItem(position);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        bind(h, getItem(position), listener);
    }

    /** Shared with the schedule, so a task looks the same in every list. */
    static void bind(Holder h, CareTask t, Listener listener) {
        Context c = h.itemView.getContext();
        TaskStatus status = TaskStatus.of(t, new Date());
        h.title.setText(t.getTitle());
        com.elysha.petcare.ui.common.CategoryStyle.apply(h.icon, t.getCategory());
        ((com.google.android.material.card.MaterialCardView) h.itemView).setCardBackgroundColor(
                androidx.core.content.ContextCompat.getColor(c, t.isCompleted() ? R.color.success_container : R.color.card));
        h.title.setPaintFlags(t.isCompleted()
                ? h.title.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                : h.title.getPaintFlags() & ~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        h.subtitle.setText(c.getString(R.string.task_subtitle_fmt, t.getPetName() == null ? "" : t.getPetName(),
                c.getString(Choices.categoryLabel(t.getCategory()))));
        h.due.setText(UiUtils.formatDateTime(c, t.getDueAt()));
        com.elysha.petcare.ui.common.StatusStyle.apply(h.status, status);
        h.status.setVisibility(View.VISIBLE);
        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(t.isCompleted());
        h.check.setOnClickListener(v -> {
            if (h.check.isChecked()) com.elysha.petcare.ui.common.Motion.pop(h.itemView);
            listener.onToggle(t, h.check.isChecked());
        });
        h.itemView.setOnClickListener(v -> listener.onOpen(t));
        h.itemView.setContentDescription(c.getString(R.string.task_cd_fmt, t.getTitle(), UiUtils.statusLabel(c, status)));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCheckBox check;
        final TextView title;
        final TextView subtitle;
        final TextView due;
        final TextView status;
        final android.widget.ImageView icon;

        Holder(View v) {
            super(v);
            check = v.findViewById(R.id.check_done);
            title = v.findViewById(R.id.task_title);
            subtitle = v.findViewById(R.id.task_subtitle);
            due = v.findViewById(R.id.task_due);
            status = v.findViewById(R.id.task_status);
            icon = v.findViewById(R.id.task_icon);
        }
    }
}
