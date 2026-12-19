package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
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

@RunWith(AndroidJUnit4.class)
public class AuthFlowTest {
    private ActivityScenario<LoginActivity> scenario;

    @Before public void setUp() {
        signOut();
        scenario = ActivityScenario.launch(LoginActivity.class);
    }

    @After public void tearDown() {
        if (scenario != null) closeQuietly(scenario);
        signOut();
    }

    @Test public void emptyLoginShowsFieldErrorsAndStaysOnScreen() {
        onView(withId(R.id.login_button)).perform(click());
        onView(withText(R.string.error_email_required)).check(matches(isDisplayed()));
        onView(withText(R.string.error_password_required)).check(matches(isDisplayed()));
        onView(withId(R.id.login_button)).check(matches(isDisplayed()));
    }

    @Test public void invalidEmailIsRejectedBeforeAnyNetworkCall() {
        typeInto(R.id.email, "not-an-email");
        typeInto(R.id.password, "whatever1");
        closeSoftKeyboard();
        onView(withId(R.id.login_button)).perform(click());
        onView(withText(R.string.error_email_invalid)).check(matches(isDisplayed()));
    }

    @Test public void registerValidatesPasswordRules() {
        onView(withId(R.id.go_register)).perform(click());
        typeInto(R.id.name, "Elysha");
        typeInto(R.id.email, uniqueEmail());
        typeInto(R.id.password, "short");
        typeInto(R.id.confirm, "different");
        closeSoftKeyboard();
        onView(withId(R.id.register_button)).perform(click());
        // The helper text uses the same string but is invisible once the error replaces it.
        int errorId = com.google.android.material.R.id.textinput_error;
        onView(allOf(withId(errorId), withText(R.string.error_password_short))).check(matches(isDisplayed()));
        onView(allOf(withId(errorId), withText(R.string.error_password_mismatch))).check(matches(isDisplayed()));
    }

    @Test public void wrongCredentialsShowFriendlyError() {
        typeInto(R.id.email, "nobody" + System.currentTimeMillis() + "@example.com");
        typeInto(R.id.password, "Password123");
        closeSoftKeyboard();
        onView(withId(R.id.login_button)).perform(click());
        waitFor(withId(R.id.error_banner), 15000);
    }

    @Test public void registerThenLogoutThenLoginAgain() {
        String email = uniqueEmail();
        registerThroughUi("Elysha Test", email, "Password123");
        // Dashboard greets the user by first name
        waitFor(withText("Hello, Elysha"), 10000);

        onView(withId(R.id.nav_settings)).perform(click());
        onView(withId(R.id.logout)).perform(androidx.test.espresso.action.ViewActions.scrollTo(), click());
        onView(withText(R.string.logout)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
        waitFor(withId(R.id.login_button), 10000);

        typeInto(R.id.email, email);
        typeInto(R.id.password, "Password123");
        closeSoftKeyboard();
        onView(withId(R.id.login_button)).perform(click());
        waitFor(withId(R.id.nav_bar), 15000);
    }
}
