package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.PerformException;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;

import org.hamcrest.Matcher;

import android.view.View;

/** Shared helpers: polling waits (Firestore is asynchronous) and common UI flows. */
final class TestSupport {
    private TestSupport() {
    }

    static void signOut() {
        android.content.Context c = InstrumentationRegistry.getInstrumentation().getTargetContext();
        PetCareApp.container(c).signOut();
    }

    /** Polls until the matcher is satisfied or the timeout passes, then asserts once more. */
    static void waitFor(Matcher<View> matcher, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < end) {
            try {
                onView(matcher).check(matches(isDisplayed()));
                return;
            } catch (NoMatchingViewException | AssertionError | PerformException e) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        onView(matcher).check(matches(isDisplayed()));
    }

    static void typeInto(int id, String text) {
        onView(withId(id)).perform(replaceText(text));
    }

    static String uniqueEmail() {
        return "ui" + System.currentTimeMillis() + "@example.com";
    }

    /** Registers a fresh account through the real screens and waits for the dashboard. */
    static void registerThroughUi(String name, String email, String password) {
        onView(withId(R.id.go_register)).perform(click());
        typeInto(R.id.name, name);
        typeInto(R.id.email, email);
        typeInto(R.id.password, password);
        typeInto(R.id.confirm, password);
        closeSoftKeyboard();
        onView(withId(R.id.register_button)).perform(click());
        waitFor(withId(R.id.nav_bar), 20000);
    }

    static void pickDropdown(int fieldId, String itemText) {
        onView(withId(fieldId)).perform(click());
        onView(withText(itemText)).inRoot(isPlatformPopup()).perform(click());
    }
}
