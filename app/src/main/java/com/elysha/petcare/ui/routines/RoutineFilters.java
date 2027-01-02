package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.schedule.RoutinePlanner;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

final class RoutineFilters {
    private static final String[] FREQUENCIES = {CareRoutine.DAILY, CareRoutine.WEEKLY};
    private static final int[] STATUS = {R.string.filter_all, R.string.routine_active, R.string.routine_paused};
    private static final int[] SORT = {R.string.routine_time, R.string.routine_title, R.string.priority};
    private static final int[] REPEAT = {R.string.filter_all, R.string.daily, R.string.weekly};
    RoutinePlanner planner = new RoutinePlanner();

    void save(Bundle out) {
        out.putString("search", planner.query);
        out.putString("petId", planner.petId);
        out.putString("category", planner.category);
        out.putString("frequency", planner.frequency);
        out.putString("status", planner.status.name());
        out.putString("sort", planner.sort.name());
    }

    void restore(Bundle state) {
        planner.query = state.getString("search", "");
        planner.petId = state.getString("petId");
        planner.category = state.getString("category");
        planner.frequency = state.getString("frequency");
        planner.status = RoutinePlanner.Status.valueOf(state.getString("status", "ALL"));
        planner.sort = RoutinePlanner.Sort.valueOf(state.getString("sort", "TIME"));
    }

    void show(Context c, List<Pet> pets, Runnable changed) {
        View form = LayoutInflater.from(c).inflate(R.layout.dialog_routine_filters, null);
        EditText query = form.findViewById(R.id.routine_by_query);
        query.setText(planner.query);
        List<String> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        ids.add(null);
        names.add(c.getString(R.string.filter_all_pets));
        for (Pet p : pets) {
            ids.add(p.getId());
            names.add(p.getName());
        }
        String[] categories = new String[Choices.CATEGORIES.length + 1];
        categories[0] = c.getString(R.string.filter_all);
        for (int i = 1; i < categories.length; i++) categories[i] = c.getString(Choices.CATEGORY_LABELS[i - 1]);
        Choice pet = new Choice(form, R.id.routine_by_pet, names.toArray(new String[0]), ids.indexOf(planner.petId));
        Choice category = new Choice(form, R.id.routine_by_category, categories, 1 + Choices.indexOf(Choices.CATEGORIES, planner.category));
        Choice status = new Choice(form, R.id.routine_by_status, labels(c, STATUS), planner.status.ordinal());
        Choice frequency = new Choice(form, R.id.routine_by_frequency, labels(c, REPEAT), 1 + Choices.indexOf(FREQUENCIES, planner.frequency));
        Choice sort = new Choice(form, R.id.routine_by_sort, labels(c, SORT), planner.sort.ordinal());
        new MaterialAlertDialogBuilder(c).setTitle(R.string.routine_filter_title).setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setNeutralButton(R.string.reset, (d, w) -> {
                    planner = new RoutinePlanner();
                    changed.run();
                })
                .setPositiveButton(R.string.routine_apply, (d, w) -> {
                    planner.query = query.getText().toString().trim();
                    planner.petId = ids.get(pet.index);
                    planner.category = category.index == 0 ? null : Choices.CATEGORIES[category.index - 1];
                    planner.frequency = frequency.index == 0 ? null : FREQUENCIES[frequency.index - 1];
                    planner.status = RoutinePlanner.Status.values()[status.index];
                    planner.sort = RoutinePlanner.Sort.values()[sort.index];
                    changed.run();
                }).show();
    }

    void chips(View root, List<Pet> pets, Runnable changed) {
        LinearLayout row = root.findViewById(R.id.routine_chips);
        row.removeAllViews();
        Context c = root.getContext();
        if (planner.filtered()) {
            chip(row, c.getString(R.string.routine_clear), () -> clear(changed));
            if (!planner.query.isEmpty()) chip(row, planner.query, () -> { planner.query = ""; changed.run(); });
            if (planner.petId != null) {
                String name = c.getString(R.string.pet);
                for (Pet p : pets) if (planner.petId.equals(p.getId())) name = p.getName();
                chip(row, name, () -> { planner.petId = null; changed.run(); });
            }
            if (planner.category != null) chip(row, c.getString(Choices.categoryLabel(planner.category)),
                    () -> { planner.category = null; changed.run(); });
            if (planner.status != RoutinePlanner.Status.ALL) chip(row, c.getString(STATUS[planner.status.ordinal()]),
                    () -> { planner.status = RoutinePlanner.Status.ALL; changed.run(); });
            if (planner.frequency != null) chip(row, c.getString(REPEAT[1 + Choices.indexOf(FREQUENCIES, planner.frequency)]),
                    () -> { planner.frequency = null; changed.run(); });
        }
        if (planner.sort != RoutinePlanner.Sort.TIME) chip(row, c.getString(SORT[planner.sort.ordinal()]),
                () -> { planner.sort = RoutinePlanner.Sort.TIME; changed.run(); });
        root.findViewById(R.id.routine_filter_row).setVisibility(row.getChildCount() == 0 ? View.GONE : View.VISIBLE);
    }

    void clear(Runnable changed) {
        RoutinePlanner next = new RoutinePlanner();
        next.sort = planner.sort;
        planner = next;
        changed.run();
    }

    private static void chip(LinearLayout row, String label, Runnable remove) {
        Chip chip = new Chip(row.getContext());
        chip.setText(label);
        chip.setCheckable(false);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> remove.run());
        chip.setOnClickListener(v -> remove.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMarginEnd(Math.round(8 * row.getResources().getDisplayMetrics().density));
        row.addView(chip, params);
    }

    private static String[] labels(Context c, int[] ids) {
        String[] labels = new String[ids.length];
        for (int i = 0; i < ids.length; i++) labels[i] = c.getString(ids[i]);
        return labels;
    }

    private static final class Choice {
        int index;

        Choice(View root, int id, String[] labels, int selected) {
            AutoCompleteTextView field = root.findViewById(id);
            UiUtils.setupDropdown(field, labels);
            index = Math.max(0, selected);
            UiUtils.select(field, labels[index]);
            field.setOnItemClickListener((parent, view, pos, itemId) -> index = pos);
        }
    }
}
