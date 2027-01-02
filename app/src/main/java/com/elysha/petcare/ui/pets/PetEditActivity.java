package com.elysha.petcare.ui.pets;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.PhotoSheet;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;
import com.elysha.petcare.viewmodel.FormErrors;
import com.elysha.petcare.viewmodel.PetViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

public class PetEditActivity extends BaseActivity {
    private static final String EXTRA_ID = "pet_id";
    private static final String STATE_PHOTO = "photo";
    private static final String STATE_REMOVE = "remove";
    private static final String STATE_BIRTHDAY = "birthday";

    public static Intent intent(Context c, String petId) {
        return new Intent(c, PetEditActivity.class).putExtra(EXTRA_ID, petId);
    }

    private PetViewModel vm;
    private Pet editing;
    private Uri newPhoto;
    private boolean removePhoto;
    private LocalDate birthday;
    private boolean saving;

    private TextInputLayout nameLayout;
    private TextInputLayout speciesLayout;
    private TextInputLayout weightLayout;
    private TextInputLayout birthdayLayout;
    private TextInputEditText name;
    private TextInputEditText breed;
    private TextInputEditText weight;
    private TextInputEditText notes;
    private TextInputEditText birthdayField;
    private AutoCompleteTextView species;
    private AutoCompleteTextView gender;
    private ShapeableImageView photo;
    private LinearProgressIndicator progress;
    private View saveButton;
    private String[] genderLabels;
    private PetHealthEditor health;

