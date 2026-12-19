package com.elysha.petcare.utils;

import static org.junit.Assert.*;

import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;

import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class TaskLogicTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Bangkok");
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 5);
    private static final Date NOW = DateUtils.toDate(TODAY, 12, 0, ZONE);

    private static CareTask task(String id, String title, String petId, boolean done, LocalDate day, int hour) {
        CareTask t = new CareTask();
        t.setId(id);
        t.setTitle(title);
        t.setPetId(petId);
        t.setPetName(petId.equals("p1") ? "Milo" : "Rex");
        t.setCompleted(done);
        t.setDueAt(DateUtils.toDate(day, hour, 0, ZONE));
        return t;
    }

    @Test public void statusIsDerivedNeverStored() {
        Date past = new Date(NOW.getTime() - 1000);
        Date future = new Date(NOW.getTime() + 1000);
        assertEquals(TaskStatus.PENDING, TaskStatus.of(false, future, NOW));
        assertEquals(TaskStatus.OVERDUE, TaskStatus.of(false, past, NOW));
        assertEquals(TaskStatus.COMPLETED, TaskStatus.of(true, past, NOW));
        assertEquals(TaskStatus.PENDING, TaskStatus.of(false, null, NOW));
    }

    private List<CareTask> sample() {
        return Arrays.asList(
                task("1", "Feed breakfast", "p1", true, TODAY, 8),
                task("2", "Evening walk", "p1", false, TODAY, 18),
                task("3", "Vet visit", "p2", false, TODAY, 9),
                task("4", "Groom", "p2", false, TODAY.plusDays(2), 10));
    }

    @Test public void filterByStatus() {
        List<CareTask> overdue = TaskFilter.apply(sample(), "", TaskStatus.OVERDUE, null, NOW);
        assertEquals(1, overdue.size());
        assertEquals("3", overdue.get(0).getId());
        assertEquals(1, TaskFilter.apply(sample(), "", TaskStatus.COMPLETED, null, NOW).size());
        assertEquals(2, TaskFilter.apply(sample(), "", TaskStatus.PENDING, null, NOW).size());
    }

    @Test public void filterByPetAndSearch() {
        assertEquals(2, TaskFilter.apply(sample(), "", null, "p1", NOW).size());
        List<CareTask> r = TaskFilter.apply(sample(), "WALK", null, null, NOW);
        assertEquals(1, r.size());
        assertEquals("2", r.get(0).getId());
        assertTrue(TaskFilter.apply(sample(), "zzz", null, null, NOW).isEmpty());
        assertEquals(4, TaskFilter.apply(sample(), null, null, null, NOW).size());
    }

    @Test public void searchAlsoMatchesPetName() {
        assertEquals(2, TaskFilter.apply(sample(), "rex", null, null, NOW).size());
    }

    @Test public void dashboardCountsTodayAndUpcoming() {
        DashboardStats s = DashboardStats.of(sample(), NOW, ZONE);
        assertEquals(3, s.todayTotal);
        assertEquals(1, s.todayDone);
        assertEquals(2, s.todayPending);
        assertEquals(1, s.overdue);
        assertEquals(33, s.progressPercent());
        assertEquals(1, s.upcoming.size());
        assertEquals("4", s.upcoming.get(0).getId());
    }

    @Test public void dashboardHandlesEmptyList() {
        DashboardStats s = DashboardStats.of(new ArrayList<>(), NOW, ZONE);
        assertEquals(0, s.todayTotal);
        assertEquals(0, s.progressPercent());
        assertTrue(s.upcoming.isEmpty());
        assertEquals(0, DashboardStats.of(null, NOW, ZONE).todayTotal);
    }

    @Test public void petSearchByNameSpeciesBreed() {
        Pet a = new Pet(); a.setName("Milo"); a.setSpecies("Cat"); a.setBreed("Siamese");
        Pet b = new Pet(); b.setName("Rex"); b.setSpecies("Dog");
        List<Pet> pets = Arrays.asList(a, b);
        assertEquals(2, PetFilter.search(pets, "").size());
        assertEquals(1, PetFilter.search(pets, "mil").size());
        assertEquals(1, PetFilter.search(pets, "dog").size());
        assertEquals(1, PetFilter.search(pets, "siam").size());
        assertTrue(PetFilter.search(pets, "bird").isEmpty());
    }

    @Test public void smsMessageContainsTaskDetails() {
        CareTask t = task("1", "Evening walk", "p1", false, TODAY, 18);
        t.setDescription("Use the red leash");
        String m = SmsMessageBuilder.build(t, "Elysha", ZONE, Locale.ENGLISH);
        assertTrue(m.contains("Milo"));
        assertTrue(m.contains("Evening walk"));
        assertTrue(m.contains("18:00"));
        assertTrue(m.contains("Use the red leash"));
        assertTrue(m.contains("From: Elysha"));
    }

    @Test public void smsMessageCopesWithMissingFields() {
        CareTask t = new CareTask();
        String m = SmsMessageBuilder.build(t, null, ZONE, Locale.ENGLISH);
        assertTrue(m.contains("my pet"));
        assertTrue(m.contains("Task"));
        assertFalse(m.contains("From:"));
    }
}
