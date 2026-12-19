package com.elysha.petcare.utils;

import java.util.Date;

/** Pure reminder timing rules. */
public final class ReminderCalculator {
    private ReminderCalculator() {
    }

    public static final int[] LEAD_OPTIONS = {0, 15, 30, 60};
    public static final int DEFAULT_LEAD = 15;

    public static Date triggerAt(Date dueAt, int leadMinutes) {
        return new Date(dueAt.getTime() - Math.max(0, leadMinutes) * 60_000L);
    }

    /**
     * A reminder is worth keeping when the task is open and its trigger time is still ahead
     * (or the due time is ahead, in which case it fires immediately).
     */
    public static boolean shouldRemind(boolean reminderEnabled, boolean completed, Date dueAt, Date now) {
        if (!reminderEnabled || completed || dueAt == null || now == null) return false;
        return dueAt.after(now);
    }

    /** Time to wait before firing; zero when the trigger is already in the past. */
    public static long delayMillis(Date triggerAt, Date now) {
        return Math.max(0, triggerAt.getTime() - now.getTime());
    }
}
