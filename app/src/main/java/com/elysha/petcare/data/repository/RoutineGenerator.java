package com.elysha.petcare.data.repository;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.utils.RecurrenceCalculator;
import com.elysha.petcare.utils.Validators;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Turns routines into concrete tasks for the next few days without ever duplicating one. */
public final class RoutineGenerator {
    public static final int HORIZON_DAYS = 7;

    private RoutineGenerator() {
    }

    /** The notes of a generated task: the routine's supplies on the first line, then its notes. */
    static String taskNotes(CareRoutine r) {
        String supplies = Validators.isBlank(r.getSupplies()) ? "" : "Supplies: " + r.getSupplies().trim();
        String notes = Validators.isBlank(r.getDescription()) ? "" : r.getDescription().trim();
        return supplies + (supplies.isEmpty() || notes.isEmpty() ? "" : "\n") + notes;
    }

    /** Returns only the tasks whose deterministic id is not in {@code existingIds}. */
    public static List<CareTask> missingTasks(List<CareRoutine> routines, Set<String> existingIds,
                                              LocalDate from, int horizonDays, ZoneId zone) {
        List<CareTask> out = new ArrayList<>();
        if (routines == null) return out;
        for (CareRoutine r : routines) {
            if (r.getId() == null) continue;
            for (LocalDate day : RecurrenceCalculator.occurrences(r, from, horizonDays)) {
                String id = RecurrenceCalculator.taskId(r.getId(), day);
                if (existingIds.contains(id)) continue;
                CareTask t = new CareTask();
                t.setId(id);
                t.setPetId(r.getPetId());
                t.setPetName(r.getPetName());
                t.setTitle(r.getTitle());
                t.setDescription(taskNotes(r));
                t.setCategory(r.getCategory());
                t.setPriority(r.getPriority());
                t.setDueAt(RecurrenceCalculator.dueAt(r, day, zone));
                t.setRoutineId(r.getId());
                t.setReminderEnabled(r.isReminderEnabled());
                t.setCompleted(false);
                out.add(t);
            }
        }
        return out;
    }
}
