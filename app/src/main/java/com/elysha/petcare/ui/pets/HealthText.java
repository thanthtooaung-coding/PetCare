package com.elysha.petcare.ui.pets;

import android.content.Context;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Allergy;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.FavouriteToy;
import com.elysha.petcare.data.model.Vaccination;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** The two texts of a health entry: its name and the lines below it. */
class HealthText {
    private final Context c;

    HealthText(Context c) {
        this.c = c;
    }

    String[] allergy(Allergy a) {
        List<String> lines = new ArrayList<>();
        lines.add(c.getString(R.string.task_subtitle_fmt, c.getString(Choices.label(Choices.ALLERGY_TYPES, Choices.ALLERGY_TYPE_LABELS, a.getType())),
                c.getString(R.string.health_severity_fmt, c.getString(Choices.label(Choices.SEVERITIES, Choices.SEVERITY_LABELS, a.getSeverity())))));
        if (a.getRecordedOn() != null) lines.add(c.getString(R.string.health_recorded_fmt, UiUtils.formatDate(c, a.getRecordedOn())));
        return entry(a.getName(), lines, a.getNotes());
    }

    /** Says what was recorded. Whether the pet is protected is for the vet to judge, so there is no "complete". */
    String[] vaccination(Vaccination v) {
        List<String> lines = new ArrayList<>();
        if (v.getGivenOn() != null) lines.add(c.getString(R.string.health_given_fmt, UiUtils.formatDate(c, v.getGivenOn())));
        if (v.getNextDue() == null) {
            lines.add(c.getString(R.string.health_no_next));
        } else {
            boolean passed = DateUtils.toLocalDate(v.getNextDue(), ZoneId.systemDefault()).isBefore(LocalDate.now());
            lines.add(c.getString(passed ? R.string.health_due_passed_fmt : R.string.health_next_fmt, UiUtils.formatDate(c, v.getNextDue())));
        }
        if (!Validators.isBlank(v.getClinic())) lines.add(v.getClinic());
        return entry(v.getName(), lines, v.getNotes());
    }

    String[] toy(FavouriteToy t) {
        List<String> lines = new ArrayList<>();
        lines.add(c.getString(Choices.label(Choices.TOY_CATEGORIES, Choices.TOY_CATEGORY_LABELS, t.getCategory())));
        return entry(t.getName(), lines, t.getNotes());
    }

    private static String[] entry(String name, List<String> lines, String notes) {
        if (!Validators.isBlank(notes)) lines.add(notes);
        return new String[]{name, String.join("\n", lines)};
    }
}
