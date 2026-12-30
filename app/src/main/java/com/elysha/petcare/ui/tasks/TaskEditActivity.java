package com.elysha.petcare.ui.tasks;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.FormErrors;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaskEditActivity extends BaseActivity {
    private static final String EXTRA_ID = "task_id";
    private static final String EXTRA_PET = "pet_id";
    private static final String EXTRA_DAY = "day";
    private static final String STATE_DATE = "date";
    private static final String STATE_HOUR = "hour";
    private static final String STATE_MIN = "min";

    public static Intent intent(Context c, String taskId, String presetPetId) {
        return new Intent(c, TaskEditActivity.class).putExtra(EXTRA_ID, taskId).putExtra(EXTRA_PET, presetPetId);
    }

    /** A new task that is already set to the given day. */
    public static Intent intentForDay(Context c, LocalDate day) {
        return intent(c, null, null).putExtra(EXTRA_DAY, day.toString());
    }

    private TaskViewModel vm;
    private CareTask editing;
    private String taskId;
    private LocalDate date;
    private Integer hour;
    private Integer minute;
    private final List<Pet> pets = new ArrayList<>();
    private String selectedPetId;
    private boolean loadedForm;
    private com.elysha.petcare.viewmodel.PlaceViewModel placeVm;
    private AutoCompleteTextView placeField;
    private final List<com.elysha.petcare.data.model.Place> places = new ArrayList<>();
    private String selectedPlaceId;
    private static final String STATE_PLACE = "place";

    private TextInputLayout titleLayout;
    private TextInputLayout petLayout;
    private TextInputLayout dateLayout;
    private TextInputLayout timeLayout;
    private TextInputEditText title;
    private TextInputEditText notes;
    private TextInputEditText dateField;
    private TextInputEditText timeField;
    private AutoCompleteTextView petField;
    private AutoCompleteTextView category;
    private AutoCompleteTextView priority;
    private MaterialSwitch reminder;
    private String[] categoryLabels;
    private String[] priorityLabels;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_task_edit);
        applyInsets();
        vm = viewModel(TaskViewModel.class);
        taskId = getIntent().getStringExtra(EXTRA_ID);
        selectedPetId = getIntent().getStringExtra(EXTRA_PET);

        titleLayout = findViewById(R.id.title_layout);
        petLayout = findViewById(R.id.pet_layout);
        dateLayout = findViewById(R.id.date_layout);
        timeLayout = findViewById(R.id.time_layout);
        title = findViewById(R.id.title);
        notes = findViewById(R.id.notes);
        dateField = findViewById(R.id.date);
        timeField = findViewById(R.id.time);
        petField = findViewById(R.id.pet);
        category = findViewById(R.id.category);
        priority = findViewById(R.id.priority);
        reminder = findViewById(R.id.reminder_switch);
        placeField = findViewById(R.id.place);
        placeVm = viewModel(com.elysha.petcare.viewmodel.PlaceViewModel.class);
        if (state != null) selectedPlaceId = state.getString(STATE_PLACE);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        categoryLabels = labels(Choices.CATEGORY_LABELS);
        priorityLabels = labels(Choices.PRIORITY_LABELS);
        UiUtils.setupDropdown(category, categoryLabels);
        UiUtils.setupDropdown(priority, priorityLabels);

        View.OnClickListener pickDate = v -> UiUtils.pickDate(getSupportFragmentManager(), date, true, d -> {
            date = d;
            showDate();
        });
        View.OnClickListener pickTime = v -> UiUtils.pickTime(getSupportFragmentManager(), this,
                hour == null ? 9 : hour, minute == null ? 0 : minute, (h, m) -> {
                    hour = h;
                    minute = m;
                    showTime();
                });
        dateField.setOnClickListener(pickDate);
        dateLayout.setEndIconOnClickListener(pickDate);
        timeField.setOnClickListener(pickTime);
        timeLayout.setEndIconOnClickListener(pickTime);

        if (state != null) {
            String d = state.getString(STATE_DATE);
            if (d != null) date = LocalDate.parse(d);
            if (state.containsKey(STATE_HOUR)) hour = state.getInt(STATE_HOUR);
            if (state.containsKey(STATE_MIN)) minute = state.getInt(STATE_MIN);
            showDate();
            showTime();
            loadedForm = true;
        } else if (taskId == null) {
            UiUtils.select(category, categoryLabels[0]);
            UiUtils.select(priority, priorityLabels[1]);
            reminder.setChecked(true);
            String day = getIntent().getStringExtra(EXTRA_DAY);
            date = day == null ? LocalDate.now() : LocalDate.parse(day);
            showDate();
        }

        findViewById(R.id.save).setOnClickListener(v -> save());
        findViewById(R.id.share_sms).setOnClickListener(v -> {
            if (editing != null) startActivity(SmsDelegationActivity.intent(this, editing.getId()));
        });
        findViewById(R.id.delete).setOnClickListener(v -> {
            if (editing == null) return;
            new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                    .setTitle(R.string.delete_task_title)
                    .setMessage(getString(R.string.delete_task_message, editing.getTitle()))
                    .setPositiveButton(R.string.delete, (d, w) -> {
                        finish(); // first, so the Undo message goes to the screen that stays
                        vm.delete(editing);
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        if (taskId != null) {
            toolbar.setTitle(R.string.edit_task);
            findViewById(R.id.share_sms).setVisibility(View.VISIBLE);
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
        placeVm.getAllPlaces().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            places.clear();
            places.addAll(r.data);
            String none = getString(R.string.task_place_none);
            String[] names = new String[places.size() + 1];
            names[0] = none;
            for (int i = 0; i < places.size(); i++) names[i + 1] = places.get(i).getName();
            UiUtils.setupDropdown(placeField, names);
            int idx = com.elysha.petcare.places.PlaceLinks.indexOf(places, selectedPlaceId);
            // A place that was deleted leaves a dangling id: show "No location" and drop it on the next save.
            UiUtils.select(placeField, idx < 0 ? none : places.get(idx).getName());
            placeField.setOnItemClickListener((parent, view, pos, id) -> selectedPlaceId = pos == 0 ? null : places.get(pos - 1).getId());
        });
        if (taskId != null) {
            vm.getTasks().observe(this, r -> {
                if (editing != null || r == null || !r.isSuccess()) return;
                CareTask t = vm.getTaskById(taskId);
                if (t == null) return;
                editing = com.elysha.petcare.utils.ModelCopy.of(t);
                if (!loadedForm) fill(t);
            });
        }
    }

    private String[] labels(int[] res) {
        String[] out = new String[res.length];
        for (int i = 0; i < out.length; i++) out[i] = getString(res[i]);
        return out;
    }

    private void fill(CareTask t) {
        loadedForm = true;
        title.setText(t.getTitle());
        notes.setText(t.getDescription());
        selectedPetId = t.getPetId();
        selectedPlaceId = t.getPlaceId();
        int placeIdx = com.elysha.petcare.places.PlaceLinks.indexOf(places, selectedPlaceId);
        UiUtils.select(placeField, placeIdx < 0 ? getString(R.string.task_place_none) : places.get(placeIdx).getName());
        UiUtils.select(petField, t.getPetName() == null ? "" : t.getPetName());
        int ci = Choices.indexOf(Choices.CATEGORIES, t.getCategory());
        UiUtils.select(category, categoryLabels[ci < 0 ? Choices.CATEGORIES.length - 1 : ci]);
        int pi = Choices.indexOf(Choices.PRIORITIES, t.getPriority());
        UiUtils.select(priority, priorityLabels[pi < 0 ? 1 : pi]);
        reminder.setChecked(t.isReminderEnabled());
        if (t.getDueAt() != null) {
            java.time.LocalDateTime ldt = DateUtils.toLocalDateTime(t.getDueAt(), ZoneId.systemDefault());
            date = ldt.toLocalDate();
            hour = ldt.getHour();
            minute = ldt.getMinute();
            showDate();
            showTime();
        }
    }

    private void showDate() {
        dateField.setText(date == null ? "" : UiUtils.formatDate(this, DateUtils.toDate(date, 0, 0, ZoneId.systemDefault())));
    }

    private void showTime() {
        timeField.setText(hour == null ? "" : UiUtils.formatTime(this, hour, minute == null ? 0 : minute));
    }

    private String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString().trim();
    }

    private void save() {
        UiUtils.hideKeyboard(titleLayout);
        String t = text(title);
        FormErrors errs = vm.validate(t, selectedPetId, date, hour);
        UiUtils.setFieldError(titleLayout, errs.title, R.string.error_title_required, R.string.error_title_required);
        UiUtils.setFieldError(petLayout, errs.pet, R.string.error_pet_required, R.string.error_pet_required);
        UiUtils.setFieldError(dateLayout, errs.date, R.string.error_date_required, R.string.error_date_required);
        UiUtils.setFieldError(timeLayout, errs.time, R.string.error_time_required, R.string.error_time_required);
        if (errs.hasErrors()) {
            UiUtils.showFirstError(findViewById(R.id.root));
            return;
        }

        Pet pet = null;
        for (Pet p : pets) if (p.getId().equals(selectedPetId)) pet = p;
        if (pet == null) {
            UiUtils.showError(petLayout, getString(R.string.error_pet_required));
            UiUtils.showFirstError(findViewById(R.id.root));
            return;
        }
        CareTask task = editing != null ? editing : new CareTask();
        Date due = DateUtils.toDate(date, hour, minute == null ? 0 : minute, ZoneId.systemDefault());
        task.setTitle(t);
        task.setDescription(text(notes));
        task.setPetId(pet.getId());
        task.setPetName(pet.getName());
        task.setPlaceId(selectedPlaceId);
        int ci = UiUtils.selectedIndex(category, categoryLabels);
        task.setCategory(Choices.CATEGORIES[ci < 0 ? Choices.CATEGORIES.length - 1 : ci]);
        int pi = UiUtils.selectedIndex(priority, priorityLabels);
        task.setPriority(Choices.PRIORITIES[pi < 0 ? 1 : pi]);
        task.setDueAt(due);
        task.setReminderEnabled(reminder.isChecked());
        vm.save(task);
        finish();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (selectedPlaceId != null) out.putString(STATE_PLACE, selectedPlaceId);
        if (date != null) out.putString(STATE_DATE, date.toString());
        if (hour != null) out.putInt(STATE_HOUR, hour);
        if (minute != null) out.putInt(STATE_MIN, minute);
    }
}
