package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * The shake gesture resets today's checklist. A real accelerometer shake cannot be produced from
 * Espresso, so this drives the same MainActivity code path the sensor callback uses
 * (the sensor maths itself is covered by ShakeDetectorTest).
 */
@RunWith(AndroidJUnit4.class)
public class ShakeResetTest {
    @After public void tearDown() {
        signOut();
    }

    private void createCompletedTask() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        onView(withId(R.id.nav_pets)).perform(click());
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.name, "Milo");
        pickDropdown(R.id.species, "Cat");
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.pet_name), withText("Milo")), 15000);
        onView(withId(R.id.nav_tasks)).perform(click());
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, "Evening feed");
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, "Milo");
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.task_title), withText("Evening feed")), 15000);
        onView(allOf(withId(R.id.check_done), androidx.test.espresso.matcher.ViewMatchers.isDisplayed())).perform(click());
        waitFor(allOf(withId(R.id.task_status), withText(R.string.status_completed)), 15000);
    }

    @Test public void shakeAfterConfirmationMakesCompletedTasksPendingAgain() {
        createCompletedTask();
        ActivityScenario<MainActivity> main = ActivityScenario.launch(MainActivity.class);
        main.onActivity(MainActivity::simulateShake);
        waitFor(withText(R.string.reset_title), 5000);
        onView(withText(R.string.reset)).inRoot(isDialog()).perform(click());
        // Back to open: the task was due at 09:00 today, so it is Overdue after 09:00 and Pending before it.
        // Either way it must no longer be Completed (the test must not depend on the time of day).
        onView(withId(R.id.nav_tasks)).perform(click());
        waitFor(allOf(withId(R.id.task_status), org.hamcrest.Matchers.anyOf(
                withText(R.string.status_overdue), withText(R.string.status_pending))), 15000);
    }

    @Test public void cancellingTheShakeDialogKeepsTasksCompleted() {
        createCompletedTask();
        ActivityScenario<MainActivity> main = ActivityScenario.launch(MainActivity.class);
        main.onActivity(MainActivity::simulateShake);
        waitFor(withText(R.string.reset_title), 5000);
        onView(withText(R.string.cancel)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.nav_tasks)).perform(click());
        waitFor(allOf(withId(R.id.task_status), withText(R.string.status_completed)), 5000);
    }
}
