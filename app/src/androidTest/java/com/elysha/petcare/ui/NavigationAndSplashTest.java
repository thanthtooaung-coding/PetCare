package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Splash routing, the five top-level destinations, and the tablet two-pane Pets tab. */
@RunWith(AndroidJUnit4.class)
public class NavigationAndSplashTest {
    @After public void tearDown() {
        signOut();
    }

    @Test public void splashRoutesSignedOutUsersToLogin() {
        new com.elysha.petcare.utils.AppPreferences(androidx.test.core.app.ApplicationProvider.getApplicationContext()).setOnboardingDone(true);
        signOut();
        ActivityScenario<SplashActivity> s = ActivityScenario.launch(SplashActivity.class);
        try {
            waitFor(withId(R.id.login_button), 8000);
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void splashRoutesSignedInUsersToTheDashboard() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        ActivityScenario<SplashActivity> s = ActivityScenario.launch(SplashActivity.class);
        try {
            waitFor(withId(R.id.nav_bar), 8000);
            waitFor(withId(R.id.progress_label), 10000);
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void everyTopLevelDestinationIsReachable() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        waitFor(withId(R.id.progress_label), 10000);          // Dashboard
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.search), 5000);                    // Pets has the search field
        openTab(R.id.nav_tasks);
        waitFor(withText(R.string.tasks_title), 5000);
        openTab(R.id.nav_routines);
        waitFor(withText(R.string.routine_manage), 5000);
        openTab(R.id.nav_settings);
        waitFor(withId(R.id.switch_reminders), 5000);
        openTab(R.id.nav_dashboard);
        waitFor(withId(R.id.progress_label), 5000);
    }

    @Test public void tabletShowsTheSelectedPetsDetailsNextToTheList() {
        assumeTrue("two-pane layout only exists on sw600dp", isTablet());
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
        // The first pet is selected automatically: its details appear in the right-hand pane without leaving the tab.
        waitFor(allOf(withId(R.id.name), withText("Milo")), 8000);
        onView(withId(R.id.delete_pet)).perform(androidx.test.espresso.action.ViewActions.scrollTo()).check(matches(isDisplayed())); // below the health and spending cards
        onView(withId(R.id.name)).perform(androidx.test.espresso.action.ViewActions.scrollTo());
        onView(allOf(withId(R.id.name), withText("Milo"))).check(matches(isDisplayed()));
        onView(withId(R.id.search)).check(matches(isDisplayed()));
        int[] list = new int[2];
        int[] pane = new int[2];
        final boolean[] ok = new boolean[1];
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            android.app.Activity a = currentActivity();
            a.findViewById(R.id.list).getLocationOnScreen(list);
            a.findViewById(R.id.detail_pane).getLocationOnScreen(pane);
            ok[0] = pane[0] > list[0] + a.findViewById(R.id.list).getWidth() - 2;
        });
        assertTrue("detail pane must sit to the right of the list", ok[0]);
    }

    @Test public void phoneOpensPetDetailsAsAScreenAndBackReturnsToTheList() {
        assumeTrue("phone layout only", !isTablet());
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
        onView(allOf(withId(R.id.pet_name), withText("Milo"))).perform(click());
        waitFor(allOf(withId(R.id.name), withText("Milo")), 5000);
        onView(withId(R.id.delete_pet)).perform(androidx.test.espresso.action.ViewActions.scrollTo()).check(matches(isDisplayed())); // below the health and spending cards
        onView(withId(R.id.name)).perform(androidx.test.espresso.action.ViewActions.scrollTo());
        androidx.test.espresso.Espresso.pressBack();
        waitFor(withId(R.id.search), 5000);
    }

    @Test public void tabletDashboardUsesTwoColumns() {
        assumeTrue("two-column dashboard only exists on sw600dp", isTablet());
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        waitFor(withId(R.id.progress_label), 10000);
        final boolean[] ok = new boolean[1];
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            android.app.Activity a = currentActivity();
            int[] hero = new int[2];
            int[] checklist = new int[2];
            a.findViewById(R.id.progress_label).getLocationOnScreen(hero);
            a.findViewById(R.id.today_list).getLocationOnScreen(checklist);
            ok[0] = checklist[0] > hero[0] + a.findViewById(R.id.progress_label).getWidth() - 2;
        });
        assertTrue("checklist must be in a second column to the right of the hero card", ok[0]);
    }

    private static android.app.Activity currentActivity() {
        java.util.Collection<android.app.Activity> resumed = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
                .getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED);
        return resumed.iterator().next();
    }
}
