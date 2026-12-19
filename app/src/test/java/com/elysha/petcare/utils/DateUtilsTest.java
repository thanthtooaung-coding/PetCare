package com.elysha.petcare.utils;

import static org.junit.Assert.*;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class DateUtilsTest {
    private static final ZoneId BKK = ZoneId.of("Asia/Bangkok");

    @Test public void roundTripDateAndTime() {
        Date d = DateUtils.toDate(LocalDate.of(2026, 3, 5), 7, 30, BKK);
        assertEquals(LocalDate.of(2026, 3, 5).atTime(7, 30), DateUtils.toLocalDateTime(d, BKK));
    }

    @Test public void dayBoundaries() {
        LocalDate day = LocalDate.of(2026, 3, 5);
        Date start = DateUtils.startOfDay(day, BKK);
        Date end = DateUtils.endOfDay(day, BKK);
        assertTrue(DateUtils.isOnDay(start, day, BKK));
        assertTrue(DateUtils.isOnDay(new Date(end.getTime() - 1), day, BKK));
        // endOfDay is an exclusive bound: it is the first instant of the next day
        assertFalse(DateUtils.isOnDay(end, day, BKK));
        assertEquals(DateUtils.startOfDay(day.plusDays(1), BKK), end);
        assertFalse(DateUtils.isOnDay(new Date(start.getTime() - 1), day, BKK));
    }

    @Test public void dayKeyIsIsoDate() {
        assertEquals("2026-03-05", DateUtils.dayKey(LocalDate.of(2026, 3, 5)));
    }

    @Test public void sameDay() {
        Date a = DateUtils.toDate(LocalDate.of(2026, 1, 1), 0, 5, BKK);
        Date b = DateUtils.toDate(LocalDate.of(2026, 1, 1), 23, 55, BKK);
        Date c = DateUtils.toDate(LocalDate.of(2026, 1, 2), 0, 5, BKK);
        assertTrue(DateUtils.isSameDay(a, b, BKK));
        assertFalse(DateUtils.isSameDay(b, c, BKK));
    }

    @Test public void ageYearsAndMonths() {
        int[] ym = DateUtils.ageYearsMonths(LocalDate.of(2023, 1, 15), LocalDate.of(2026, 3, 14));
        assertArrayEquals(new int[]{3, 1}, ym);
        ym = DateUtils.ageYearsMonths(LocalDate.of(2023, 1, 15), LocalDate.of(2026, 3, 15));
        assertArrayEquals(new int[]{3, 2}, ym);
    }

    @Test public void ageText() {
        LocalDate today = LocalDate.of(2026, 3, 15);
        Date b = DateUtils.toDate(LocalDate.of(2023, 1, 15), 0, 0, BKK);
        assertEquals("3 yrs 2 mos", DateUtils.ageText(b, today, BKK));
        assertEquals("1 yr", DateUtils.ageText(DateUtils.toDate(LocalDate.of(2025, 3, 15), 0, 0, BKK), today, BKK));
        assertEquals("2 mos", DateUtils.ageText(DateUtils.toDate(LocalDate.of(2026, 1, 15), 0, 0, BKK), today, BKK));
        assertNull(DateUtils.ageText(null, today, BKK));
        assertNull("future birthday has no age", DateUtils.ageText(DateUtils.toDate(LocalDate.of(2027, 1, 1), 0, 0, BKK), today, BKK));
    }
}
