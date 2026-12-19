package com.elysha.petcare.data.model;

import java.util.Date;

/** Derived status of a task. Overdue is never stored; it is computed from the due time. */
public enum TaskStatus {
    PENDING, COMPLETED, OVERDUE;

    public static TaskStatus of(boolean completed, Date dueAt, Date now) {
        if (completed) return COMPLETED;
        if (dueAt != null && now != null && dueAt.before(now)) return OVERDUE;
        return PENDING;
    }

    public static TaskStatus of(CareTask task, Date now) {
        return of(task.isCompleted(), task.getDueAt(), now);
    }
}
