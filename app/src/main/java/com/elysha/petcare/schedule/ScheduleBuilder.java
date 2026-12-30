package com.elysha.petcare.schedule;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.data.repository.RoutineGenerator;
import com.elysha.petcare.utils.DateUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lays tasks out per day. Routines only write tasks for the next seven days, so later days also show what the routines
 * will bring. Those rows are worked out here and never saved; an occurrence that already has a task is not added again.
 */
public final class ScheduleBuilder {
    private ScheduleBuilder() {
    }

    /** {@code status} and {@code petId} may be null to mean "any". */
    public static List<ScheduleRow> build(SchedulePeriod period, List<CareTask> tasks, List<CareRoutine> routines,
                                          TaskStatus status, String petId, Date now, ZoneId zone) {
        LocalDate today = DateUtils.toLocalDate(now, zone);
        Set<String> ids = new HashSet<>();
        for (CareTask t : tasks) ids.add(t.getId());
        List<ScheduleRow> out = new ArrayList<>();
        for (LocalDate day : period.days()) {
            List<ScheduleRow> rows = new ArrayList<>();
            int done = 0;
            for (CareTask t : tasks) {
                if (!DateUtils.isOnDay(t.getDueAt(), day, zone) || !matches(petId, t)) continue;
                if (status != null && TaskStatus.of(t, now) != status) continue;
                rows.add(ScheduleRow.task(day, t));
                if (t.isCompleted()) done++;
            }
            if (!day.isBefore(today) && (status == null || status == TaskStatus.PENDING)) {
                for (CareTask t : RoutineGenerator.missingTasks(routines, ids, day, 1, zone)) {
                    if (matches(petId, t) && t.getDueAt().after(now)) rows.add(ScheduleRow.planned(day, t));
                }
            }
            Collections.sort(rows, (a, b) -> a.task.getDueAt().compareTo(b.task.getDueAt()));
            if (period.mode == SchedulePeriod.Mode.WEEK) {
                out.add(ScheduleRow.day(day, rows.size(), done));
                if (rows.isEmpty()) out.add(ScheduleRow.nothing(day));
            }
            out.addAll(rows);
        }
        return out;
    }

    private static boolean matches(String petId, CareTask t) {
        return petId == null || petId.equals(t.getPetId());
    }
}
