package com.elysha.petcare.utils;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.repository.RoutineGenerator;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class RecurrenceTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Bangkok");
    private static final LocalDate MON = LocalDate.of(2026, 3, 2); // a Monday

    private CareRoutine daily() {
        CareRoutine r = new CareRoutine();
        r.setId("r1");
        r.setTitle("Feed");
        r.setPetId("p1");
        r.setPetName("Milo");
        r.setFrequency(CareRoutine.DAILY);
        r.setHour(8);
        r.setMinute(30);
        r.setActive(true);
        return r;
    }

    private CareRoutine weekly(Long... days) {
        CareRoutine r = daily();
        r.setId("r2");
        r.setFrequency(CareRoutine.WEEKLY);
        r.setDaysOfWeek(new ArrayList<>(Arrays.asList(days)));
        return r;
    }

    @Test public void dailyOccursEveryDayInHorizon() {
        List<LocalDate> days = RecurrenceCalculator.occurrences(daily(), MON, 7);
        assertEquals(7, days.size());
        assertEquals(MON, days.get(0));
        assertEquals(MON.plusDays(6), days.get(6));
    }

    @Test public void weeklyOnlyOnSelectedIsoDays() {
        List<LocalDate> days = RecurrenceCalculator.occurrences(weekly(1L, 4L), MON, 14);
        assertEquals(Arrays.asList(MON, MON.plusDays(3), MON.plusDays(7), MON.plusDays(10)), days);
    }

    @Test public void weeklyWithNoDaysNeverOccurs() {
        assertTrue(RecurrenceCalculator.occurrences(weekly(), MON, 14).isEmpty());
    }

    @Test public void inactiveRoutineProducesNothing() {
        CareRoutine r = daily();
        r.setActive(false);
        assertTrue(RecurrenceCalculator.occurrences(r, MON, 7).isEmpty());
    }

    @Test public void skippedDatesAreNotRecreated() {
        CareRoutine r = daily();
        r.setSkippedDates(new ArrayList<>(Collections.singletonList("2026-03-04")));
        List<LocalDate> days = RecurrenceCalculator.occurrences(r, MON, 7);
        assertEquals(6, days.size());
        assertFalse(days.contains(LocalDate.of(2026, 3, 4)));
    }

    @Test public void taskIdsAreDeterministic() {
        assertEquals("r1_20260302", RecurrenceCalculator.taskId("r1", MON));
        assertEquals(RecurrenceCalculator.taskId("r1", MON), RecurrenceCalculator.taskId("r1", MON));
        assertNotEquals(RecurrenceCalculator.taskId("r1", MON), RecurrenceCalculator.taskId("r2", MON));
    }

    @Test public void generatorCreatesOnlyMissingTasksSoRerunsNeverDuplicate() {
        List<CareRoutine> routines = Collections.singletonList(daily());
        List<CareTask> first = RoutineGenerator.missingTasks(routines, new HashSet<>(), MON, 7, ZONE);
        assertEquals(7, first.size());
        Set<String> existing = new HashSet<>();
        for (CareTask t : first) existing.add(t.getId());
        assertTrue("second run must create nothing", RoutineGenerator.missingTasks(routines, existing, MON, 7, ZONE).isEmpty());
        // one day later only the new last day is missing
        List<CareTask> next = RoutineGenerator.missingTasks(routines, existing, MON.plusDays(1), 7, ZONE);
        assertEquals(1, next.size());
        assertEquals("r1_20260309", next.get(0).getId());
    }

    @Test public void generatedTaskCopiesRoutineFields() {
        CareTask t = RoutineGenerator.missingTasks(Collections.singletonList(daily()), new HashSet<>(), MON, 1, ZONE).get(0);
        assertEquals("Feed", t.getTitle());
        assertEquals("p1", t.getPetId());
        assertEquals("r1", t.getRoutineId());
        assertFalse(t.isCompleted());
        assertEquals(DateUtils.toDate(MON, 8, 30, ZONE), t.getDueAt());
    }

    private static String notesOfGeneratedTask(CareRoutine r) {
        return RoutineGenerator.missingTasks(Collections.singletonList(r), new HashSet<>(), MON, 1, ZONE).get(0).getDescription();
    }

    @Test public void generatedTaskShowsTheRoutinesSuppliesAndNotes() {
        CareRoutine r = daily();
        assertEquals("", notesOfGeneratedTask(r));
        r.setSupplies("Lead, bags");
        assertEquals("Supplies: Lead, bags", notesOfGeneratedTask(r));
        r.setDescription("Use the park gate");
        assertEquals("Supplies: Lead, bags\nUse the park gate", notesOfGeneratedTask(r));
        r.setSupplies("  ");
        assertEquals("Use the park gate", notesOfGeneratedTask(r));
    }
}