    private final ActivityResultLauncher<PickVisualMediaRequest> picker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    newPhoto = uri;
                    removePhoto = false;
                    photo.setTag(R.id.image_loader_tag, null);
                    photo.setImageURI(uri);
                }
            });

    /** Set while the picker is open for a toy; gone when the screen was recreated meanwhile, and the dialog with it. */
    private java.util.function.Consumer<Uri> onToyPhoto;
    private final ActivityResultLauncher<PickVisualMediaRequest> toyPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null && onToyPhoto != null) onToyPhoto.accept(uri);
                onToyPhoto = null;
            });

    private static PickVisualMediaRequest imagesOnly() {
        return new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build();
    }

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_pet_edit);
        applyInsets();
        vm = viewModel(PetViewModel.class);
        nameLayout = findViewById(R.id.name_layout);
        speciesLayout = findViewById(R.id.species_layout);
        weightLayout = findViewById(R.id.weight_layout);
        birthdayLayout = findViewById(R.id.birthday_layout);
        name = findViewById(R.id.name);
        breed = findViewById(R.id.breed);
        weight = findViewById(R.id.weight);
        notes = findViewById(R.id.notes);
        birthdayField = findViewById(R.id.birthday);
        species = findViewById(R.id.species);
        gender = findViewById(R.id.gender);
        photo = findViewById(R.id.photo);
        progress = findViewById(R.id.progress);
        saveButton = findViewById(R.id.save);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        UiUtils.setupDropdown(species, Choices.SPECIES);
        species.setOnItemClickListener((parent, view, position, id) -> {
            if (newPhoto == null && (removePhoto || editing == null || editing.getPhotoUrl() == null)) {
                container.imageLoader.loadPet(photo, null, 480, Choices.SPECIES[position]);
            }
        });
        genderLabels = new String[Choices.GENDERS.length];
        for (int i = 0; i < genderLabels.length; i++) genderLabels[i] = getString(Choices.GENDER_LABELS[i]);
        UiUtils.setupDropdown(gender, genderLabels);

        health = new PetHealthEditor(this, onPicked -> {
            onToyPhoto = onPicked;
            toyPicker.launch(imagesOnly());
        });

        String id = getIntent().getStringExtra(EXTRA_ID);
        if (state == null) {
            UiUtils.select(gender, genderLabels[genderLabels.length - 1]);
            photo.setImageResource(R.drawable.ic_pet_placeholder);
        }

        View.OnClickListener pickBirthday = v -> UiUtils.pickDate(getSupportFragmentManager(), birthday, false, d -> {
            birthday = d;
            showBirthday();
        });
        birthdayField.setOnClickListener(pickBirthday);
        birthdayLayout.setEndIconOnClickListener(pickBirthday);

        View.OnClickListener photoOptions = v -> showPhotoSheet();
        findViewById(R.id.choose_photo).setOnClickListener(photoOptions);
        photo.setOnClickListener(photoOptions);
        saveButton.setOnClickListener(v -> save());

        if (id != null) {
            toolbar.setTitle(R.string.edit_pet);
            vm.getPets().observe(this, r -> {
                if (editing == null && r != null && r.isSuccess()) {
                    Pet p = vm.getPetById(id);
                    if (p != null) {
                        editing = com.elysha.petcare.utils.ModelCopy.of(p);
                        if (state == null) fill(p);
                        else if (newPhoto == null && !removePhoto) {
                            container.imageLoader.loadPet(photo, p.getPhotoUrl(), 480, species.getText().toString());
                        }
                    }
                }
            });
        }
        if (state != null) {
            String uri = state.getString(STATE_PHOTO);
            if (uri != null) {
                newPhoto = Uri.parse(uri);
                photo.setImageURI(newPhoto);
            }
            removePhoto = state.getBoolean(STATE_REMOVE);
            health.restore(state);
            String b = state.getString(STATE_BIRTHDAY);
            if (b != null) {
                birthday = LocalDate.parse(b);
                showBirthday();
            }
        }

        vm.getSaveState().observe(this, r -> {
            if (r == null || !saving) return;
            progress.setVisibility(r.isLoading() ? View.VISIBLE : View.INVISIBLE);
            saveButton.setEnabled(!r.isLoading());
            if (r.isSuccess()) {
                finish();
            } else if (r.isError()) {
                saving = false;
                Snackbar.make(findViewById(R.id.root), ErrorMapper.message(r.error), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onRestoreInstanceState(Bundle state) {
        super.onRestoreInstanceState(state);
        if (newPhoto == null && (removePhoto || editing == null)) {
            container.imageLoader.loadPet(photo, null, 480, species.getText().toString());
        }
    }

    private void fill(Pet p) {
        name.setText(p.getName());
        UiUtils.select(species, p.getSpecies() == null ? "" : p.getSpecies());
        breed.setText(p.getBreed());
        int gi = Choices.indexOf(Choices.GENDERS, p.getGender());
        UiUtils.select(gender, genderLabels[gi < 0 ? genderLabels.length - 1 : gi]);
        if (p.getBirthday() != null) {
            birthday = DateUtils.toLocalDate(p.getBirthday(), ZoneId.systemDefault());
            showBirthday();
        }
        if (p.getWeight() != null) weight.setText(String.format(Locale.US, "%s", trim(p.getWeight())));
        notes.setText(p.getDescription());
        health.show(p.getAllergies(), p.getVaccinations(), p.getFavouriteToys());
        container.imageLoader.loadPet(photo, p.getPhotoUrl(), 480, p.getSpecies());
    }

    private static String trim(double d) {
        return d == Math.rint(d) ? String.valueOf((long) d) : String.valueOf(d);
    }

    private void showBirthday() {
        birthdayField.setText(birthday == null ? "" : UiUtils.formatDate(this, DateUtils.toDate(birthday, 0, 0, ZoneId.systemDefault())));
    }

    private String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString().trim();
    }

    private void showPhotoSheet() {
        boolean hasPhoto = newPhoto != null || (!removePhoto && editing != null && editing.getPhotoUrl() != null);
        PhotoSheet.show(this, R.string.pet_photo, hasPhoto,
                () -> picker.launch(imagesOnly()),
                () -> {
                    newPhoto = null;
                    removePhoto = true;
                    container.imageLoader.loadPet(photo, null, 480, species.getText().toString());
                });
    }

    private void save() {
        UiUtils.hideKeyboard(saveButton);
        String n = text(name);
        String sp = species.getText() == null ? "" : species.getText().toString().trim();
        String w = text(weight);
        Date bday = birthday == null ? null : DateUtils.toDate(birthday, 0, 0, ZoneId.systemDefault());
        FormErrors errs = vm.validate(n, sp, w, bday, ZoneId.systemDefault(), LocalDate.now());
        UiUtils.setFieldError(nameLayout, errs.name, R.string.error_pet_name_required, R.string.error_pet_name_required);
        UiUtils.setFieldError(speciesLayout, errs.species, R.string.error_species_required, R.string.error_species_required);
        UiUtils.setFieldError(weightLayout, errs.weight, R.string.error_weight_invalid, R.string.error_weight_invalid);
        UiUtils.setFieldError(birthdayLayout, errs.date, R.string.error_birthday_future, R.string.error_birthday_future);
        if (errs.hasErrors()) {
            UiUtils.showFirstError(findViewById(R.id.root));
            return;
        }

        Pet p = editing != null ? editing : new Pet();
        String oldPhoto = editing == null ? null : editing.getPhotoUrl();
        p.setName(n);
        p.setSpecies(sp);
        p.setBreed(text(breed));
        int gi = UiUtils.selectedIndex(gender, genderLabels);
        p.setGender(Choices.GENDERS[gi < 0 ? Choices.GENDERS.length - 1 : gi]);
        p.setBirthday(bday);
        p.setWeight(Validators.parseWeight(w));
        p.setDescription(text(notes));
        health.writeTo(p);
        saving = true;
        vm.savePet(p, newPhoto, removePhoto, oldPhoto);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (newPhoto != null) out.putString(STATE_PHOTO, newPhoto.toString());
        out.putBoolean(STATE_REMOVE, removePhoto);
        health.save(out);
        if (birthday != null) out.putString(STATE_BIRTHDAY, birthday.toString());
    }
}
