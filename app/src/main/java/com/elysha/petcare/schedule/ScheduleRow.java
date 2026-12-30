package com.elysha.petcare.schedule;

import com.elysha.petcare.data.model.CareTask;

import java.time.LocalDate;

/** One line of the schedule: a day header, a task, a routine occurrence that has no task yet, or "nothing planned". */
public final class ScheduleRow {
    public enum Type { DAY, TASK, PLANNED, NOTHING }

    public final Type type;
    public final LocalDate day;
    public final CareTask task;
    /** Only for DAY rows: every task and planned occurrence of that day, and how many are done. */
    public final int total;
    public final int done;

    private ScheduleRow(Type type, LocalDate day, CareTask task, int total, int done) {
        this.type = type;
        this.day = day;
        this.task = task;
        this.total = total;
        this.done = done;
    }

    public static ScheduleRow day(LocalDate day, int total, int done) { return new ScheduleRow(Type.DAY, day, null, total, done); }
    public static ScheduleRow task(LocalDate day, CareTask t) { return new ScheduleRow(Type.TASK, day, t, 0, 0); }
    public static ScheduleRow planned(LocalDate day, CareTask t) { return new ScheduleRow(Type.PLANNED, day, t, 0, 0); }
    public static ScheduleRow nothing(LocalDate day) { return new ScheduleRow(Type.NOTHING, day, null, 0, 0); }

    /** Stable identity for the list. */
    public String key() { return task != null ? "t" + task.getId() : type.name() + day; }
}
