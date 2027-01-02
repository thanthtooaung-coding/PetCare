package com.elysha.petcare.ui.routines;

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
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.utils.ImageLoader;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Objects;

public class RoutineAdapter extends ListAdapter<CareRoutine, RoutineAdapter.Holder> {
    public interface Listener {
        void onOpen(CareRoutine routine);

        void onHistory(CareRoutine routine);

        void onDuplicate(CareRoutine routine);

        void onActiveChanged(CareRoutine routine, boolean active);
    }

    private final Listener listener;
    private final ImageLoader images;

    public RoutineAdapter(ImageLoader images, Listener listener) {
        super(new DiffUtil.ItemCallback<CareRoutine>() {
            @Override
            public boolean areItemsTheSame(@NonNull CareRoutine a, @NonNull CareRoutine b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull CareRoutine a, @NonNull CareRoutine b) {
                return a.isActive() == b.isActive() && a.isReminderEnabled() == b.isReminderEnabled()
                        && Objects.equals(a.getPriority(), b.getPriority()) && Objects.equals(a.getTitle(), b.getTitle())
                        && Objects.equals(a.getPetName(), b.getPetName())
                        && Objects.equals(a.getFrequency(), b.getFrequency())
                        && Objects.equals(a.getDaysOfWeek(), b.getDaysOfWeek())
                        && Objects.equals(a.getCategory(), b.getCategory())
                        && Objects.equals(a.getImageUrl(), b.getImageUrl())
                        && a.getHour() == b.getHour() && a.getMinute() == b.getMinute();
            }
        });
        this.images = images;
        this.listener = listener;
    }

    public static String summary(Context c, CareRoutine r) {
        String time = UiUtils.formatTime(c, r.getHour(), r.getMinute());
        if (CareRoutine.WEEKLY.equals(r.getFrequency())) {
            StringBuilder days = new StringBuilder();
            java.util.List<Long> sorted = new java.util.ArrayList<>(r.getDaysOfWeek());
            java.util.Collections.sort(sorted);
            for (Long d : sorted) {
                if (d == null || d < 1 || d > 7) continue;
                if (days.length() > 0) days.append(", ");
                days.append(DayOfWeek.of(d.intValue()).getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            }
            return c.getString(R.string.routine_weekly_fmt, days.toString(), time);
        }
        return c.getString(R.string.routine_daily_fmt, time);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_routine, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        CareRoutine r = getItem(position);
        Context c = h.itemView.getContext();
        h.title.setText(r.getTitle());
        com.elysha.petcare.ui.common.CategoryStyle.apply(h.icon, r.getCategory());
        boolean hasImage = r.getImageUrl() != null;
        h.icon.setVisibility(hasImage ? View.GONE : View.VISIBLE);
        h.image.setVisibility(hasImage ? View.VISIBLE : View.GONE);
        if (hasImage) images.load(h.image, r.getImageUrl(), 160);
        h.summary.setText(summary(c, r));
        String detail = !r.isActive() ? c.getString(R.string.routine_paused)
                : c.getString(R.string.routine_priority, c.getString(Choices.priorityLabel(r.getPriority())));
        h.pet.setText(c.getString(R.string.routine_day_label, r.getPetName(), detail));
        h.bell.setVisibility(r.isActive() && r.isReminderEnabled() ? View.VISIBLE : View.GONE);
        h.active.setContentDescription(c.getString(R.string.routine_switch_cd, r.getTitle()));
        h.duplicate.setOnClickListener(v -> listener.onDuplicate(r));
        h.active.setOnCheckedChangeListener(null);
        h.active.setChecked(r.isActive());
        h.active.setOnCheckedChangeListener((b, checked) -> listener.onActiveChanged(r, checked));
        h.history.setOnClickListener(v -> listener.onHistory(r));
        h.itemView.setOnClickListener(v -> listener.onOpen(r));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView summary;
        final TextView pet;
        final android.widget.ImageView icon;
        final android.widget.ImageView image;
        final MaterialSwitch active;
        final MaterialButton history;
        final View duplicate, bell;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.routine_title);
            summary = v.findViewById(R.id.routine_summary);
            pet = v.findViewById(R.id.routine_pet);
            icon = v.findViewById(R.id.routine_icon);
            image = v.findViewById(R.id.routine_image);
            active = v.findViewById(R.id.routine_active);
            duplicate = v.findViewById(R.id.routine_duplicate);
            bell = v.findViewById(R.id.routine_bell);
            history = v.findViewById(R.id.routine_history);
        }
    }
}
