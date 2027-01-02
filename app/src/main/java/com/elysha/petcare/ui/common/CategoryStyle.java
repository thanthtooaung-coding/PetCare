package com.elysha.petcare.ui.common;

import android.content.res.ColorStateList;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;

/** Icon and container colour for each task category and for the two expense categories that no task has, so categories never rely on colour alone. */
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
            case "TOYS": return R.drawable.ic_toys;
            case "SUPPLIES": return R.drawable.ic_store;
            default: return R.drawable.ic_cat_other;
        }
    }

    /** Background and icon colour. Red stays reserved for errors and for actions that delete something. */
    private static int[] colors(String category) {
        if (category != null) {
            switch (category) {
                case "FEEDING":
                case "TOYS": return new int[]{R.color.tertiary_container, R.color.on_tertiary_container};
                case "WALK": return new int[]{R.color.success_container, R.color.on_success_container};
                case "GROOMING": return new int[]{R.color.secondary_container, R.color.on_secondary_container};
                case "MEDICATION": return new int[]{R.color.warning_container, R.color.on_warning_container};
                case "HYGIENE": return new int[]{R.color.sky_container, R.color.on_sky_container};
                case "VET": return new int[]{R.color.primary_container, R.color.on_primary_container};
                default: break;
            }
        }
        return new int[]{R.color.surface_container_highest, R.color.on_surface_variant};
    }

    /** Sets icon, tint and a rounded container background on the badge. */
    public static void apply(ImageView badge, String category) {
        int[] colors = colors(category);
        badge.setImageResource(icon(category));
        badge.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(badge.getContext(), colors[1])));
        badge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(badge.getContext(), colors[0])));
    }
}
