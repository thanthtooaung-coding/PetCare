package com.elysha.petcare.ui.bin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.common.StatusStyle;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RetentionPolicy;
import com.elysha.petcare.utils.UiUtils;

import java.util.Date;
import java.util.function.Consumer;

class DeletedItemAdapter extends ListAdapter<DeletedItem, DeletedItemAdapter.Holder> {
    private final Consumer<DeletedItem> onRestore;
    private final Consumer<DeletedItem> onDelete;

    DeletedItemAdapter(Consumer<DeletedItem> onRestore, Consumer<DeletedItem> onDelete) {
        super(new DiffUtil.ItemCallback<DeletedItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull DeletedItem a, @NonNull DeletedItem b) {
                return a.key().equals(b.key());
            }

            @Override
            public boolean areContentsTheSame(@NonNull DeletedItem a, @NonNull DeletedItem b) {
                return a.name.equals(b.name) && a.deletedAt.equals(b.deletedAt);
            }
        });
        this.onRestore = onRestore;
        this.onDelete = onDelete;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_deleted, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        DeletedItem item = getItem(position);
        Context c = h.itemView.getContext();
        h.icon.setImageResource(item.type.icon);
        h.name.setText(item.name);
        String type = c.getString(item.type.label);
        h.type.setText(item.petName == null ? type : c.getString(R.string.task_subtitle_fmt, type, item.petName));
        h.date.setText(c.getString(R.string.bin_deleted_on_fmt, UiUtils.formatDateTime(c, item.deletedAt)));
        int days = RetentionPolicy.daysLeft(item.expireAt, new Date());
        String left = c.getResources().getQuantityString(R.plurals.bin_days_left, days, days);
        boolean soon = days <= 3; // the last days stand out
        StatusStyle.show(h.left, left, R.drawable.ic_schedule, soon ? R.color.error_container : R.color.secondary_container,
                soon ? R.color.on_error_container : R.color.on_secondary_container);
        h.restore.setOnClickListener(v -> onRestore.accept(item));
        h.restore.setContentDescription(c.getString(R.string.bin_restore_cd, item.name));
        h.delete.setOnClickListener(v -> onDelete.accept(item));
        h.delete.setContentDescription(c.getString(R.string.bin_forever_cd, item.name));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView name;
        final TextView type;
        final TextView date;
        final TextView left;
        final View restore;
        final View delete;

        Holder(View v) {
            super(v);
            icon = v.findViewById(R.id.deleted_icon);
            name = v.findViewById(R.id.deleted_name);
            type = v.findViewById(R.id.deleted_type);
            date = v.findViewById(R.id.deleted_date);
            left = v.findViewById(R.id.deleted_days_left);
            restore = v.findViewById(R.id.restore);
            delete = v.findViewById(R.id.delete_forever);
        }
    }
}
