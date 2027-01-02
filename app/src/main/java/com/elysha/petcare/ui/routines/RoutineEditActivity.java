package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.PhotoSheet;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.RecurrenceCalculator;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.FormErrors;
import com.elysha.petcare.viewmodel.RoutineViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RoutineEditActivity extends BaseActivity {
    private static final String EXTRA_ID = "routine_id";
    private static final String STATE_HOUR = "hour";
    private static final String STATE_MIN = "min";
    private static final String STATE_IMAGE = "image";
    private static final String STATE_REMOVE_IMAGE = "remove_image";

    public static Intent intent(Context c, String routineId) {
        return new Intent(c, RoutineEditActivity.class).putExtra(EXTRA_ID, routineId);
    }

    static Intent duplicate(Context c, String id) {
        return intent(c, null).putExtra("copy_from", id);
    }

    private RoutineViewModel vm;
    private CareRoutine editing;
    private String routineId;
    private String selectedPetId;
    private int hour = 8;
    private int minute = 0;
    private boolean loadedForm;
    private Uri newImage;
    private boolean removeImage;
    private boolean saving;
    private final List<Pet> pets = new ArrayList<>();

    private TextInputLayout titleLayout;
    private TextInputLayout petLayout;
    private TextInputEditText title;
    private TextInputEditText timeField;
    private TextInputEditText supplies;
    private TextInputEditText notes;
    private ShapeableImageView image;
    private AutoCompleteTextView petField;
    private AutoCompleteTextView category;
    private AutoCompleteTextView priority;
    private MaterialButtonToggleGroup frequency;
    private ChipGroup days;
    private View daysError;
    private MaterialSwitch reminder;
    private String[] categoryLabels;
    private String[] priorityLabels;

    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri == null) return;
                newImage = uri;
                removeImage = false;
                showImage();
            });

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_routine_edit);
        applyInsets();
        vm = viewModel(RoutineViewModel.class);
        routineId = getIntent().getStringExtra(EXTRA_ID);

        titleLayout = findViewById(R.id.title_layout);
        petLayout = findViewById(R.id.pet_layout);
        title = findViewById(R.id.title);
        timeField = findViewById(R.id.time);
        supplies = findViewById(R.id.supplies);
        notes = findViewById(R.id.notes);
        image = findViewById(R.id.image);
        petField = findViewById(R.id.pet);
        category = findViewById(R.id.category);
        priority = findViewById(R.id.priority);
        frequency = findViewById(R.id.frequency);
        days = findViewById(R.id.days);
        daysError = findViewById(R.id.days_error);
        reminder = findViewById(R.id.reminder_switch);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        categoryLabels = labels(Choices.CATEGORY_LABELS);
        priorityLabels = labels(Choices.PRIORITY_LABELS);
        UiUtils.setupDropdown(category, categoryLabels);
        UiUtils.setupDropdown(priority, priorityLabels);

        for (int d = 1; d <= 7; d++) {
            Chip chip = new Chip(this);
            chip.setText(DayOfWeek.of(d).getDisplayName(TextStyle.SHORT, Locale.getDefault()));
            chip.setCheckable(true);
            chip.setTag((long) d);
            days.addView(chip);
        }
        findViewById(R.id.routine_weekdays).setOnClickListener(v -> selectDays(false));
        findViewById(R.id.routine_weekends).setOnClickListener(v -> selectDays(true));
        frequency.addOnButtonCheckedListener((g, id, checked) -> {
            if (!checked) return;
            days.setVisibility(id == R.id.freq_weekly ? View.VISIBLE : View.GONE);
            findViewById(R.id.routine_day_groups).setVisibility(days.getVisibility());
            preview();
            daysError.setVisibility(View.GONE);
        });

        days.setOnCheckedStateChangeListener((g, ids) -> {
            daysError.setVisibility(View.GONE);
            preview();
        });

        View.OnClickListener pickTime = v -> UiUtils.pickTime(getSupportFragmentManager(), this, hour, minute, (h, m) -> {
            hour = h;
            minute = m;
            showTime();
        });
        timeField.setOnClickListener(pickTime);

        if (state != null) {
            hour = state.getInt(STATE_HOUR, 8);
            minute = state.getInt(STATE_MIN, 0);
            newImage = state.getParcelable(STATE_IMAGE);
            removeImage = state.getBoolean(STATE_REMOVE_IMAGE);
            selectedPetId = state.getString("selectedPet");
            loadedForm = state.getBoolean("loaded");
            saving = state.getBoolean("saving") && vm.getSaveState().getValue() != null;
            frequency.check(state.getInt("frequency", R.id.freq_daily));
            long[] selected = state.getLongArray("days");
            if (selected != null) for (long d : selected) ((Chip) days.getChildAt((int) d - 1)).setChecked(true);
        } else if (routineId == null) {
            frequency.check(R.id.freq_daily);
            UiUtils.select(category, categoryLabels[0]);
            UiUtils.select(priority, priorityLabels[1]);
            reminder.setChecked(true);
        }
        showTime();
        showImage();
        View.OnClickListener imageOptions = v -> showImageSheet();
        image.setOnClickListener(imageOptions);
        findViewById(R.id.choose_image).setOnClickListener(imageOptions);

        findViewById(R.id.save).setOnClickListener(v -> save());
        vm.getSaveState().observe(this, r -> {
            if (r == null || !saving) return;
            findViewById(R.id.progress).setVisibility(r.isLoading() ? View.VISIBLE : View.INVISIBLE);
            findViewById(R.id.save).setEnabled(!r.isLoading());
            if (r.isSuccess()) {
                finish();
            } else if (r.isError()) {
                saving = false;
                Snackbar.make(findViewById(R.id.root), ErrorMapper.message(r.error), Snackbar.LENGTH_LONG).show();
            }
        });
        findViewById(R.id.delete).setOnClickListener(v -> {
            if (editing == null) return;
            new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                    .setTitle(R.string.delete_routine_title)
                    .setMessage(getString(R.string.delete_routine_message, editing.getTitle()))
                    .setPositiveButton(R.string.delete, (d, w) -> {
                        finish(); // first, so the Undo message goes to the screen that stays
                        vm.delete(editing);
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
        if (routineId != null) {
            toolbar.setTitle(R.string.edit_routine);
            findViewById(R.id.delete).setVisibility(View.VISIBLE);
        }

        vm.getPets().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            pets.clear();
            pets.addAll(r.data);
            String[] names = new String[pets.size()];
            for (int i = 0; i < names.length; i++) names[i] = pets.get(i).getName();
            UiUtils.setupDropdown(petField, names);
            if (selectedPetId != null) {
                for (Pet p : pets) if (p.getId().equals(selectedPetId)) UiUtils.select(petField, p.getName());
            }
            petField.setOnItemClickListener((parent, view, pos, id) -> selectedPetId = pets.get(pos).getId());
            if (pets.isEmpty()) petLayout.setHelperText(getString(R.string.add_pet_first));
        });
        String source = routineId != null ? routineId : getIntent().getStringExtra("copy_from");
        if (source == null) {
            loadedForm = true;
            findViewById(R.id.routine_templates).setVisibility(View.VISIBLE);
            preset(R.string.routine_breakfast, R.drawable.ic_cat_feeding, 0, 8);
            preset(R.string.routine_walk, R.drawable.ic_cat_walk, 1, 7);
            preset(R.string.routine_dinner, R.drawable.ic_cat_feeding, 0, 18);
            preset(R.string.routine_brush, R.drawable.ic_cat_grooming, 2, 10);
        } else {
            findViewById(R.id.save).setEnabled(false);
            vm.getRoutines().observe(this, r -> {
                if (r == null || !r.isSuccess()) return;
                CareRoutine x = vm.getRoutineById(source);
                if (x == null) {
                    finish();
                    return;
                }
                if (routineId != null) editing = com.elysha.petcare.utils.ModelCopy.of(x);
                if (!loadedForm) {
                    selectedPetId = x.getPetId();
                    fill(x);
                    if (routineId == null) title.setText(getString(R.string.routine_copy_title, x.getTitle()));
                }
                findViewById(R.id.save).setEnabled(!saving);
                preview();
                showImage();
            });
        }
    }

    private void preset(int label, int icon, int categoryIndex, int atHour) {
        Chip chip = new Chip(this);
        chip.setCheckable(false);
        chip.setText(label);
        chip.setChipIconResource(icon);
        chip.setChipIconVisible(true);
        chip.setOnClickListener(v -> {
            title.setText(label);
            UiUtils.select(category, categoryLabels[categoryIndex]);
            hour = atHour;
            minute = 0;
            showTime();
        });
        ((ChipGroup) findViewById(R.id.routine_presets)).addView(chip);
    }

    private void selectDays(boolean weekends) {
        for (int i = 0; i < days.getChildCount(); i++) {
            ((Chip) days.getChildAt(i)).setChecked((i >= 5) == weekends);
        }
    }

    private void preview() {
        TextView label = findViewById(R.id.routine_preview);
        CareRoutine draft = new CareRoutine();
        draft.setFrequency(frequency.getCheckedButtonId() == R.id.freq_weekly ? CareRoutine.WEEKLY : CareRoutine.DAILY);
        draft.setDaysOfWeek(selectedDays());
        draft.setHour(hour);
        draft.setMinute(minute);
        if (editing != null) draft.setSkippedDates(editing.getSkippedDates());
        ZoneId zone = ZoneId.systemDefault();
        java.util.Date now = new java.util.Date();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault());
        List<String> next = new ArrayList<>();
        for (LocalDate d : RecurrenceCalculator.occurrences(draft, LocalDate.now(zone), 28)) {
            if (!RecurrenceCalculator.dueAt(draft, d, zone).after(now)) continue;
            next.add(d.format(fmt));
            if (next.size() == 3) break;
        }
        boolean paused = editing != null && !editing.isActive();
        label.setVisibility(paused || !next.isEmpty() ? View.VISIBLE : View.GONE);
        label.setText(paused ? getString(R.string.routine_paused_hint)
                : getString(R.string.routine_preview, android.text.TextUtils.join(", ", next)));
    }

    private String[] labels(int[] res) {
        String[] out = new String[res.length];
        for (int i = 0; i < out.length; i++) out[i] = getString(res[i]);
        return out;
    }

    private void fill(CareRoutine r) {
        loadedForm = true;
        title.setText(r.getTitle());
        supplies.setText(r.getSupplies());
        notes.setText(r.getDescription());
        UiUtils.select(petField, r.getPetName() == null ? "" : r.getPetName());
        int ci = Choices.indexOf(Choices.CATEGORIES, r.getCategory());
        UiUtils.select(category, categoryLabels[ci < 0 ? Choices.CATEGORIES.length - 1 : ci]);
        int pi = Choices.indexOf(Choices.PRIORITIES, r.getPriority());
        UiUtils.select(priority, priorityLabels[pi < 0 ? 1 : pi]);
        hour = r.getHour();
        minute = r.getMinute();
        showTime();
        reminder.setChecked(r.isReminderEnabled());
        boolean weekly = CareRoutine.WEEKLY.equals(r.getFrequency());
        frequency.check(weekly ? R.id.freq_weekly : R.id.freq_daily);
        for (int i = 0; i < days.getChildCount(); i++) {
            Chip c = (Chip) days.getChildAt(i);
            c.setChecked(r.getDaysOfWeek().contains((Long) c.getTag()));
        }
    }

    private void showTime() {
        timeField.setText(UiUtils.formatTime(this, hour, minute));
        preview();
    }

    private boolean hasImage() {
        return newImage != null || (!removeImage && editing != null && editing.getImageUrl() != null);
    }

    private void showImage() {
        image.setTag(R.id.image_loader_tag, null); // drops a download that is still running for the old image
        image.setScaleType(hasImage() ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.CENTER);
        if (newImage != null) image.setImageURI(newImage);
        else if (hasImage()) container.imageLoader.load(image, editing.getImageUrl(), 240);
        else image.setImageResource(R.drawable.ic_image);
    }

    private void showImageSheet() {
        PhotoSheet.show(this, R.string.routine_image, hasImage(),
                () -> picker.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build()),
                () -> {
                    newImage = null;
                    removeImage = true;
                    showImage();
                });
    }

    private static String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString().trim();
    }

    private List<Long> selectedDays() {
        List<Long> out = new ArrayList<>();
        for (int i = 0; i < days.getChildCount(); i++) {
            Chip c = (Chip) days.getChildAt(i);
            if (c.isChecked()) out.add((Long) c.getTag());
        }
        return out;
    }

    private void save() {
        UiUtils.hideKeyboard(titleLayout);
        String t = text(title);
        boolean weekly = frequency.getCheckedButtonId() == R.id.freq_weekly;
        String freq = weekly ? CareRoutine.WEEKLY : CareRoutine.DAILY;
        List<Long> chosen = selectedDays();
        FormErrors errs = vm.validate(t, selectedPetId, freq, chosen);
        UiUtils.setFieldError(titleLayout, errs.title, R.string.error_routine_title_required, R.string.error_routine_title_required);
        UiUtils.setFieldError(petLayout, errs.pet, R.string.error_pet_required, R.string.error_pet_required);
        daysError.setVisibility(errs.days != 0 ? View.VISIBLE : View.GONE);
        if (errs.hasErrors()) {
            UiUtils.showFirstError(findViewById(R.id.root), daysError);
            return;
        }

        Pet pet = null;
        for (Pet p : pets) if (p.getId().equals(selectedPetId)) pet = p;
        if (pet == null) {
            UiUtils.showError(petLayout, getString(R.string.error_pet_required));
            UiUtils.showFirstError(findViewById(R.id.root));
            return;
        }
        CareRoutine r = editing != null ? editing : new CareRoutine();
        r.setTitle(t);
        r.setSupplies(text(supplies));
        r.setDescription(text(notes));
        r.setPetId(pet.getId());
        r.setPetName(pet.getName());
        int ci = UiUtils.selectedIndex(category, categoryLabels);
        r.setCategory(Choices.CATEGORIES[ci < 0 ? Choices.CATEGORIES.length - 1 : ci]);
        int pi = UiUtils.selectedIndex(priority, priorityLabels);
        r.setPriority(Choices.PRIORITIES[pi < 0 ? 1 : pi]);
        r.setFrequency(freq);
        r.setDaysOfWeek(weekly ? chosen : new ArrayList<>());
        r.setHour(hour);
        r.setMinute(minute);
        r.setReminderEnabled(reminder.isChecked());
        saving = true;
        vm.save(r, newImage, removeImage);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("selectedPet", selectedPetId);
        out.putBoolean("loaded", loadedForm);
        out.putBoolean("saving", saving);
        out.putInt("frequency", frequency.getCheckedButtonId());
        List<Long> chosen = selectedDays();
        long[] weekdays = new long[chosen.size()];
        for (int i = 0; i < weekdays.length; i++) weekdays[i] = chosen.get(i);
        out.putLongArray("days", weekdays);
        out.putInt(STATE_HOUR, hour);
        out.putInt(STATE_MIN, minute);
        out.putParcelable(STATE_IMAGE, newImage);
        out.putBoolean(STATE_REMOVE_IMAGE, removeImage);
    }
}
