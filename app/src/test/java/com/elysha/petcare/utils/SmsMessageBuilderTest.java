package com.elysha.petcare.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.elysha.petcare.data.model.CareTask;

import org.junit.Test;

import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

public class SmsMessageBuilderTest {
    private static final ZoneId UTC = ZoneId.of("UTC");

    private CareTask task() {
        CareTask t = new CareTask();
        t.setPetName("Milo");
        t.setTitle("Evening feed");
        t.setDueAt(new Date(1_766_217_600_000L)); // 2025-12-20T08:00:00Z
        return t;
    }

    @Test
    public void messageNamesThePetTaskAndTime() {
        String m = SmsMessageBuilder.build(task(), "Elysha", UTC, Locale.ENGLISH);
        assertTrue(m.startsWith("PetCare task for Milo:\nEvening feed"));
        assertTrue(m.contains("When: Sat 20 Dec, 08:00"));
        assertTrue(m.endsWith("From: Elysha"));
    }

    @Test
    public void optionalPartsAreLeftOutWhenMissing() {
        CareTask t = new CareTask();
        String m = SmsMessageBuilder.build(t, "  ", UTC, Locale.ENGLISH);
        assertEquals("PetCare task for my pet:\nTask", m);
        assertFalse(m.contains("When:"));
        assertFalse(m.contains("From:"));
    }

    @Test
    public void descriptionIsIncludedTrimmed() {
        CareTask t = task();
        t.setDescription("  half a cup  ");
        assertTrue(SmsMessageBuilder.build(t, null, UTC, Locale.ENGLISH).contains("Details: half a cup"));
    }
}
