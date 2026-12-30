package com.elysha.petcare.ui.pets;

import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Allergy;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.data.model.FavouriteToy;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Vaccination;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.DateField;
import com.elysha.petcare.ui.common.PhotoSheet;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Allergies, vaccinations and favourite toys in the pet form. Entries are added and changed in a dialog and are saved
 * together with the pet, so leaving the form without saving changes nothing.
 */
class PetHealthEditor {
    /** The same limit as in firestore.rules. */
    private static final int MAX = 50;

    private final BaseActivity activity;
    private final Consumer<Consumer<Uri>> pickPhoto;
    private final HealthText text;
    private final HealthSection allergySection;
    private final HealthSection vaccinationSection;
    private final HealthSection toySection;
    private ArrayList<Allergy> allergies = new ArrayList<>();
    private ArrayList<Vaccination> vaccinations = new ArrayList<>();
    private ArrayList<FavouriteToy> toys = new ArrayList<>();

    /** {@code pickPhoto} opens the system photo picker and passes on what was chosen. */
    PetHealthEditor(BaseActivity activity, Consumer<Consumer<Uri>> pickPhoto) {
        this.activity = activity;
        this.pickPhoto = pickPhoto;
        text = new HealthText(activity);
        allergySection = new HealthSection(activity.findViewById(R.id.allergies), R.drawable.ic_allergy, R.string.health_allergies);
        vaccinationSection = new HealthSection(activity.findViewById(R.id.vaccinations), R.drawable.ic_vaccines, R.string.health_vaccinations);
        toySection = new HealthSection(activity.findViewById(R.id.toys), R.drawable.ic_toys, R.string.health_toys);
        allergySection.setAdd(R.string.health_add_allergy, v -> editAllergy(null));
        vaccinationSection.setAdd(R.string.health_add_vaccination, v -> editVaccination(null));
        toySection.setAdd(R.string.health_add_toy, v -> editToy(null));
        render();
    }

    void show(List<Allergy> a, List<Vaccination> v, List<FavouriteToy> t) {
        allergies = new ArrayList<>(a);
        vaccinations = new ArrayList<>(v);
        toys = new ArrayList<>(t);
        render();
    }

    void writeTo(Pet p) {
        p.setAllergies(allergies);
        p.setVaccinations(vaccinations);
        p.setFavouriteToys(toys);
    }

    void save(Bundle out) {
        out.putSerializable("health_allergies", allergies);
        out.putSerializable("health_vaccinations", vaccinations);
        out.putSerializable("health_toys", toys);
        out.putBooleanArray("health_open", new boolean[]{allergySection.isOpen(), vaccinationSection.isOpen(), toySection.isOpen()});
    }

    @SuppressWarnings({"unchecked", "deprecation"}) // the typed getSerializable needs API 33
    void restore(Bundle in) {
        allergies = (ArrayList<Allergy>) in.getSerializable("health_allergies");
        vaccinations = (ArrayList<Vaccination>) in.getSerializable("health_vaccinations");
        toys = (ArrayList<FavouriteToy>) in.getSerializable("health_toys");
        boolean[] open = in.getBooleanArray("health_open");
        allergySection.setOpen(open[0]);
        vaccinationSection.setOpen(open[1]);
        toySection.setOpen(open[2]);
        render();
    }

    private void render() {
        allergySection.show(allergies, text::allergy, this::editAllergy, a -> {
            allergies.remove(a);
            render();
        });
        vaccinationSection.show(vaccinations, text::vaccination, this::editVaccination, v -> {
            vaccinations.remove(v);
            render();
        });
        toySection.show(toys, text::toy, this::editToy, t -> {
            toys.remove(t);
            render();
        });
    }

    private void editAllergy(@Nullable Allergy old) {
        View v = form(R.layout.dialog_allergy, old == null && allergies.size() >= MAX);
        if (v == null) return;
        DateField date = new DateField(activity, v.findViewById(R.id.health_date_layout), false);
        String[] types = dropdown(v, R.id.health_type, Choices.ALLERGY_TYPE_LABELS, old == null ? -1 : Choices.indexOf(Choices.ALLERGY_TYPES, old.getType()));
        String[] severities = dropdown(v, R.id.health_severity, Choices.SEVERITY_LABELS, old == null ? -1 : Choices.indexOf(Choices.SEVERITIES, old.getSeverity()));
        if (old != null) {
            put(v, R.id.health_name_field, old.getName());
            put(v, R.id.health_notes, old.getNotes());
            date.set(old.getRecordedOn());
        }
        ask(v, old == null ? R.string.health_add_allergy : R.string.health_edit_allergy, () -> {
            if (!nameOk(v)) return false;
            Allergy a = new Allergy();
            a.setName(get(v, R.id.health_name_field));
            a.setType(Choices.ALLERGY_TYPES[UiUtils.selectedIndex(v.findViewById(R.id.health_type), types)]);
            a.setSeverity(Choices.SEVERITIES[UiUtils.selectedIndex(v.findViewById(R.id.health_severity), severities)]);
            a.setRecordedOn(date.asDate());
            a.setNotes(get(v, R.id.health_notes));
            put(allergies, old, a);
            return true;
        });
    }

