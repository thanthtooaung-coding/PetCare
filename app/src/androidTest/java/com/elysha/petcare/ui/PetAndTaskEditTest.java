package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** The update and delete halves of pet and task CRUD, plus the photo bottom sheet. */
@RunWith(AndroidJUnit4.class)
public class PetAndTaskEditTest {
    @Before public void setUp() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
    }

    @After public void tearDown() {
        signOut();
    }

    private void openPet(String name) {
        openTab(R.id.nav_pets);
        waitFor(allOf(withId(R.id.pet_name), withText(name)), 10000);
        onView(allOf(withId(R.id.pet_name), withText(name))).perform(click());
        waitFor(allOf(withId(R.id.name), withText(name)), 5000); // the delete button is further down the page
    }

    @Test public void editingAPetChangesItsNameEverywhere() {
        addPet("Milo", "Cat");
        openPet("Milo");
        onView(withId(R.id.action_edit)).perform(click());
        waitFor(allOf(withId(R.id.name), withText("Milo")), 8000); // the form fills in once the pet has loaded
        onView(withId(R.id.name)).perform(replaceText("Milo Jr"));
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        // Phones return to the details screen after saving; go back to the list. Tablets already show both panes.
        if (!isTablet()) {
            waitFor(allOf(withId(R.id.name), withText("Milo Jr")), 15000);
            androidx.test.espresso.Espresso.pressBack();
        }
        waitFor(allOf(withId(R.id.pet_name), withText("Milo Jr")), 15000);
    }

    @Test public void deletingAPetAsksFirstAndThenRemovesIt() {
        addPet("Milo", "Cat");
        openPet("Milo");
        onView(withId(R.id.delete_pet)).perform(scrollTo(), click());
        onView(withText(R.string.cancel)).inRoot(isDialog()).perform(click());
        onView(withId(R.id.delete_pet)).check(matches(isDisplayed()));   // cancel changes nothing
        onView(withId(R.id.delete_pet)).perform(scrollTo(), click());
        onView(withText(R.string.delete)).inRoot(isDialog()).perform(click());
        if (!isTablet()) waitFor(withId(R.id.search), 10000);
        waitFor(withText(R.string.empty_pets_title), 15000);
    }

    @Test public void photoSheetOffersChooseAndCancelAndHidesRemoveWithoutAPhoto() {
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        onView(withId(R.id.choose_photo)).perform(scrollTo(), click());
        waitFor(withId(R.id.sheet_choose), 5000);
        onView(withId(R.id.sheet_remove)).check(matches(androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility(
                androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE)));
        onView(withId(R.id.sheet_cancel)).perform(click());
        onView(withId(R.id.sheet_choose)).check(doesNotExist());
    }

    @Test public void editingATaskChangesItsTitle() {
        addPet("Milo", "Cat");
        addTask("Evening feed", "Milo");
        onView(allOf(withId(R.id.task_title), withText("Evening feed"))).perform(click());
        waitFor(allOf(withId(R.id.title), withText("Evening feed")), 8000);
        onView(withId(R.id.title)).perform(replaceText("Evening dinner"));
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.task_title), withText("Evening dinner")), 15000);
    }
}
