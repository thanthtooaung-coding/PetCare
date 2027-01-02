package com.elysha.petcare.schedule;

import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.utils.DateUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Orders a routine's completion records for the history screen: newest first, one by one or per week. */
public final class RoutineHistory {
    private RoutineHistory() {
    }

    /** One week (Monday to Sunday) with the days on which the routine was completed. */
    public static final class Week {
        public final LocalDate monday;
        public final int count;
        private final Set<LocalDate> days;

        Week(LocalDate monday, int count, Set<LocalDate> days) {
            this.monday = monday;
            this.count = count;
            this.days = days;
        }

        public boolean doneOn(LocalDate day) { return days.contains(day); }
    }

    /** Records without a completion time can't be placed on a day, so they are left out. */
    public static List<TaskCompletion> newestFirst(List<TaskCompletion> records) {
        List<TaskCompletion> out = new ArrayList<>();
        for (TaskCompletion c : records) if (c.getCompletedAt() != null) out.add(c);
        Collections.sort(out, (a, b) -> b.getCompletedAt().compareTo(a.getCompletedAt()));
        return out;
    }

    public static Week week(List<TaskCompletion> records, LocalDate anyDay, ZoneId zone) {
        LocalDate monday = anyDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Set<LocalDate> days = new HashSet<>();
        int count = 0;
        for (TaskCompletion c : records) {
            if (c.getCompletedAt() == null) continue;
            LocalDate d = DateUtils.toLocalDate(c.getCompletedAt(), zone);
            if (d.isBefore(monday) || !d.isBefore(monday.plusDays(7))) continue;
            days.add(d);
            count++;
        }
        return new Week(monday, count, days);
    }

    public static final class Month {
        public final YearMonth month;
        private int completions;
        private final Set<LocalDate> days = new HashSet<>();

        private Month(YearMonth month) { this.month = month; }
        public int completed() { return completions; }
        public int distinctDays() { return days.size(); }
    }

    /** A late completion counts in the month it was recorded, like the daily timeline. */
    public static List<Month> months(List<TaskCompletion> records, ZoneId zone) {
        List<Month> out = new ArrayList<>();
        Month current = null;
        for (TaskCompletion c : newestFirst(records)) {
            LocalDate day = DateUtils.toLocalDate(c.getCompletedAt(), zone);
            YearMonth month = YearMonth.from(day);
            if (current == null || !current.month.equals(month)) {
                current = new Month(month);
                out.add(current);
            }
            current.completions++;
            current.days.add(day);
        }
        return out;
    }

    /** Every week with at least one record, newest first. */
    public static List<Week> weeks(List<TaskCompletion> records, ZoneId zone) {
        List<Week> out = new ArrayList<>();
        for (TaskCompletion c : newestFirst(records)) {
            Week w = week(records, DateUtils.toLocalDate(c.getCompletedAt(), zone), zone);
            if (out.isEmpty() || !out.get(out.size() - 1).monday.equals(w.monday)) out.add(w);
        }
        return out;
    }
}
