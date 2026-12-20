package com.elysha.petcare.data.model;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.elysha.petcare.R;

/** Kinds of saved place. The enum name is what is stored in Firestore. */
public enum PlaceCategory {
    VETERINARY(R.string.place_cat_veterinary, R.drawable.ic_cat_vet, R.color.place_vet),
    GROOMING(R.string.place_cat_grooming, R.drawable.ic_cat_grooming, R.color.place_grooming),
    DOG_PARK(R.string.place_cat_dog_park, R.drawable.ic_cat_walk, R.color.place_park),
    PET_SHOP(R.string.place_cat_pet_shop, R.drawable.ic_store, R.color.place_shop),
    SHELTER(R.string.place_cat_shelter, R.drawable.ic_home_heart, R.color.place_shelter),
    OTHER(R.string.place_cat_other, R.drawable.ic_place, R.color.place_other);

    public final @StringRes int label;
    public final @DrawableRes int icon;
    public final @ColorRes int color;

    PlaceCategory(int label, int icon, int color) {
        this.label = label;
        this.icon = icon;
        this.color = color;
    }

    /** Unknown or missing values fall back to OTHER, so a record written by a newer app version still opens. */
    public static PlaceCategory fromStored(String value) {
        if (value != null) {
            for (PlaceCategory c : values()) if (c.name().equals(value)) return c;
        }
        return OTHER;
    }

    public static boolean isValid(String value) {
        if (value == null) return false;
        for (PlaceCategory c : values()) if (c.name().equals(value)) return true;
        return false;
    }
}
