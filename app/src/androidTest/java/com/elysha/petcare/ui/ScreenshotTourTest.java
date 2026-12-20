package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.pressBack;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import android.graphics.Bitmap;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import android.app.Activity;
import android.graphics.Canvas;
import android.view.View;
import java.util.Collection;
import java.util.concurrent.atomic.AtomicReference;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Walks through every screen with demo data and saves PNGs into the app's private files dir
 * (files/tour/&lt;prefix&gt;-NN-name.png). Pull them with: adb shell run-as com.elysha.petcare cat ...
 * Run with -e tourPrefix phone|tablet so both layouts can be kept side by side.
 */
@RunWith(AndroidJUnit4.class)
public class ScreenshotTourTest {
    private int n;
    private String prefix;
    private File dir;

    @After public void tearDown() {
        signOut();
    }

    private void shot(String name) throws Exception {
        Thread.sleep(700);
        // Draw the resumed activity's window ourselves: UiAutomation screenshots crash on BlueStacks.
        AtomicReference<Bitmap> ref = new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Collection<Activity> resumed = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED);
            for (Activity a : resumed) {
                View v = a.getWindow().getDecorView();
                Bitmap bmp = Bitmap.createBitmap(v.getWidth(), v.getHeight(), Bitmap.Config.ARGB_8888);
                v.draw(new Canvas(bmp));
                ref.set(bmp);
            }
        });
        Bitmap b = ref.get();
        if (b == null) return;
        File f = new File(dir, String.format("%s-%02d-%s.png", prefix, ++n, name));
        try (FileOutputStream out = new FileOutputStream(f)) {
            b.compress(Bitmap.CompressFormat.PNG, 100, out);
        }
    }

    @Test public void tour() throws Exception {
        try {
            runTour();
        } catch (Throwable e) {
            // Espresso's own failure screenshot crashes the process on BlueStacks and hides the cause.
            try (java.io.PrintWriter w = new java.io.PrintWriter(new File(dir, "error.txt"))) {
                w.println("after shot " + n);
                e.printStackTrace(w);
            }
            throw e;
        }
    }

    private void runTour() throws Exception {
        android.os.Bundle args = InstrumentationRegistry.getArguments();
        prefix = args.getString("tourPrefix", "tour");
        // -e night true renders the whole tour in the dark theme (the system setting does not reach the app on API 28).
        final boolean night = "true".equals(args.getString("night"));
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                night ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO));
        dir = new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir(null), "tour");
        dir.mkdirs();
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        shot("login");
        TestSupport.clickWithRetry(R.id.go_register);
        shot("register");
        onView(withId(R.id.go_login)).perform(click());
        registerThroughUi("Elysha Tan", uniqueEmail(), "Password123");

        // pets
        onView(withId(R.id.nav_pets)).perform(click());
        waitFor(withId(R.id.fab), 10000);
        shot("pets-empty");
        for (String[] p : new String[][]{{"Milo", "Cat"}, {"Biscuit", "Dog"}}) {
            onView(withId(R.id.fab)).perform(click());
            if (p[0].equals("Milo")) shot("pet-edit");
            typeInto(R.id.name, p[0]);
            pickDropdown(R.id.species, p[1]);
            closeSoftKeyboard();
            onView(withId(R.id.save)).perform(scrollTo(), click());
            waitFor(allOf(withId(R.id.pet_name), withText(p[0])), 15000);
        }
        shot("pets-list");
        onView(allOf(withId(R.id.pet_name), withText("Milo"))).perform(click());
        waitFor(withId(R.id.delete_pet), 5000);
        shot("pet-detail");
        // Tablets show the details in the right-hand pane of the Pets tab, so there is no screen to leave.
        boolean twoPane = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getResources().getConfiguration().smallestScreenWidthDp >= 600;
        if (!twoPane) onView(isRootWithId()).perform(pressBack());

        // routine -> generates upcoming tasks
        onView(withId(R.id.nav_routines)).perform(click());
        waitFor(withId(R.id.fab), 10000);
        shot("routines-empty");
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, "Morning feed");
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, "Milo");
        closeSoftKeyboard();
        shot("routine-edit");
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.routine_title), withText("Morning feed")), 15000);
        shot("routines-list");

        // task
        onView(withId(R.id.nav_tasks)).perform(click());
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, "Evening walk");
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, "Biscuit");
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        shot("task-edit");
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.task_title), withText("Evening walk")), 15000);
        Thread.sleep(2500);
        shot("tasks-list");
        onView(withId(R.id.action_share)).perform(click());
        waitFor(withId(R.id.open_sms), 5000);
        shot("sms-delegation");
        onView(isRootWithId()).perform(pressBack());

        onView(withId(R.id.nav_dashboard)).perform(click());
        Thread.sleep(1500);
        shot("dashboard");
        onView(withId(R.id.nav_settings)).perform(click());
        Thread.sleep(1500);
        shot("settings");
    }

    private static org.hamcrest.Matcher<android.view.View> isRootWithId() {
        return androidx.test.espresso.matcher.ViewMatchers.isRoot();
    }
}
