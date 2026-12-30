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

    public static final String[] ALLERGY_TYPES = {"FOOD", "MEDICATION", "ENVIRONMENT", "INSECT", "OTHER"};
    public static final int[] ALLERGY_TYPE_LABELS = {R.string.allergy_food, R.string.allergy_medication, R.string.allergy_environment,
            R.string.allergy_insect, R.string.allergy_other};
    public static final String[] SEVERITIES = {"MILD", "MODERATE", "SEVERE", "UNKNOWN"};
    public static final int[] SEVERITY_LABELS = {R.string.severity_mild, R.string.severity_moderate, R.string.severity_severe, R.string.severity_unknown};
    public static final String[] TOY_CATEGORIES = {"BALL", "CHEW", "PLUSH", "PUZZLE", "OTHER"};
    public static final int[] TOY_CATEGORY_LABELS = {R.string.toy_ball, R.string.toy_chew, R.string.toy_plush, R.string.toy_puzzle, R.string.toy_other};

    /** The label of a key; an unknown key gets the last label ("Other" or "Not known"). */
    public static int label(String[] keys, int[] labels, String key) {
        int i = indexOf(keys, key);
        return labels[i < 0 ? labels.length - 1 : i];
    }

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
