package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeLeft;
import static androidx.test.espresso.action.ViewActions.swipeRight;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Registers a fresh account against the emulator, then exercises pets, tasks and the swipe gestures. */
@RunWith(AndroidJUnit4.class)
public class PetAndTaskFlowTest {
    private ActivityScenario<LoginActivity> scenario;

    @Before public void setUp() {
        signOut();
        scenario = ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
    }

    @After public void tearDown() {
        signOut();
    }

    private void addPet(String name) {
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.name, name);
        pickDropdown(R.id.species, "Cat");
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(petRow(name), 15000);
    }

    /** The pet card title (the edit form's name field briefly holds the same text while closing). */
    private static org.hamcrest.Matcher<android.view.View> petRow(String name) {
        return allOf(withId(R.id.pet_name), withText(name));
    }

    /** A slow, long swipe across the row: reliably passes ItemTouchHelper's 50% threshold. */
    private static androidx.test.espresso.ViewAction slowSwipe(boolean toRight) {
        return new androidx.test.espresso.action.GeneralSwipeAction(
                androidx.test.espresso.action.Swipe.SLOW,
                v -> point(v, toRight ? 0.1f : 0.9f),
                v -> point(v, toRight ? 0.98f : 0.02f),
                androidx.test.espresso.action.Press.FINGER);
    }

    private static float[] point(android.view.View v, float fraction) {
        int[] xy = new int[2];
        v.getLocationOnScreen(xy);
        return new float[]{xy[0] + v.getWidth() * fraction, xy[1] + v.getHeight() / 2f};
    }

    private void addTask(String title, String petName) {
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, title);
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, petName);
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        // Match the list row, not the edit form's title field that is still closing.
        waitFor(allOf(withId(R.id.task_title), withText(title)), 15000);
    }

    /** The status label inside a list row (the filter chip uses the same words, so match by id). */
    private void waitForRowStatus(int stringRes) {
        waitFor(allOf(withId(R.id.task_status), withText(stringRes)), 15000);
    }

    @Test public void emptyStatesAreShownForNewAccount() {
        openTab(R.id.nav_pets);
        waitFor(withText(R.string.empty_pets_title), 10000);
        openTab(R.id.nav_tasks);
        waitFor(withText(R.string.empty_tasks_title), 10000);
        openTab(R.id.nav_routines);
        waitFor(withText(R.string.routine_first), 10000);
    }

    @Test public void petFormRequiresNameAndSpecies() {
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(withText(R.string.error_pet_name_required), 3000); // the form goes to the first error by itself
        onView(withText(R.string.error_species_required)).perform(scrollTo()).check(matches(isDisplayed()));
    }

    @Test public void addPetThenFindItBySearch() {
        addPet("Milo");
        androidx.test.espresso.Espresso.onView(withId(R.id.search))
                .perform(androidx.test.espresso.action.ViewActions.replaceText("zzz"));
        waitFor(withText(R.string.empty_search_title), 5000);
        onView(withId(R.id.search)).perform(androidx.test.espresso.action.ViewActions.replaceText("mil"));
        waitFor(petRow("Milo"), 5000);
    }

    /** The search stays active on another tab, so its text must still be in the box afterwards. */
    @Test public void taskSearchTextIsStillThereAfterSwitchingTabs() {
        addPet("Milo");
        addTask("Evening feed", "Milo");
        onView(withId(R.id.search)).perform(androidx.test.espresso.action.ViewActions.replaceText("zzz"));
        closeSoftKeyboard();
        waitFor(withText(R.string.empty_tasks_title), 5000);

        openTab(R.id.nav_pets);
        waitFor(petRow("Milo"), 10000);
        openTab(R.id.nav_tasks);
        waitFor(withText(R.string.empty_tasks_title), 10000);
        onView(withId(R.id.search)).check(matches(withText("zzz")));

        onView(withId(R.id.search)).perform(androidx.test.espresso.action.ViewActions.replaceText(""));
        waitFor(allOf(withId(R.id.task_title), withText("Evening feed")), 5000);
    }

    @Test public void swipeRightCompletesTaskAndSwipeLeftDeletesAfterConfirmation() {
        addPet("Milo");
        addTask("Evening feed", "Milo");

        // Swipe right = complete
        onView(withId(R.id.list)).perform(RecyclerViewActions.actionOnItemAtPosition(0, slowSwipe(true)));
        waitForRowStatus(R.string.status_completed);

        // Swipe left = ask first, then delete
        onView(withId(R.id.list)).perform(RecyclerViewActions.actionOnItemAtPosition(0, slowSwipe(false)));
        waitFor(withText(R.string.delete_task_title), 5000);
        onView(withText(R.string.cancel)).inRoot(isDialog()).perform(click());
        // Cancelling must put the row back on screen once the swipe animation settles.
        waitFor(allOf(withId(R.id.task_title), withText("Evening feed")), 5000);

        onView(withId(R.id.list)).perform(RecyclerViewActions.actionOnItemAtPosition(0, slowSwipe(false)));
        waitFor(withText(R.string.delete_task_title), 5000);
        onView(withText(R.string.delete)).inRoot(isDialog()).perform(click());
        waitFor(withText(R.string.empty_tasks_title), 15000);
    }

    @Test public void checkboxTogglesCompletion() {
        addPet("Rex");
        addTask("Morning walk", "Rex");
        onView(allOf(withId(R.id.check_done), isDisplayed())).perform(click());
        waitForRowStatus(R.string.status_completed);
        onView(allOf(withId(R.id.check_done), isDisplayed())).check(matches(isChecked()));
    }
}
