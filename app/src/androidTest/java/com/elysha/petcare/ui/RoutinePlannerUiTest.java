package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.*;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.utils.RecurrenceCalculator;
import com.google.firebase.firestore.DocumentSnapshot;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class RoutinePlannerUiTest {
    private ActivityScenario<MainActivity> main;

    @Before public void start() throws Exception {
        signInFresh();
        putPet("m", "Milo", "Cat");
        putPet("b", "Biscuit", "Dog");
        put("careRoutines", "meal", "title", "Supper", "petId", "m", "petName", "Milo",
                "frequency", "DAILY", "active", true, "category", "FEEDING", "hour", 18, "supplies", "Bowl");
        put("careRoutines", "walk", "title", "Park", "petId", "b", "petName", "Biscuit",
                "frequency", "DAILY", "active", false, "category", "WALK", "hour", 19);
        main = ActivityScenario.launch(MainActivity.class);
        openTab(R.id.nav_routines);
        waitFor(withText("Supper"), 10000);
    }

    @After public void stop() {
        closeQuietly(main);
        signOut();
    }

    @Test public void filterByPetAndSuppliesThenDuplicateWithoutChangingOriginal() throws Exception {
        onView(withId(R.id.routine_filter)).perform(click());
        pickDropdown(R.id.routine_by_pet, "Milo");
        onView(withId(R.id.routine_by_query)).perform(replaceText("bowl"));
        closeSoftKeyboard();
        onView(withText(R.string.routine_apply)).perform(click());
        waitFor(withText(R.string.routine_clear), 5000);
        onView(withText("Park")).check(doesNotExist());
        onView(withId(R.id.routine_duplicate)).perform(click());
        waitFor(allOf(withId(R.id.title), withText("Copy of Supper")), 5000);
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(withText("Copy of Supper"), 8000);
        assertEquals("Supper", read("careRoutines", "meal").getString("title"));
        assertEquals(3, await(col("careRoutines").get()).size());
        onView(withText(R.string.routine_clear)).perform(click());
        onView(withId(R.id.routine_filter)).perform(click());
        pickDropdown(R.id.routine_by_status, "Paused");
        onView(withText(R.string.routine_apply)).perform(click());
        waitFor(withText("Park"), 5000);
        onView(withText("Supper")).check(doesNotExist());
    }

    @Test public void calendarLoadsPastWeeksBeyondTheLiveFeed() throws Exception {
        put("careTasks", "old", "title", "Previous meal", "petId", "m", "petName", "Milo",
                "routineId", "meal", "category", "FEEDING", "priority", "MEDIUM",
                "dueAt", at(-35, 18, 0), "completed", true);
        onView(withId(R.id.routine_calendar)).perform(click());
        for (int i = 0; i < 5; i++) {
            waitFor(withId(R.id.routine_previous_week), 5000);
            onView(withId(R.id.routine_previous_week)).perform(click());
        }
        waitFor(withText("Previous meal"), 8000);
        onView(withId(R.id.routine_jump)).perform(click());
        waitFor(withText("Supper"), 8000);
    }

    @Test public void calendarCompletesReopensAndSkipsOnlyOneDay() throws Exception {
        String id = RecurrenceCalculator.taskId("meal", LocalDate.now());
        onView(withId(R.id.routine_calendar)).perform(click());
        waitFor(withId(R.id.agenda_check), 8000);
        onView(withId(R.id.agenda_check)).perform(click());
        waitFor(withText(R.string.status_completed), 5000);
        assertTrue(read("taskCompletions", id).exists());
        onView(withId(R.id.agenda_check)).perform(click());
        assertFalse(read("taskCompletions", id).exists());
        onView(withId(R.id.agenda_title)).perform(click());
        onView(withText(R.string.routine_skip)).perform(click());
        onView(withText(R.string.routine_skip)).perform(click());
        waitFor(withText(R.string.schedule_nothing), 8000);
        DocumentSnapshot meal = read("careRoutines", "meal");
        assertTrue(((List<?>) meal.get("skippedDates")).contains(LocalDate.now().toString()));
        assertNotNull(read("careTasks", id).get("deletedAt"));
        assertTrue(read("careTasks", RecurrenceCalculator.taskId("meal", LocalDate.now().plusDays(1))).exists());
        onView(withId(R.id.routine_next_week)).perform(click());
        waitFor(withText(R.string.schedule_planned), 5000);
        onView(withId(R.id.agenda_title)).perform(click());
        onView(withText(R.string.routine_skip)).check(doesNotExist());
    }
}
