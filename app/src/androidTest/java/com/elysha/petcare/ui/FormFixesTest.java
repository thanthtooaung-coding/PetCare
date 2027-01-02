package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assume.assumeTrue;

import android.app.Activity;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Form messages, the routine's supplies and notes, and the task title on tablets. */
@RunWith(AndroidJUnit4.class)
public class FormFixesTest {
    @Before public void setUp() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
    }

    @After public void tearDown() {
        signOut();
    }

    private static Activity resumed() {
        return ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).iterator().next();
    }

    private static CharSequence error(int layoutId) {
        CharSequence[] e = new CharSequence[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> e[0] = ((TextInputLayout) resumed().findViewById(layoutId)).getError());
        return e[0];
    }

    @Test public void eachTaskErrorGoesAwayWhenItsFieldIsFilledIn() {
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        assertNotNull(error(R.id.title_layout));
        assertNotNull(error(R.id.pet_layout));
        assertNotNull(error(R.id.time_layout));

        onView(withId(R.id.title)).perform(scrollTo());
        typeInto(R.id.title, "Walk");
        assertNull("title error must clear", error(R.id.title_layout));
        assertNotNull("the other errors stay", error(R.id.pet_layout));
        pickDropdown(R.id.pet, "Milo");
        assertNull("pet error must clear", error(R.id.pet_layout));
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        assertNull("time error must clear", error(R.id.time_layout));
    }

    @Test public void routineSuppliesAndNotesAreSavedAndShownOnItsTasks() {
        openTab(R.id.nav_routines);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        assertEquals("Enter a routine name", String.valueOf(error(R.id.title_layout)));
        onView(withId(R.id.title)).perform(scrollTo());
        typeInto(R.id.title, "Morning walk");
        pickDropdown(R.id.pet, "Milo");
        typeInto(R.id.supplies, "Lead, bags");
        onView(withId(R.id.notes)).perform(scrollTo());
        typeInto(R.id.notes, "Use the park gate");
        closeSoftKeyboard();
        onView(withId(R.id.choose_image)).perform(scrollTo(), click());
        waitFor(withId(R.id.sheet_choose), 5000);
        onView(withText(R.string.routine_image)).check(matches(isDisplayed()));
        onView(withId(R.id.sheet_cancel)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());

        waitFor(allOf(withId(R.id.routine_title), withText("Morning walk")), 15000);
        onView(allOf(withId(R.id.routine_title), withText("Morning walk"))).perform(click());
        waitFor(allOf(withId(R.id.title), withText("Morning walk")), 8000);
        onView(withId(R.id.supplies)).perform(scrollTo()).check(matches(withText("Lead, bags")));
        onView(withId(R.id.notes)).perform(scrollTo()).check(matches(withText("Use the park gate")));
        androidx.test.espresso.Espresso.pressBack();

        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.list), 10000);
        android.os.SystemClock.sleep(2000);
        onView(withId(R.id.list)).perform(androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition(0, click()));
        waitFor(allOf(withId(R.id.title), withText("Morning walk")), 8000);
        onView(withId(R.id.notes)).perform(scrollTo()).check(matches(withText("Supplies: Lead, bags\nUse the park gate")));
    }

    @Test public void aShortTaskTitleStaysOnOneLineInTheTabletPane() {
        assumeTrue("two-pane layout only", isTablet());
        addTask("Walk", "Milo");
        openTab(R.id.nav_pets);
        waitFor(allOf(withId(R.id.pet_name), withText("Milo")), 10000);
        onView(allOf(withId(R.id.pet_name), withText("Milo"))).perform(click());
        waitFor(withId(R.id.details), 5000);
        android.os.SystemClock.sleep(1500);
        int[] lines = new int[1];
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            androidx.recyclerview.widget.RecyclerView tasks = resumed().findViewById(R.id.task_list);
            lines[0] = ((TextView) tasks.getChildAt(0).findViewById(R.id.task_title)).getLineCount();
        });
        assertEquals(1, lines[0]);
    }
}
