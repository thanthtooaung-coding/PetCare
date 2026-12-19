package com.elysha.petcare.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Choices;
import com.elysha.petcare.ui.common.CategoryStyle;

import org.junit.Test;

public class CategoryStyleTest {
    @Test
    public void everyCategoryHasItsOwnIcon() {
        java.util.Set<Integer> icons = new java.util.HashSet<>();
        for (String c : Choices.CATEGORIES) icons.add(CategoryStyle.icon(c));
        assertEquals("each category must be distinguishable by icon, not only colour", Choices.CATEGORIES.length, icons.size());
    }

    @Test
    public void unknownOrMissingCategoryFallsBackToOther() {
        assertEquals(R.drawable.ic_cat_other, CategoryStyle.icon(null));
        assertEquals(R.drawable.ic_cat_other, CategoryStyle.icon("SOMETHING_NEW"));
        assertNotEquals(R.drawable.ic_cat_other, CategoryStyle.icon("FEEDING"));
    }
}
