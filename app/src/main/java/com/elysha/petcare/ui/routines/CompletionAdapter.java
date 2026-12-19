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
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.utils.UiUtils;

import java.util.Objects;

/** Used for routine history and the dashboard's recent activity. */
public class CompletionAdapter extends ListAdapter<TaskCompletion, CompletionAdapter.Holder> {
    public CompletionAdapter() {
        super(new DiffUtil.ItemCallback<TaskCompletion>() {
            @Override
            public boolean areItemsTheSame(@NonNull TaskCompletion a, @NonNull TaskCompletion b) {
                return Objects.equals(a.getId(), b.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull TaskCompletion a, @NonNull TaskCompletion b) {
                return Objects.equals(a.getCompletedAt(), b.getCompletedAt()) && Objects.equals(a.getTitle(), b.getTitle());
            }
        });
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_completion, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        TaskCompletion t = getItem(position);
        Context c = h.itemView.getContext();
        h.title.setText(t.getTitle());
        String pet = t.getPetName() == null ? "" : t.getPetName();
        h.detail.setText(c.getString(R.string.completion_detail_fmt, pet, UiUtils.formatDateTime(c, t.getCompletedAt())));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView detail;

        Holder(View v) {
            super(v);
            title = v.findViewById(R.id.completion_title);
            detail = v.findViewById(R.id.completion_detail);
        }
    }
}
