package com.elysha.petcare.utils;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.TaskStatus;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.DateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Small helpers shared by screens. */
public final class UiUtils {
    private UiUtils() {
    }

    /** Edge-to-edge: keeps content clear of the status bar, navigation bar and keyboard. */
    public static void applySystemBarPadding(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            int bottom = Math.max(bars.bottom, ime.bottom);
            // A scrolling form must get shorter instead: scrolling to a field ignores the padding, so the field
            // with the error could stay behind the keyboard on a low landscape screen.
            boolean form = v instanceof android.widget.ScrollView && v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams;
            if (form) {
                ViewGroup.MarginLayoutParams p = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
                if (p.bottomMargin != bottom) {
                    p.bottomMargin = bottom;
                    v.setLayoutParams(p);
                }
            }
            v.setPadding(bars.left, bars.top, bars.right, form ? 0 : bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** Only the top inset; the bottom navigation looks after its own bottom inset. */
    public static void applyTopInset(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, bars.top, 0, 0);
            return insets;
        });
    }

    public static void hideKeyboard(View v) {
        InputMethodManager imm = (InputMethodManager) v.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    /**
     * Shows a field error; a field that newly turns invalid also wiggles (skipped when animations are off).
     * The error goes away as soon as the field's content changes.
     */
    public static void showError(TextInputLayout layout, CharSequence message) {
        boolean wasValid = layout.getError() == null;
        layout.setError(message);
        if (message != null) clearErrorOnChange(layout);
        if (message != null && wasValid) com.elysha.petcare.ui.common.Motion.wiggle(layout);
    }

    /**
     * Scrolls a form to its first error after Save, so a long form never seems to ignore the tap.
     * {@code messages}: error texts that are not part of a text field.
     */
    public static void showFirstError(View form, View... messages) {
        // After the layout pass, because an error makes its field taller.
        form.post(() -> {
            View v = firstError(form, java.util.Arrays.asList(messages));
            if (v != null) v.requestRectangleOnScreen(new android.graphics.Rect(0, 0, v.getWidth(), v.getHeight()), true);
        });
    }

    private static View firstError(View v, java.util.List<View> messages) {
        if (v.getVisibility() != View.VISIBLE) return null;
        if (messages.contains(v) || v instanceof TextInputLayout && ((TextInputLayout) v).getError() != null) return v;
        if (!(v instanceof ViewGroup)) return null;
        for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
            View found = firstError(((ViewGroup) v).getChildAt(i), messages);
            if (found != null) return found;
        }
        return null;
    }

    private static void clearErrorOnChange(TextInputLayout layout) {
        if (layout.getEditText() == null || layout.getTag(R.id.clears_error) != null) return;
        layout.setTag(R.id.clears_error, Boolean.TRUE);
        layout.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                layout.setError(null);
            }
        });
    }

    /** Shows or clears a field error depending on a {@link Validators} code. */
    public static void setFieldError(TextInputLayout layout, int code, int emptyRes, int invalidRes) {
        Context c = layout.getContext();
        switch (code) {
            case Validators.OK:
                layout.setError(null);
                break;
            case Validators.EMPTY:
                showError(layout, c.getString(emptyRes));
                break;
            case Validators.TOO_SHORT:
                showError(layout, c.getString(R.string.error_password_short));
                break;
            case Validators.WEAK:
                showError(layout, c.getString(R.string.error_password_weak));
                break;
            case Validators.MISMATCH:
                showError(layout, c.getString(R.string.error_password_mismatch));
                break;
            default:
                showError(layout, c.getString(invalidRes));
        }
    }

    public static String formatDate(Context c, Date d) {
        return d == null ? "" : DateFormat.getDateInstance(DateFormat.MEDIUM).format(d);
    }

    /** For example "Wed, Dec 30" in the device's own order. */
    public static String formatWeekday(LocalDate day) {
        return DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(java.util.Locale.getDefault(), "EEEdMMM"))
                .format(day);
    }

    public static String formatDay(LocalDate day) {
        return DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.MEDIUM).format(day);
    }

    public static String formatTime(Context c, Date d) {
        return d == null ? "" : android.text.format.DateFormat.getTimeFormat(c).format(d);
    }

    public static String formatDateTime(Context c, Date d) {
        if (d == null) return "";
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        LocalDate day = DateUtils.toLocalDate(d, zone);
        String time = formatTime(c, d);
        if (day.equals(today)) return c.getString(R.string.stat_today) + " " + time;
        if (day.equals(today.plusDays(1))) return "Tomorrow " + time;
        return formatDate(c, d) + " " + time;
    }

    public static String formatTime(Context c, int hour, int minute) {
        return formatTime(c, DateUtils.toDate(LocalDate.now(), hour, minute, ZoneId.systemDefault()));
    }

    public static String statusLabel(Context c, TaskStatus s) {
        switch (s) {
            case COMPLETED: return c.getString(R.string.status_completed);
            case OVERDUE: return c.getString(R.string.status_overdue);
            default: return c.getString(R.string.status_pending);
        }
    }

    /** Fills a read-only dropdown. The chosen item is read back with {@link #selectedIndex}. */
    public static void setupDropdown(AutoCompleteTextView view, String[] labels) {
        view.setAdapter(new ArrayAdapter<>(view.getContext(), R.layout.item_dropdown, labels));
        // The text is a choice, not a search: never filter. Otherwise the text that comes back after turning the
        // device opens the list by itself with only the current choice in it.
        view.setThreshold(Integer.MAX_VALUE);
    }

    public static int selectedIndex(AutoCompleteTextView view, String[] labels) {
        String text = view.getText() == null ? "" : view.getText().toString();
        for (int i = 0; i < labels.length; i++) if (labels[i].equals(text)) return i;
        return -1;
    }

    /** Sets the text without filtering the list (needed for dropdowns). */
    public static void select(AutoCompleteTextView view, String label) {
        view.setText(label, false);
    }

    public static void pickDate(FragmentManager fm, LocalDate current, boolean allowFuture, Consumer<LocalDate> onPicked) {
        long selection = (current == null ? LocalDate.now() : current).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        MaterialDatePicker.Builder<Long> b = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.select_date).setSelection(selection);
        if (!allowFuture) {
            b.setCalendarConstraints(new CalendarConstraints.Builder()
                    .setEnd(System.currentTimeMillis()).build());
        }
        MaterialDatePicker<Long> picker = b.build();
        picker.addOnPositiveButtonClickListener(sel ->
                onPicked.accept(Instant.ofEpochMilli(sel).atZone(ZoneOffset.UTC).toLocalDate()));
        picker.show(fm, "date");
    }

    public static void pickTime(FragmentManager fm, Context c, int hour, int minute, BiConsumer<Integer, Integer> onPicked) {
        int format = android.text.format.DateFormat.is24HourFormat(c) ? TimeFormat.CLOCK_24H : TimeFormat.CLOCK_12H;
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(format).setHour(hour).setMinute(minute).setTitleText(R.string.select_time).build();
        picker.addOnPositiveButtonClickListener(v -> onPicked.accept(picker.getHour(), picker.getMinute()));
        picker.show(fm, "time");
    }

    public static Instant nowInstant() { return Instant.now(); }
}
