package com.elysha.petcare.ui.common;

import android.content.res.ColorStateList;
import android.widget.ImageView;

import com.elysha.petcare.R;
import com.google.android.material.color.MaterialColors;

/** Icon and container colour for each task category, so categories never rely on colour alone. */
public final class CategoryStyle {
    private CategoryStyle() {
    }

    public static int icon(String category) {
        if (category == null) return R.drawable.ic_cat_other;
        switch (category) {
            case "FEEDING": return R.drawable.ic_cat_feeding;
            case "WALK": return R.drawable.ic_cat_walk;
            case "GROOMING": return R.drawable.ic_cat_grooming;
            case "MEDICATION": return R.drawable.ic_cat_medication;
            case "VET": return R.drawable.ic_cat_vet;
            case "HYGIENE": return R.drawable.ic_cat_hygiene;
            default: return R.drawable.ic_cat_other;
        }
    }

    private static int container(String category) {
        if (category == null) return com.google.android.material.R.attr.colorSurfaceContainerHigh;
        switch (category) {
            case "FEEDING": return com.google.android.material.R.attr.colorSecondaryContainer;
            case "WALK": return com.google.android.material.R.attr.colorTertiaryContainer;
            case "GROOMING": return com.google.android.material.R.attr.colorPrimaryContainer;
            case "MEDICATION":
            case "VET": return com.google.android.material.R.attr.colorErrorContainer;
            default: return com.google.android.material.R.attr.colorSurfaceContainerHighest;
        }
    }

    private static int onContainer(String category) {
        if (category == null) return com.google.android.material.R.attr.colorOnSurfaceVariant;
        switch (category) {
            case "FEEDING": return com.google.android.material.R.attr.colorOnSecondaryContainer;
            case "WALK": return com.google.android.material.R.attr.colorOnTertiaryContainer;
            case "GROOMING": return com.google.android.material.R.attr.colorOnPrimaryContainer;
            case "MEDICATION":
            case "VET": return com.google.android.material.R.attr.colorOnErrorContainer;
            default: return com.google.android.material.R.attr.colorOnSurface;
        }
    }

    /** Sets icon, tint and a rounded container background on the badge. */
    public static void apply(ImageView badge, String category) {
        badge.setImageResource(icon(category));
        badge.setImageTintList(ColorStateList.valueOf(MaterialColors.getColor(badge, onContainer(category))));
        badge.setBackgroundTintList(ColorStateList.valueOf(MaterialColors.getColor(badge, container(category))));
    }
}
