package com.elysha.petcare.expenses;

import com.elysha.petcare.R;

/** Expense categories, in the order they are shown, with the extra fields each one has (0 = field not used). */
public enum ExpenseCategory {
    FOOD(R.string.exp_cat_food, "FEEDING", R.string.exp_product, 0, 0, 0),
    GROOMING(R.string.exp_cat_grooming, "GROOMING", 0, R.string.exp_service, R.string.exp_groomer, R.string.exp_next_grooming),
    VETERINARY(R.string.exp_cat_vet, "VET", 0, R.string.exp_reason, R.string.exp_clinic, R.string.exp_next_visit),
    MEDICATION(R.string.exp_cat_medication, "MEDICATION", R.string.exp_medication_name, R.string.exp_purpose, R.string.exp_prescriber, 0),
    TOYS(R.string.exp_cat_toys, "TOYS", 0, 0, 0, 0),
    SUPPLIES(R.string.exp_cat_supplies, "SUPPLIES", 0, 0, 0, 0),
    OTHER(R.string.exp_cat_other, "OTHER", 0, 0, 0, 0);

    public final int label;
    /** Key for {@code CategoryStyle}; the care task categories where they match. */
    public final String style;
    public final int productHint;
    public final int purposeHint;
    public final int providerHint;
    public final int nextDateHint;

    ExpenseCategory(int label, String style, int productHint, int purposeHint, int providerHint, int nextDateHint) {
        this.label = label;
        this.style = style;
        this.productHint = productHint;
        this.purposeHint = purposeHint;
        this.providerHint = providerHint;
        this.nextDateHint = nextDateHint;
    }

    /** Dosage, start and end date. */
    public boolean hasCourse() { return this == MEDICATION; }

    /** Unknown keys (written by a newer version, for example) count as OTHER. */
    public static ExpenseCategory of(String key) {
        for (ExpenseCategory c : values()) if (c.name().equals(key)) return c;
        return OTHER;
    }
}
