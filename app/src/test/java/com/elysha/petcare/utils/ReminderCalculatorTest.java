package com.elysha.petcare.utils;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.Date;

public class ReminderCalculatorTest {
    private static final Date NOW = new Date(1_800_000_000_000L);

    private static Date in(long minutes) {
        return new Date(NOW.getTime() + minutes * 60_000L);
    }

    @Test public void triggerIsLeadMinutesBeforeDue() {
        assertEquals(in(45), ReminderCalculator.triggerAt(in(60), 15));
        assertEquals(in(60), ReminderCalculator.triggerAt(in(60), 0));
        assertEquals("negative lead is treated as zero", in(60), ReminderCalculator.triggerAt(in(60), -5));
    }

    @Test public void onlyOpenFutureTasksWithRemindersOnAreKept() {
        assertTrue(ReminderCalculator.shouldRemind(true, false, in(10), NOW));
        assertFalse("reminder switched off", ReminderCalculator.shouldRemind(false, false, in(10), NOW));
        assertFalse("already completed", ReminderCalculator.shouldRemind(true, true, in(10), NOW));
        assertFalse("already overdue", ReminderCalculator.shouldRemind(true, false, in(-1), NOW));
        assertFalse("no due date", ReminderCalculator.shouldRemind(true, false, null, NOW));
    }

    @Test public void delayNeverNegative() {
        assertEquals(30 * 60_000L, ReminderCalculator.delayMillis(in(30), NOW));
        assertEquals(0L, ReminderCalculator.delayMillis(in(-30), NOW));
    }
}
