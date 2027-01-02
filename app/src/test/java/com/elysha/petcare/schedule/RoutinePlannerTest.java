package com.elysha.petcare.schedule;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.utils.DateUtils;
import com.elysha.petcare.utils.RecurrenceCalculator;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class RoutinePlannerTest {
    private final ZoneId zone = ZoneId.of("Asia/Yangon");
    private final LocalDate monday = LocalDate.of(2026, 12, 28);
    private final Date now = DateUtils.toDate(monday, 6, 0, zone);
    private final RoutinePlanner planner = new RoutinePlanner();

    private CareRoutine routine(String title, String pet, int hour) {
        CareRoutine r = new CareRoutine();
        r.setTitle(title);
        r.setId(title);
        r.setPetId(pet);
        r.setPetName(pet);
        r.setHour(hour);
        r.setCategory("WALK");
        return r;
    }

    @Test public void filtersCombineAcrossPetStatusCategoryRepeatAndSupplies() {
        CareRoutine r = routine("Walk", "Milo", 7);
        r.setSupplies("Harness and lead");
        r.setFrequency(CareRoutine.WEEKLY);
        r.setActive(false);
        planner.petId = "Milo";
        planner.status = RoutinePlanner.Status.PAUSED;
        planner.category = "WALK";
        planner.frequency = CareRoutine.WEEKLY;
        planner.query = "  LEAD ";
        assertEquals(singletonList(r), planner.select(asList(r, routine("Lead", "Max", 7))));
        planner.query = "mILo";
        assertEquals(1, planner.select(singletonList(r)).size());
        planner.category = "VET";
        assertTrue(planner.select(singletonList(r)).isEmpty());
        planner.category = null;
        planner.status = RoutinePlanner.Status.ACTIVE;
        assertTrue(planner.select(singletonList(r)).isEmpty());
    }

    @Test public void sortingDoesNotMutateSnapshots() {
        CareRoutine a = routine("Breakfast", "Cat", 9);
        CareRoutine b = routine("Dinner", "Cat", 18);
        CareRoutine c = routine("Walk", "Dog", 7);
        a.setPriority("LOW");
        b.setPriority("HIGH");
        c.setPriority("MEDIUM");
        List<CareRoutine> input = asList(b, a, c);
        assertEquals(asList(c, a, b), planner.select(input));
        planner.sort = RoutinePlanner.Sort.PRIORITY;
        assertEquals(asList(b, c, a), planner.select(input));
        planner.sort = RoutinePlanner.Sort.NAME;
        assertEquals(asList(a, b, c), planner.select(input));
        assertEquals(asList(b, a, c), input);
    }

    @Test public void calendarExcludesUnrelatedTasksAndHonorsSkippedAndMovedDates() {
        CareRoutine r = routine("Play", "Milo", 8);
        r.setSkippedDates(singletonList(monday.plusDays(1).toString()));
        CareTask moved = new CareTask();
        moved.setRoutineId(r.getId());
        moved.setId(RecurrenceCalculator.taskId(r.getId(), monday));
        moved.setDueAt(DateUtils.toDate(monday.plusWeeks(1), 9, 0, zone));
        CareTask standalone = new CareTask();
        standalone.setId("extra");
        standalone.setDueAt(now);
        List<ScheduleRow> week = RoutinePlanner.week(singletonList(r), asList(moved, standalone), monday, now, zone);
        assertEquals(0, week.get(0).total);
        assertEquals(0, week.get(2).total);
        assertEquals(5, week.stream().filter(row -> row.type == ScheduleRow.Type.PLANNED).count());
        assertEquals(0, week.stream().filter(row -> row.type == ScheduleRow.Type.TASK).count());
    }

    @Test public void pausedSeriesKeepsCompletedTasksWithoutProjectingMore() {
        CareRoutine r = routine("Walk", "Milo", 8);
        r.setActive(false);
        CareTask t = new CareTask();
        t.setRoutineId(r.getId());
        t.setCompleted(true);
        t.setId("done");
        t.setDueAt(now);
        List<ScheduleRow> week = RoutinePlanner.week(singletonList(r), singletonList(t), monday, now, zone);
        assertEquals(1, week.get(0).done);
        assertEquals(1, week.stream().filter(row -> row.task != null).count());
    }
}
