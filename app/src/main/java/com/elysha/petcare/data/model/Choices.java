package com.elysha.petcare.data.model;

import com.elysha.petcare.R;

/** Fixed option lists stored as stable keys, displayed through string resources. */
public final class Choices {
    private Choices() {
    }

    public static final String[] SPECIES = {"Dog", "Cat", "Bird", "Rabbit", "Fish", "Reptile", "Small pet", "Other"};
    public static final String[] GENDERS = {"MALE", "FEMALE", "UNKNOWN"};
    public static final int[] GENDER_LABELS = {R.string.gender_male, R.string.gender_female, R.string.gender_unknown};

    public static final String[] CATEGORIES = {"FEEDING", "WALK", "GROOMING", "MEDICATION", "VET", "HYGIENE", "OTHER"};
    public static final int[] CATEGORY_LABELS = {R.string.cat_feeding, R.string.cat_walk, R.string.cat_grooming,
            R.string.cat_medication, R.string.cat_vet, R.string.cat_hygiene, R.string.cat_other};

    public static final String[] PRIORITIES = {"LOW", "MEDIUM", "HIGH"};
    public static final int[] PRIORITY_LABELS = {R.string.priority_low, R.string.priority_medium, R.string.priority_high};

    public static int indexOf(String[] keys, String key) {
        if (key == null) return -1;
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(key)) return i;
        }
        return -1;
    }

    public static int categoryLabel(String key) {
        int i = indexOf(CATEGORIES, key);
        return CATEGORY_LABELS[i < 0 ? CATEGORIES.length - 1 : i];
    }

    public static int priorityLabel(String key) {
        int i = indexOf(PRIORITIES, key);
        return PRIORITY_LABELS[i < 0 ? 1 : i];
    }

    public static int genderLabel(String key) {
        int i = indexOf(GENDERS, key);
        return GENDER_LABELS[i < 0 ? 2 : i];
    }
}
