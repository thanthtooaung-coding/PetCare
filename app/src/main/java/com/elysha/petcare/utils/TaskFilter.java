package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.TaskStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Search + filter + sort for the task list. */
public final class TaskFilter {
    private TaskFilter() {
    }

    /** status and petId may be null to mean "any". */
    public static List<CareTask> apply(List<CareTask> tasks, String query, TaskStatus status, String petId, Date now) {
        List<CareTask> out = new ArrayList<>();
        if (tasks == null) return out;
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        for (CareTask t : tasks) {
            if (status != null && TaskStatus.of(t, now) != status) continue;
            if (petId != null && !petId.equals(t.getPetId())) continue;
            if (!q.isEmpty() && !matches(t, q)) continue;
            out.add(t);
        }
        Collections.sort(out, byUrgency(now));
        return out;
    }

    private static boolean matches(CareTask t, String q) {
        return contains(t.getTitle(), q) || contains(t.getPetName(), q)
                || contains(t.getDescription(), q) || contains(t.getCategory(), q);
    }

    private static boolean contains(String s, String q) {
        return s != null && s.toLowerCase(Locale.ROOT).contains(q);
    }

    /** Open tasks first (soonest first), completed tasks last (latest first). */
    public static Comparator<CareTask> byUrgency(Date now) {
        return (a, b) -> {
            if (a.isCompleted() != b.isCompleted()) return a.isCompleted() ? 1 : -1;
            long da = a.getDueAt() == null ? Long.MAX_VALUE : a.getDueAt().getTime();
            long db = b.getDueAt() == null ? Long.MAX_VALUE : b.getDueAt().getTime();
            return a.isCompleted() ? Long.compare(db, da) : Long.compare(da, db);
        };
    }
}
