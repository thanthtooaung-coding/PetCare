package com.elysha.petcare.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Date helpers. Methods take the zone / "today" explicitly so they are easy to test. */
public final class DateUtils {
    private DateUtils() {
    }

    private static final DateTimeFormatter KEY = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US);

    public static LocalDate toLocalDate(Date date, ZoneId zone) {
        return Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate();
    }

    public static LocalDateTime toLocalDateTime(Date date, ZoneId zone) {
        return Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDateTime();
    }

    public static Date toDate(LocalDate day, int hour, int minute, ZoneId zone) {
        return Date.from(day.atTime(LocalTime.of(hour, minute)).atZone(zone).toInstant());
    }

    public static Date startOfDay(LocalDate day, ZoneId zone) {
        return Date.from(day.atStartOfDay(zone).toInstant());
    }

    /** Exclusive end of the day: the first instant of the next day. */
    public static Date endOfDay(LocalDate day, ZoneId zone) {
        return Date.from(day.plusDays(1).atStartOfDay(zone).toInstant());
    }

    public static String dayKey(LocalDate day) {
        return KEY.format(day);
    }

    public static boolean isSameDay(Date a, Date b, ZoneId zone) {
        return a != null && b != null && toLocalDate(a, zone).equals(toLocalDate(b, zone));
    }

    /** True when the date falls on the given day in the given zone. */
    public static boolean isOnDay(Date date, LocalDate day, ZoneId zone) {
        return date != null && toLocalDate(date, zone).equals(day);
    }

    /** Whole years and months between the birthday and today; never negative. */
    public static int[] ageYearsMonths(LocalDate birthday, LocalDate today) {
        if (birthday == null || today == null || birthday.isAfter(today)) return new int[]{0, 0};
        Period p = Period.between(birthday, today);
        return new int[]{p.getYears(), p.getMonths()};
    }

    /** Age text such as "3 yrs 2 mos", "5 mos", "2 wks". Null when the birthday is unknown or in the future. */
    public static String ageText(Date birthday, LocalDate today, ZoneId zone) {
        if (birthday == null) return null;
        LocalDate b = toLocalDate(birthday, zone);
        if (b.isAfter(today)) return null;
        int[] ym = ageYearsMonths(b, today);
        int years = ym[0];
        int months = ym[1];
        if (years > 0) {
            String y = years + (years == 1 ? " yr" : " yrs");
            return months > 0 ? y + " " + months + (months == 1 ? " mo" : " mos") : y;
        }
        if (months > 0) return months + (months == 1 ? " mo" : " mos");
        long days = java.time.temporal.ChronoUnit.DAYS.between(b, today);
        if (days >= 7) return (days / 7) + ((days / 7) == 1 ? " wk" : " wks");
        return days + (days == 1 ? " day" : " days");
    }
}
