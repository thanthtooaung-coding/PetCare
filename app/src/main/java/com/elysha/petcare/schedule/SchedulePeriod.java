package com.elysha.petcare.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The day or the week (Monday to Sunday, as in the routine form) that the schedule shows. */
public final class SchedulePeriod {
    public enum Mode { LIST, DAY, WEEK }

    public final Mode mode;
    /** The selected day; in week mode any day of the week. */
    public final LocalDate anchor;

    public SchedulePeriod(Mode mode, LocalDate anchor) {
        this.mode = mode;
        this.anchor = anchor;
    }

    public LocalDate start() {
        return mode == Mode.WEEK ? anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) : anchor;
    }

    /** Exclusive. */
    public LocalDate end() { return start().plusDays(length()); }

    private int length() { return mode == Mode.WEEK ? 7 : 1; }

    public SchedulePeriod next() { return new SchedulePeriod(mode, anchor.plusDays(length())); }

    public SchedulePeriod previous() { return new SchedulePeriod(mode, anchor.minusDays(length())); }

    public boolean contains(LocalDate day) { return !day.isBefore(start()) && day.isBefore(end()); }

    public List<LocalDate> days() {
        List<LocalDate> out = new ArrayList<>();
        for (LocalDate d = start(); d.isBefore(end()); d = d.plusDays(1)) out.add(d);
        return out;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SchedulePeriod && ((SchedulePeriod) o).mode == mode && ((SchedulePeriod) o).anchor.equals(anchor);
    }

    @Override
    public int hashCode() { return Objects.hash(mode, anchor); }
}
