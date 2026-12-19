package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasAction;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasData;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.tasks.SmsDelegationActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * The SMS hand-off: the app only opens the SMS app with the number and text filled in (ACTION_SENDTO, no SEND_SMS
 * permission), after the form validates. Nothing is sent by PetCare itself.
 */
@RunWith(AndroidJUnit4.class)
public class SmsDelegationTest {
    @Before public void setUp() {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
        addTask("Evening feed", "Milo");
        Intents.init();
    }

    @After public void tearDown() {
        Intents.release();
        signOut();
    }

    private void openSmsScreen() {
        ActivityScenario.launch(SmsDelegationActivity.intent(
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext(), null));
        waitFor(withId(R.id.open_sms), 5000);
        waitFor(withId(R.id.task), 5000);
        pickDropdown(R.id.task, "Evening feed · Milo");
    }

    @Test public void messageIsPrefilledFromTheTask() {
        openSmsScreen();
        onView(withId(R.id.message)).check(matches(withText(containsString("Evening feed"))));
        onView(withId(R.id.message)).check(matches(withText(containsString("Milo"))));
    }

    @Test public void invalidPhoneShowsAnErrorAndOpensNothing() {
        openSmsScreen();
        typeInto(R.id.phone, "abc");
        closeSoftKeyboard();
        onView(withId(R.id.open_sms)).perform(scrollTo(), click());
        onView(withText(R.string.error_phone_invalid)).check(matches(isDisplayed()));
        for (Intent sent : Intents.getIntents()) {
            org.junit.Assert.assertNotEquals("no SMS intent may be fired for an invalid number", Intent.ACTION_SENDTO, sent.getAction());
        }
    }

    @Test public void validFormHandsTheMessageToTheSmsAppWithoutSendingIt() {
        intending(hasAction(Intent.ACTION_SENDTO)).respondWith(new Instrumentation.ActivityResult(Activity.RESULT_OK, null));
        openSmsScreen();
        typeInto(R.id.phone, "+66 81 234 5678");
        closeSoftKeyboard();
        onView(withId(R.id.open_sms)).perform(scrollTo(), click());
        intended(allOf(hasAction(Intent.ACTION_SENDTO), hasData("smsto:%2B66812345678"),
                hasExtra(org.hamcrest.Matchers.equalTo("sms_body"), containsString("Evening feed"))));
    }

    @Test public void manifestRequestsNoSmsPermission() throws Exception {
        android.content.pm.PackageInfo info = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                .getTargetContext().getPackageManager().getPackageInfo(
                        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext().getPackageName(),
                        android.content.pm.PackageManager.GET_PERMISSIONS);
        if (info.requestedPermissions != null) {
            for (String p : info.requestedPermissions) {
                org.junit.Assert.assertFalse(p, p.contains("SMS"));
            }
        }
    }
}
