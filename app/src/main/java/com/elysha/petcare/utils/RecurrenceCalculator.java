package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.CareRoutine;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Works out which days a routine produces a task, with ids that make generation idempotent. */
public final class RecurrenceCalculator {
    private RecurrenceCalculator() {
    }

    /** Days (inclusive of {@code from}) within {@code horizonDays} on which the routine occurs. */
    public static List<LocalDate> occurrences(CareRoutine routine, LocalDate from, int horizonDays) {
        List<LocalDate> out = new ArrayList<>();
        if (routine == null || !routine.isActive() || from == null || horizonDays <= 0) return out;
        List<String> skipped = routine.getSkippedDates();
        for (int i = 0; i < horizonDays; i++) {
            LocalDate day = from.plusDays(i);
            if (!occursOn(routine, day)) continue;
            if (skipped != null && skipped.contains(DateUtils.dayKey(day))) continue;
            out.add(day);
        }
        return out;
    }

    public static boolean occursOn(CareRoutine routine, LocalDate day) {
        if (CareRoutine.WEEKLY.equals(routine.getFrequency())) {
            List<Long> days = routine.getDaysOfWeek();
            return days != null && days.contains((long) day.getDayOfWeek().getValue());
        }
        return true;
    }

    /** Same routine + same day always gives the same id, so a task is never created twice. */
    public static String taskId(String routineId, LocalDate day) {
        return routineId + "_" + DateUtils.dayKey(day).replace("-", "");
    }

    public static Date dueAt(CareRoutine routine, LocalDate day, ZoneId zone) {
        return DateUtils.toDate(day, routine.getHour(), routine.getMinute(), zone);
    }
}
