package com.elysha.petcare.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;

import org.junit.Test;

import java.util.Arrays;

/** Edit screens change a copy so the list adapter's own item is never modified before the snapshot arrives. */
public class ModelCopyTest {
    @Test
    public void copyHasTheSameValuesButIsAnotherObject() {
        Pet p = new Pet();
        p.setId("p1");
        p.setName("Milo");
        p.setWeight(4.2);
        Pet c = ModelCopy.of(p);
        assertNotSame(p, c);
        assertEquals("p1", c.getId());
        assertEquals("Milo", c.getName());
        assertEquals(4.2, c.getWeight(), 0.0);
    }

    @Test
    public void changingTheCopyLeavesTheOriginalUntouched() {
        CareTask t = new CareTask();
        t.setTitle("Feed");
        CareTask c = ModelCopy.of(t);
        c.setTitle("Dinner");
        assertEquals("Feed", t.getTitle());
    }

    @Test
    public void listsAreCopiedNotShared() {
        CareRoutine r = new CareRoutine();
        r.setDaysOfWeek(Arrays.asList(1L, 3L));
        CareRoutine c = ModelCopy.of(r);
        assertNotSame(r.getDaysOfWeek(), c.getDaysOfWeek());
        assertEquals(r.getDaysOfWeek(), c.getDaysOfWeek());
        c.getSkippedDates().add("2026-12-25");
        assertEquals(0, r.getSkippedDates().size());
    }

    @Test
    public void nullStaysNull() {
        assertEquals(null, ModelCopy.of((Pet) null));
    }
}
