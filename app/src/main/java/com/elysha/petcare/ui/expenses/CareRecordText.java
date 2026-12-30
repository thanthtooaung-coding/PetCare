package com.elysha.petcare.ui.expenses;

import android.content.Context;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Expense;
import com.elysha.petcare.expenses.ExpenseCategory;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;

import java.util.ArrayList;
import java.util.List;

/** The facts of the last vet visit, medication, grooming or food purchase, one per line. Empty fields are left out. */
final class CareRecordText {
    private CareRecordText() {
    }

    static String of(Context c, ExpenseCategory category, Expense e) {
        List<String> lines = new ArrayList<>();
        String date = UiUtils.formatDate(c, e.getDate());
        switch (category) {
            case VETERINARY:
                lines.add(c.getString(R.string.exp_last_visit_fmt, date));
                add(c, lines, R.string.exp_clinic, e.getProvider());
                add(c, lines, R.string.exp_reason_label, e.getPurpose());
                break;
            case GROOMING:
                lines.add(c.getString(R.string.exp_last_grooming_fmt, date));
                add(c, lines, R.string.exp_service, e.getPurpose());
                add(c, lines, R.string.exp_groomer, e.getProvider());
                break;
            case MEDICATION:
                lines.add(Validators.isBlank(e.getProduct()) ? e.getTitle() : e.getProduct());
                add(c, lines, R.string.exp_purpose, e.getPurpose());
                add(c, lines, R.string.exp_dosage_label, e.getDosage());
                if (e.getStartDate() != null) add(c, lines, R.string.exp_start, UiUtils.formatDate(c, e.getStartDate()));
                if (e.getEndDate() != null) add(c, lines, R.string.exp_end, UiUtils.formatDate(c, e.getEndDate()));
                add(c, lines, R.string.exp_prescriber, e.getProvider());
                break;
            default:
                lines.add(c.getString(R.string.exp_last_bought_fmt, date));
                add(c, lines, R.string.exp_product, Validators.isBlank(e.getProduct()) ? e.getTitle() : e.getProduct());
        }
        if (e.getNextDate() != null) lines.add(c.getString(R.string.exp_next_planned_fmt, UiUtils.formatDate(c, e.getNextDate())));
        return String.join("\n", lines);
    }

    private static void add(Context c, List<String> lines, int label, String value) {
        if (!Validators.isBlank(value)) lines.add(c.getString(R.string.label_value_fmt, c.getString(label), value.trim()));
    }
}
