package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.res.Configuration;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.utils.AppPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Settings > Appearance: System / Light / Dark is saved on the device and applied immediately. */
@RunWith(AndroidJUnit4.class)
public class ThemeSwitchTest {
    private final Context app = ApplicationProvider.getApplicationContext();
    private ActivityScenario<LoginActivity> scenario;

    @Before public void setUp() {
        new AppPreferences(app).setThemeMode(AppPreferences.THEME_SYSTEM);
        signOut();
        scenario = ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Theme Tester", uniqueEmail(), "Password123");
        onView(withId(R.id.nav_settings)).perform(click());
        waitFor(withId(R.id.theme_group), 10000);
    }

    @After public void tearDown() {
        new AppPreferences(app).setThemeMode(AppPreferences.THEME_SYSTEM);
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> new AppPreferences(app).applyTheme());
        if (scenario != null) closeQuietly(scenario);
    }

    /** The Appearance card can sit below the fold, so scroll to it first. */
    private void clickTheme(int id) {
        onView(withId(id)).perform(androidx.test.espresso.action.ViewActions.scrollTo());
        clickWithRetry(id);
    }

    /** Night flag of whichever activity is resumed (MainActivity after login; the launch scenario is finished by then). */
    private int resumedNightFlag() {
        final int[] flag = {-1};
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            java.util.Collection<android.app.Activity> resumed = androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
                    .getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED);
            for (android.app.Activity a : resumed) flag[0] = a.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        });
        return flag[0];
    }

    private void waitForNight(int expected) {
        long end = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < end) {
            if (resumedNightFlag() == expected) return;
            android.os.SystemClock.sleep(300);
        }
        throw new AssertionError("night flag never became " + expected + " (last " + resumedNightFlag() + ")");
    }

    @Test public void systemIsTheDefaultSelection() {
        onView(withId(R.id.theme_system)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isChecked()));
    }

    @Test public void darkThenLightThenSystemAreAppliedAndSaved() {
        clickTheme(R.id.theme_dark);
        waitForNight(Configuration.UI_MODE_NIGHT_YES);
        assertEquals(AppPreferences.THEME_DARK, new AppPreferences(app).themeMode());
        // The recreated Settings screen still shows the choice.
        waitFor(withId(R.id.theme_group), 10000);
        onView(withId(R.id.theme_dark)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isChecked()));

        clickTheme(R.id.theme_light);
        waitForNight(Configuration.UI_MODE_NIGHT_NO);
        assertEquals(AppPreferences.THEME_LIGHT, new AppPreferences(app).themeMode());

        clickTheme(R.id.theme_system);
        assertEquals(AppPreferences.THEME_SYSTEM, new AppPreferences(app).themeMode());
        onView(withId(R.id.theme_system)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isChecked()));
    }
}
