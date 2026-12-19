package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskStatus;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/** Numbers and lists shown on the dashboard, derived from the task list. */
public final class DashboardStats {
    public static final int UPCOMING_LIMIT = 5;
    public static final int UPCOMING_DAYS = 7;

    public final int todayTotal;
    public final int todayDone;
    public final int todayPending;
    public final int overdue;
    public final List<CareTask> todayTasks;
    public final List<CareTask> upcoming;

    private DashboardStats(int total, int done, int overdue, List<CareTask> today, List<CareTask> upcoming) {
        this.todayTotal = total;
        this.todayDone = done;
        this.todayPending = total - done;
        this.overdue = overdue;
        this.todayTasks = today;
        this.upcoming = upcoming;
    }

    public static DashboardStats of(List<CareTask> tasks, Date now, ZoneId zone) {
        LocalDate today = DateUtils.toLocalDate(now, zone);
        List<CareTask> todays = new ArrayList<>();
        List<CareTask> upcoming = new ArrayList<>();
        int done = 0;
        int overdue = 0;
        Date horizon = DateUtils.endOfDay(today.plusDays(UPCOMING_DAYS), zone);
        if (tasks != null) {
            for (CareTask t : tasks) {
                if (t.getDueAt() == null) continue;
                if (DateUtils.isOnDay(t.getDueAt(), today, zone)) {
                    todays.add(t);
                    if (t.isCompleted()) done++;
                    else if (TaskStatus.of(t, now) == TaskStatus.OVERDUE) overdue++;
                } else if (!t.isCompleted() && t.getDueAt().after(now) && t.getDueAt().before(horizon)) {
                    upcoming.add(t);
                }
            }
        }
        Collections.sort(todays, TaskFilter.byUrgency(now));
        Collections.sort(upcoming, (a, b) -> a.getDueAt().compareTo(b.getDueAt()));
        if (upcoming.size() > UPCOMING_LIMIT) upcoming = new ArrayList<>(upcoming.subList(0, UPCOMING_LIMIT));
        return new DashboardStats(todays.size(), done, overdue, todays, upcoming);
    }

    public int progressPercent() {
        return todayTotal == 0 ? 0 : Math.round(100f * todayDone / todayTotal);
    }
}
