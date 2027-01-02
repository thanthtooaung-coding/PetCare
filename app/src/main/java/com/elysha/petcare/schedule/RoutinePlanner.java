package com.elysha.petcare.schedule;

import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Choices;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Filters apply to whole series. Keep moved occurrences in the input even outside the visible week,
 * so ScheduleBuilder knows their original slots are already taken. */
public final class RoutinePlanner {
    public enum Status { ALL, ACTIVE, PAUSED }
    public enum Sort { TIME, NAME, PRIORITY }

    public String query = "";
    public String petId;
    public String category;
    public String frequency;
    public Status status = Status.ALL;
    public Sort sort = Sort.TIME;

    public boolean filtered() {
        return !query.isEmpty() || petId != null || category != null || frequency != null || status != Status.ALL;
    }

    public List<CareRoutine> select(List<CareRoutine> routines) {
        List<CareRoutine> result = new ArrayList<>();
        String term = query.trim().toLowerCase(Locale.ROOT);
        for (CareRoutine r : routines) {
            if (petId != null && !petId.equals(r.getPetId())) continue;
            if (category != null && !category.equals(r.getCategory())) continue;
            if (frequency != null && !frequency.equals(r.getFrequency())) continue;
            if (status != Status.ALL && r.isActive() != (status == Status.ACTIVE)) continue;
            if (!term.isEmpty() && !contains(r.getTitle(), term) && !contains(r.getPetName(), term)
                    && !contains(r.getSupplies(), term) && !contains(r.getDescription(), term)) continue;
            result.add(r);
        }
        Comparator<CareRoutine> name = Comparator.comparing(CareRoutine::getTitle, String.CASE_INSENSITIVE_ORDER);
        Comparator<CareRoutine> time = Comparator.comparingInt(CareRoutine::getHour)
                .thenComparingInt(CareRoutine::getMinute).thenComparing(name);
        Comparator<CareRoutine> priority = Comparator.comparingInt(
                r -> Choices.indexOf(Choices.PRIORITIES, r.getPriority()));
        result.sort(sort == Sort.NAME ? name : sort == Sort.PRIORITY ? priority.reversed().thenComparing(time) : time);
        return result;
    }

    private static boolean contains(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    public static List<ScheduleRow> week(List<CareRoutine> selected, List<CareTask> tasks,
                                         LocalDate anchor, Date now, ZoneId zone) {
        Set<String> ids = new HashSet<>();
        for (CareRoutine r : selected) if (r.getId() != null) ids.add(r.getId());
        List<CareTask> linked = new ArrayList<>();
        for (CareTask t : tasks) if (ids.contains(t.getRoutineId())) linked.add(t);
        return ScheduleBuilder.build(new SchedulePeriod(SchedulePeriod.Mode.WEEK, anchor),
                linked, selected, null, null, now, zone);
    }
}
