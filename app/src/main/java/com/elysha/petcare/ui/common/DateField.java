package com.elysha.petcare.ui.common;

import android.os.Bundle;
import android.widget.EditText;

import androidx.fragment.app.FragmentActivity;

import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** A read-only text field that opens the date picker, in the field and on its calendar icon. */
public class DateField {
    private final TextInputLayout layout;
    private LocalDate date;

    public DateField(FragmentActivity activity, TextInputLayout layout, boolean allowFuture) {
        this.layout = layout;
        android.view.View.OnClickListener pick = v -> UiUtils.pickDate(activity.getSupportFragmentManager(), date, allowFuture, this::set);
        layout.setEndIconOnClickListener(pick);
        EditText field = layout.getEditText();
        if (field != null) field.setOnClickListener(pick);
    }

    public LocalDate get() { return date; }

    public Date asDate() { return date == null ? null : DateUtils.startOfDay(date, ZoneId.systemDefault()); }

    public void set(LocalDate d) {
        date = d;
        if (layout.getEditText() != null) layout.getEditText().setText(d == null ? "" : UiUtils.formatDay(d));
    }

    public void set(Date d) { set(d == null ? null : DateUtils.toLocalDate(d, ZoneId.systemDefault())); }

    public void save(Bundle out) { if (date != null) out.putString(key(), date.toString()); }

    public void restore(Bundle in) {
        String s = in.getString(key());
        set(s == null ? null : LocalDate.parse(s));
    }

    private String key() { return "date_field_" + layout.getId(); }
}
