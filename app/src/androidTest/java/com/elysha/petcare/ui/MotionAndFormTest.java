package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.View;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.utils.UiUtils;
import com.google.android.material.textfield.TextInputLayout;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Validation feedback and the Motion helpers, with system animations both on and off. */
@RunWith(AndroidJUnit4.class)
public class MotionAndFormTest {
    @After public void tearDown() {
        setAnimationScale(0f); // the rest of the suite runs with animations off
        signOut();
    }

    @Test public void wiggleMovesTheFieldWhenAnimationsAreOnAndSettlesBack() throws Exception {
        signOut();
        setAnimationScale(1f);
        ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class);
        try {
            View[] field = new View[1];
            s.onActivity(a -> field[0] = a.findViewById(R.id.email_layout));
            assertTrue(Motion.enabled(field[0].getContext()));
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> Motion.wiggle(field[0]));
            Thread.sleep(90);
            float[] mid = new float[1];
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> mid[0] = field[0].getTranslationX());
            assertTrue("field should be displaced mid-wiggle, was " + mid[0], mid[0] != 0f);
            Thread.sleep(600);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> mid[0] = field[0].getTranslationX());
            assertEquals("field must come to rest", 0f, mid[0], 0.01f);
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void animationsAreSkippedWhenTheUserTurnedThemOff() throws Exception {
        signOut();
        setAnimationScale(0f);
        ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class);
        try {
            View[] field = new View[1];
            s.onActivity(a -> field[0] = a.findViewById(R.id.email_layout));
            assertTrue(!Motion.enabled(field[0].getContext()));
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                Motion.wiggle(field[0]);
                Motion.pop(field[0]);
            });
            Thread.sleep(100);
            float[] v = new float[2];
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                v[0] = field[0].getTranslationX();
                v[1] = field[0].getScaleX();
            });
            assertEquals(0f, v[0], 0f);
            assertEquals(1f, v[1], 0f);
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void staggerRunsOnceWhenAnimationsAreOnAndNeverWhenOff() {
        signOut();
        ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class);
        try {
            RecyclerView[] rv = new RecyclerView[2];
            s.onActivity(a -> {
                rv[0] = new RecyclerView(a);
                rv[1] = new RecyclerView(a);
            });
            setAnimationScale(0f);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> Motion.staggerOnce(rv[0]));
            assertNull("no layout animation with animations off", rv[0].getLayoutAnimation());
            setAnimationScale(1f);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                Motion.staggerOnce(rv[1]);
                android.view.animation.LayoutAnimationController first = rv[1].getLayoutAnimation();
                assertNotNull(first);
                Motion.staggerOnce(rv[1]);
                assertTrue("second call must not restart it", first == rv[1].getLayoutAnimation());
            });
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void aFieldThatTurnsInvalidShowsItsErrorAndWigglesOnlyTheFirstTime() throws Exception {
        signOut();
        setAnimationScale(1f);
        ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class);
        try {
            TextInputLayout[] f = new TextInputLayout[1];
            s.onActivity(a -> f[0] = a.findViewById(R.id.email_layout));
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> UiUtils.showError(f[0], "Bad"));
            assertEquals("Bad", f[0].getError().toString());
            Thread.sleep(700);
            float[] x = new float[1];
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                UiUtils.showError(f[0], "Still bad"); // already invalid: updates text, no new wiggle
                x[0] = f[0].getTranslationX();
            });
            assertEquals(0f, x[0], 0f);
            assertEquals("Still bad", f[0].getError().toString());
        } finally {
            closeQuietly(s);
        }
    }

    @Test public void registerFormShowsEveryValidationMessage() {
        setAnimationScale(0f);
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.go_register)).perform(click());
        onView(withId(R.id.register_button)).perform(click());
        onView(withText(R.string.error_name_required)).check(matches(isDisplayed()));
        onView(withText(R.string.error_email_required)).check(matches(isDisplayed()));
    }

    @Test public void forgotPasswordRejectsAnInvalidEmail() {
        setAnimationScale(0f);
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        onView(withId(R.id.forgot_password)).perform(click());
        typeInto(R.id.email, "nope");
        onView(withId(R.id.send_button)).perform(click());
        onView(withText(R.string.error_email_invalid)).check(matches(isDisplayed()));
    }
}
