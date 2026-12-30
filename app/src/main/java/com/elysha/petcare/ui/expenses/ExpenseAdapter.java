package com.elysha.petcare.ui.expenses;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.expenses.ExpenseCategory;
import com.elysha.petcare.expenses.ExpenseSummary;
import com.elysha.petcare.expenses.Money;
import com.elysha.petcare.ui.common.CategoryStyle;
import com.elysha.petcare.utils.UiUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.Holder> {
    private final Consumer<Expense> onOpen;
    private List<Expense> items = new ArrayList<>();
    private String petId;

    ExpenseAdapter(Consumer<Expense> onOpen) {
        this.onOpen = onOpen;
    }

    /** With a pet, a shared purchase shows that pet's part. */
    @android.annotation.SuppressLint("NotifyDataSetChanged")
    void show(List<Expense> items, String petId) {
        this.items = items;
        this.petId = petId;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() { return items.size(); }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Expense e = items.get(position);
        Context c = h.itemView.getContext();
        ExpenseCategory cat = ExpenseCategory.of(e.getCategory());
        CategoryStyle.apply(h.icon, cat.style);
        h.title.setText(e.getTitle());
        String pets = String.join(", ", e.getPetNames());
        h.subtitle.setText(c.getString(R.string.task_subtitle_fmt, c.getString(cat.label), pets));
        h.date.setText(UiUtils.formatDate(c, e.getDate()));
        long part = petId == null ? e.getAmountMinor() : ExpenseSummary.share(e, petId);
        h.amount.setText(Money.format(part, e.getCurrency()));
        boolean shared = e.getPetIds().size() > 1;
        h.shared.setVisibility(shared ? View.VISIBLE : View.GONE);
        if (shared) h.shared.setText(petId == null ? c.getString(R.string.exp_shared)
                : c.getString(R.string.exp_part_of_fmt, Money.format(e.getAmountMinor(), e.getCurrency())));
        h.itemView.setOnClickListener(v -> onOpen.accept(e));
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title;
        final TextView subtitle;
        final TextView date;
        final TextView amount;
        final TextView shared;

        Holder(View v) {
            super(v);
            icon = v.findViewById(R.id.expense_icon);
            title = v.findViewById(R.id.expense_title);
            subtitle = v.findViewById(R.id.expense_subtitle);
            date = v.findViewById(R.id.expense_date);
            amount = v.findViewById(R.id.expense_amount);
            shared = v.findViewById(R.id.expense_shared);
        }
    }
}
