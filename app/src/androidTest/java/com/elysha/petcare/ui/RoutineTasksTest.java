package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The tasks of a routine after it is deleted or changed. The generator used to compare a new task list with an old
 * routine list when the main screen came back, and wrote the deleted tasks again.
 */
@RunWith(AndroidJUnit4.class)
public class RoutineTasksTest {
    @Before public void setUp() throws Exception {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
        openTab(R.id.nav_routines);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, "Morning walk");
        pickDropdown(R.id.pet, "Milo");
        typeInto(R.id.supplies, "Lead");
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.routine_title), withText("Morning walk")), 15000);
        android.os.SystemClock.sleep(2000);
        assertEquals("a daily routine makes a week of tasks", 7, taskNotes().size());
    }

    @After public void tearDown() {
        signOut();
    }

    /** The notes of every task the account has, read from Firestore and not from the screen. */
    private static List<String> taskNotes() throws Exception {
        String uid = FirebaseAuth.getInstance().getUid();
        List<String> notes = new ArrayList<>();
        for (DocumentSnapshot d : Tasks.await(FirebaseFirestore.getInstance().collection("users").document(uid)
                .collection("careTasks").get(), 10, TimeUnit.SECONDS)) {
            if (d.get("deletedAt") == null) notes.add(d.getString("description")); // deleted ones wait in the Recycle Bin
        }
        return notes;
    }

    private static void openRoutine() {
        onView(allOf(withId(R.id.routine_title), withText("Morning walk"))).perform(click());
        waitFor(allOf(withId(R.id.title), withText("Morning walk")), 8000);
    }

    private static void confirmDelete() {
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
        android.os.SystemClock.sleep(4000);
    }

    @Test public void deletingThePetDeletesTheRoutinesTasksForGood() throws Exception {
        openTab(R.id.nav_pets);
        waitFor(allOf(withId(R.id.pet_name), withText("Milo")), 10000);
        onView(allOf(withId(R.id.pet_name), withText("Milo"))).perform(click());
        waitFor(withId(R.id.details), 5000);
        android.os.SystemClock.sleep(1500);
        onView(withId(R.id.delete_pet)).perform(scrollTo(), click());
        confirmDelete();
        assertEquals(Collections.emptyList(), taskNotes());
    }

    @Test public void deletingTheRoutineDeletesItsUpcomingTasksForGood() throws Exception {
        openRoutine();
        onView(withId(R.id.delete)).perform(scrollTo(), click());
        confirmDelete();
        int left = taskNotes().size(); // today's task is kept when its time (8:00) has passed
        org.junit.Assert.assertTrue("tasks left: " + left, left <= 1);
    }

    @Test public void changedSuppliesReachEveryUpcomingTask() throws Exception {
        openRoutine();
        onView(withId(R.id.supplies)).perform(scrollTo(), replaceText("Harness"));
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        android.os.SystemClock.sleep(4000);
        List<String> notes = taskNotes();
        assertEquals(7, notes.size());
        int old = Collections.frequency(notes, "Supplies: Lead"); // only today's, when its time (8:00) has passed
        org.junit.Assert.assertTrue("tasks with the old supplies: " + old, old <= 1);
        assertEquals(7 - old, Collections.frequency(notes, "Supplies: Harness"));
    }
}
