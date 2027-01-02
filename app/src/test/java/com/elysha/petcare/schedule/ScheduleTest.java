package com.elysha.petcare.schedule;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.*;
import com.elysha.petcare.utils.DateUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class ScheduleTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Yangon");
    /** Wednesday. */
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);
    private static final Date NOW = DateUtils.toDate(TODAY, 12, 0, ZONE);

    private static SchedulePeriod week(LocalDate d) { return new SchedulePeriod(SchedulePeriod.Mode.WEEK, d); }
    private static SchedulePeriod day(LocalDate d) { return new SchedulePeriod(SchedulePeriod.Mode.DAY, d); }

    private static CareTask task(String id, LocalDate day, int hour, int minute, boolean done) {
        CareTask t = new CareTask();
        t.setId(id);
        t.setPetId("p1");
        t.setTitle(id);
        t.setDueAt(DateUtils.toDate(day, hour, minute, ZONE));
        t.setCompleted(done);
        return t;
    }

    private static CareRoutine daily(int hour) {
        CareRoutine r = new CareRoutine();
        r.setId("r1");
        r.setPetId("p1");
        r.setTitle("Breakfast");
        r.setFrequency("DAILY");
        r.setHour(hour);
        r.setActive(true);
        return r;
    }

    private static List<ScheduleRow> build(SchedulePeriod p, List<CareTask> tasks, List<CareRoutine> routines) {
        return ScheduleBuilder.build(p, tasks, routines, null, null, NOW, ZONE);
    }

    private static List<String> keys(List<ScheduleRow> rows) {
        List<String> out = new ArrayList<>();
        for (ScheduleRow r : rows) out.add(r.type + " " + (r.task == null ? r.day : r.task.getId()));
        return out;
    }

    // ---- Periods ----

    @Test public void aWeekRunsFromMondayToSundayAlsoAcrossAYear() {
        SchedulePeriod w = week(TODAY);
        assertEquals(LocalDate.of(2026, 12, 28), w.start());
        assertEquals(LocalDate.of(2027, 1, 4), w.end());
        assertEquals(7, w.days().size());
        assertEquals(LocalDate.of(2027, 1, 4), w.next().start());
        assertEquals(LocalDate.of(2026, 12, 21), w.previous().start());
    }

    @Test public void mondayAndSundayBelongToTheSameWeek() {
        assertEquals(week(LocalDate.of(2026, 12, 28)).start(), week(LocalDate.of(2027, 1, 3)).start());
        assertNotEquals(week(LocalDate.of(2027, 1, 3)).start(), week(LocalDate.of(2027, 1, 4)).start());
    }

    @Test public void daysStepOverMonthEndsAndLeapDays() {
        assertEquals(LocalDate.of(2028, 2, 29), day(LocalDate.of(2028, 2, 28)).next().anchor);
        assertEquals(LocalDate.of(2027, 1, 1), day(LocalDate.of(2026, 12, 31)).next().anchor);
        assertEquals(LocalDate.of(2026, 11, 30), day(LocalDate.of(2026, 12, 1)).previous().anchor);
    }

    // ---- Daily ----

    @Test public void aDayHoldsTasksFromMidnightToMidnightInTimeOrder() {
        List<ScheduleRow> rows = build(day(TODAY), Arrays.asList(
                task("last", TODAY, 23, 59, false), task("first", TODAY, 0, 0, true),
                task("before", TODAY.minusDays(1), 23, 59, false), task("after", TODAY.plusDays(1), 0, 0, false)), null);
        assertEquals(Arrays.asList("TASK first", "TASK last"), keys(rows));
    }

    @Test public void aDayWithoutTasksIsEmpty() {
        assertTrue(build(day(TODAY), new ArrayList<>(), null).isEmpty());
    }

    // ---- Weekly ----

    @Test public void theWeekHasAHeaderPerDayWithCountsAndANoteForEmptyDays() {
        List<ScheduleRow> rows = build(week(TODAY), Arrays.asList(task("a", TODAY, 8, 0, true), task("b", TODAY, 9, 0, false)), null);
        assertEquals("7 headers, 2 tasks, 6 empty days", 15, rows.size());
        ScheduleRow wednesday = rows.get(4);
        assertEquals(TODAY, wednesday.day);
        assertEquals(2, wednesday.total);
        assertEquals(1, wednesday.done);
        assertEquals(ScheduleRow.Type.NOTHING, rows.get(1).type);
    }

    // ---- Routines ----

    @Test public void anOccurrenceThatHasATaskIsNotShownTwice() {
        LocalDate friday = LocalDate.of(2027, 1, 1);
        List<ScheduleRow> rows = build(day(friday), Collections.singletonList(task("r1_20270101", friday, 8, 0, false)), Collections.singletonList(daily(8)));
        assertEquals(Collections.singletonList("TASK r1_20270101"), keys(rows));
    }

    @Test public void daysBeyondTheGeneratedWeekShowPlannedOccurrences() {
        LocalDate later = TODAY.plusDays(20);
        assertEquals(Collections.singletonList("PLANNED r1_20270119"), keys(build(day(later), new ArrayList<>(), Collections.singletonList(daily(8)))));
    }

    @Test public void theRoutinePlansNothingInThePastAndSkipsDeletedDays() {
        CareRoutine r = daily(8);
        assertTrue("yesterday", build(day(TODAY.minusDays(1)), new ArrayList<>(), Collections.singletonList(r)).isEmpty());
        assertTrue("this morning", build(day(TODAY), new ArrayList<>(), Collections.singletonList(r)).isEmpty());
        r.setSkippedDates(new ArrayList<>(Collections.singletonList(DateUtils.dayKey(TODAY.plusDays(10)))));
        assertTrue("skipped", build(day(TODAY.plusDays(10)), new ArrayList<>(), Collections.singletonList(r)).isEmpty());
    }

    @Test public void filtersApplyToTasksAndPlannedOccurrences() {
        List<CareTask> tasks = Arrays.asList(task("done", TODAY, 8, 0, true), task("late", TODAY, 9, 0, false), task("later", TODAY, 20, 0, false));
        List<CareRoutine> routines = Collections.singletonList(daily(21));
        assertEquals(Collections.singletonList("TASK done"), keys(ScheduleBuilder.build(day(TODAY), tasks, routines, TaskStatus.COMPLETED, null, NOW, ZONE)));
        assertEquals(Collections.singletonList("TASK late"), keys(ScheduleBuilder.build(day(TODAY), tasks, routines, TaskStatus.OVERDUE, null, NOW, ZONE)));
        assertEquals(Arrays.asList("TASK later", "PLANNED r1_20261230"), keys(ScheduleBuilder.build(day(TODAY), tasks, routines, TaskStatus.PENDING, null, NOW, ZONE)));
        assertTrue(ScheduleBuilder.build(day(TODAY), tasks, routines, null, "p2", NOW, ZONE).isEmpty());
    }

    @Test public void aDayWithADaylightSavingChangeKeepsItsTasks() {
        ZoneId berlin = ZoneId.of("Europe/Berlin");
        LocalDate change = LocalDate.of(2027, 3, 28); // 23 hours long
        CareTask t = new CareTask();
        t.setId("t");
        t.setDueAt(DateUtils.toDate(change, 23, 30, berlin));
        assertEquals(1, ScheduleBuilder.build(day(change), Collections.singletonList(t), null, null, null, NOW, berlin).size());
        assertTrue(ScheduleBuilder.build(day(change.plusDays(1)), Collections.singletonList(t), null, null, null, NOW, berlin).isEmpty());
    }

    // ---- Routine history ----

    private static TaskCompletion done(LocalDate day, int hour) {
        TaskCompletion c = new TaskCompletion();
        c.setCompletedAt(DateUtils.toDate(day, hour, 0, ZONE));
        return c;
    }

    @Test public void historyIsNewestFirstAndLeavesOutRecordsWithoutATime() {
        TaskCompletion old = done(TODAY.minusDays(3), 8);
        TaskCompletion recent = done(TODAY, 8);
        assertEquals(Arrays.asList(recent, old), RoutineHistory.newestFirst(Arrays.asList(old, new TaskCompletion(), recent)));
    }

    @Test public void historyMonthsSeparateYearsAndCountDistinctDays() {
        LocalDate jan = LocalDate.of(2027, 1, 1);
        List<RoutineHistory.Month> months = RoutineHistory.months(Arrays.asList(
                done(jan, 9), done(jan.minusYears(1), 8), done(jan, 12), new TaskCompletion(), done(jan.plusDays(1), 7)), ZONE);
        assertEquals(2, months.size());
        assertEquals(java.time.YearMonth.from(jan), months.get(0).month);
        assertEquals(3, months.get(0).completed());
        assertEquals(2, months.get(0).distinctDays());
        assertEquals(1, months.get(1).completed());
    }

    @Test public void historyWeeksCountCompletionsAndMarkTheirDays() {
        List<RoutineHistory.Week> weeks = RoutineHistory.weeks(Arrays.asList(done(TODAY, 8), done(TODAY, 20), done(LocalDate.of(2026, 12, 28), 0),
                done(LocalDate.of(2026, 12, 27), 23)), ZONE);
        assertEquals(2, weeks.size());
        assertEquals(LocalDate.of(2026, 12, 28), weeks.get(0).monday);
        assertEquals(3, weeks.get(0).count);
        assertTrue(weeks.get(0).doneOn(TODAY));
        assertFalse(weeks.get(0).doneOn(TODAY.plusDays(1)));
        assertEquals(LocalDate.of(2026, 12, 21), weeks.get(1).monday);
    }
}