    private void editVaccination(@Nullable Vaccination old) {
        View v = form(R.layout.dialog_vaccination, old == null && vaccinations.size() >= MAX);
        if (v == null) return;
        DateField given = new DateField(activity, v.findViewById(R.id.health_date_layout), false);
        DateField next = new DateField(activity, v.findViewById(R.id.health_next_layout), true);
        if (old != null) {
            put(v, R.id.health_name_field, old.getName());
            put(v, R.id.health_clinic, old.getClinic());
            put(v, R.id.health_notes, old.getNotes());
            given.set(old.getGivenOn());
            next.set(old.getNextDue());
        }
        ask(v, old == null ? R.string.health_add_vaccination : R.string.health_edit_vaccination, () -> {
            boolean ok = nameOk(v);
            int givenError = given.get() == null ? R.string.health_given_required : given.get().isAfter(LocalDate.now()) ? R.string.health_given_future : 0;
            int nextError = given.get() != null && next.get() != null && !next.get().isAfter(given.get()) ? R.string.health_next_after : 0;
            error(v, R.id.health_date_layout, givenError);
            error(v, R.id.health_next_layout, nextError);
            if (!ok || givenError != 0 || nextError != 0) return false;
            Vaccination n = new Vaccination();
            n.setName(get(v, R.id.health_name_field));
            n.setGivenOn(given.asDate());
            n.setNextDue(next.asDate());
            n.setClinic(get(v, R.id.health_clinic));
            n.setNotes(get(v, R.id.health_notes));
            put(vaccinations, old, n);
            return true;
        });
    }

    private void editToy(@Nullable FavouriteToy old) {
        View v = form(R.layout.dialog_toy, old == null && toys.size() >= MAX);
        if (v == null) return;
        String[] categories = dropdown(v, R.id.health_type, Choices.TOY_CATEGORY_LABELS, old == null ? -1 : Choices.indexOf(Choices.TOY_CATEGORIES, old.getCategory()));
        if (old != null) {
            put(v, R.id.health_name_field, old.getName());
            put(v, R.id.health_notes, old.getNotes());
        }
        FavouriteToy photo = new FavouriteToy(); // only its photo fields are used, so Cancel changes nothing
        if (old != null) {
            photo.setPhotoUrl(old.getPhotoUrl());
            photo.setPhotoId(old.getPhotoId());
            photo.setPendingPhoto(old.getPendingPhoto());
        }
        ImageView picture = v.findViewById(R.id.toy_photo);
        showToyPhoto(picture, photo);
        View.OnClickListener choose = x -> PhotoSheet.show(activity, R.string.toy_photo,
                photo.getPendingPhoto() != null || photo.getPhotoUrl() != null,
                () -> pickPhoto.accept(uri -> {
                    photo.setPendingPhoto(uri.toString());
                    photo.setPhotoUrl(null);
                    photo.setPhotoId(null);
                    showToyPhoto(picture, photo);
                }),
                () -> {
                    photo.setPendingPhoto(null);
                    photo.setPhotoUrl(null);
                    photo.setPhotoId(null);
                    showToyPhoto(picture, photo);
                });
        picture.setOnClickListener(choose);
        v.findViewById(R.id.toy_photo_choose).setOnClickListener(choose);
        ask(v, old == null ? R.string.health_add_toy : R.string.health_edit_toy, () -> {
            if (!nameOk(v)) return false;
            FavouriteToy t = new FavouriteToy();
            t.setName(get(v, R.id.health_name_field));
            t.setCategory(Choices.TOY_CATEGORIES[UiUtils.selectedIndex(v.findViewById(R.id.health_type), categories)]);
            t.setNotes(get(v, R.id.health_notes));
            t.setPhotoUrl(photo.getPhotoUrl());
            t.setPhotoId(photo.getPhotoId());
            t.setPendingPhoto(photo.getPendingPhoto());
            put(toys, old, t);
            return true;
        });
    }

    private static void showToyPhoto(ImageView view, FavouriteToy photo) {
        HealthSection.showPhoto(view, photo);
        if (view.getVisibility() == View.VISIBLE) return;
        view.setVisibility(View.VISIBLE);
        view.setImageResource(R.drawable.ic_pet_placeholder);
    }

    /** The dialog's fields, or null (with a message) when the list is full. */
    @Nullable
    private View form(int layout, boolean full) {
        if (full) {
            Snackbar.make(activity.findViewById(R.id.root), R.string.health_limit, Snackbar.LENGTH_LONG).show();
            return null;
        }
        return activity.getLayoutInflater().inflate(layout, null, false);
    }

    /** Replaces the old entry or adds a new one, then shows the list. */
    private <T> void put(List<T> list, @Nullable T old, T item) {
        int i = old == null ? -1 : list.indexOf(old);
        if (i < 0) list.add(item);
        else list.set(i, item);
        render();
    }

    /** The dialog only closes when {@code onSave} accepts the input. */
    private void ask(View form, int title, BooleanSupplier onSave) {
        AlertDialog d = new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setView(form)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        d.show();
        d.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (onSave.getAsBoolean()) d.dismiss();
        });
    }

    private String[] dropdown(View form, int id, int[] labelIds, int selected) {
        String[] labels = new String[labelIds.length];
        for (int i = 0; i < labels.length; i++) labels[i] = activity.getString(labelIds[i]);
        AutoCompleteTextView field = form.findViewById(id);
        UiUtils.setupDropdown(field, labels);
        UiUtils.select(field, labels[selected < 0 ? labels.length - 1 : selected]); // "Other" or "Not known"
        return labels;
    }

    private boolean nameOk(View form) {
        boolean ok = !Validators.isBlank(get(form, R.id.health_name_field));
        error(form, R.id.health_name_field_layout, ok ? 0 : R.string.health_name_required);
        return ok;
    }

    private void error(View form, int layout, int message) {
        ((TextInputLayout) form.findViewById(layout)).setError(message == 0 ? null : activity.getString(message));
    }

    private static String get(View form, int id) {
        CharSequence s = ((TextView) form.findViewById(id)).getText();
        return s == null ? "" : s.toString().trim();
    }

    private static void put(View form, int id, String value) { ((TextView) form.findViewById(id)).setText(value); }
}
