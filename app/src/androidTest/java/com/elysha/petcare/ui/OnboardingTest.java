package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBackUnconditionally;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.swipeLeft;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.onboarding.OnboardingActivity;
import com.elysha.petcare.utils.AppPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/** First-launch onboarding: navigation, persistence, returning users, logout, images, layouts and dark theme. */
@RunWith(AndroidJUnit4.class)
public class OnboardingTest {
    private final Context app = ApplicationProvider.getApplicationContext();
    private final AppPreferences prefs = new AppPreferences(app);
    private ActivityScenario<?> scenario;

    @Before public void setUp() {
        signOut();
        prefs.setOnboardingDone(false);
    }

    @After public void tearDown() {
        if (scenario != null) closeQuietly(scenario);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        prefs.setOnboardingDone(true); // keep the rest of the suite on the normal login path
        signOut();
    }

    private void launchFromSplash() {
        scenario = ActivityScenario.launch(SplashActivity.class);
        waitFor(withId(R.id.next), 8000);
    }

    private void showsPage(int titleRes, int pageNumber) {
        waitFor(allOf(withText(titleRes), isDisplayed()), 6000);
        onView(withId(R.id.dots)).check(matches(withContentDescription("Page " + pageNumber + " of 3")));
    }

    @Test public void firstLaunchShowsTheWelcomePage() {
        launchFromSplash();
        showsPage(R.string.onboarding_1_title, 1);
        onView(allOf(withText(R.string.onboarding_1_text), isDisplayed())).check(matches(isDisplayed()));
        onView(withId(R.id.skip)).check(matches(isDisplayed()));
        onView(withId(R.id.next)).check(matches(withText(R.string.onboarding_next)));
        onView(withId(R.id.have_account)).check(matches(isDisplayed()));
        assertFalse("not completed until the user finishes", prefs.onboardingDone());
    }

    @Test public void nextWalksThroughAllPagesThenOpensLogin() {
        launchFromSplash();
        onView(withId(R.id.next)).perform(click());
        showsPage(R.string.onboarding_2_title, 2);
        onView(withId(R.id.next)).check(matches(withText(R.string.onboarding_next)));
        onView(withId(R.id.next)).perform(click());
        showsPage(R.string.onboarding_3_title, 3);
        onView(withId(R.id.next)).check(matches(withText(R.string.onboarding_get_started)));
        onView(withId(R.id.next)).perform(click());
        waitFor(withId(R.id.login_button), 8000);
        assertTrue(prefs.onboardingDone());
    }

    @Test public void skipFinishesImmediately() {
        launchFromSplash();
        onView(withId(R.id.skip)).perform(click());
        waitFor(withId(R.id.login_button), 8000);
        assertTrue(prefs.onboardingDone());
    }

    @Test public void loginLinkOpensLogin() {
        launchFromSplash();
        onView(withId(R.id.have_account)).perform(click());
        waitFor(withId(R.id.login_button), 8000);
        assertTrue(prefs.onboardingDone());
    }

    @Test public void swipingMovesBetweenPagesAndStopsAtTheLastOne() {
        launchFromSplash();
        onView(withId(R.id.pager)).perform(swipeLeft());
        showsPage(R.string.onboarding_2_title, 2);
        onView(withId(R.id.pager)).perform(swipeLeft());
        showsPage(R.string.onboarding_3_title, 3);
        onView(withId(R.id.pager)).perform(swipeLeft()); // already last: nothing happens
        showsPage(R.string.onboarding_3_title, 3);
        onView(withId(R.id.next)).check(matches(isDisplayed()));
    }

    @Test public void pageIndicatorMarksTheCurrentPage() {
        ActivityScenario<OnboardingActivity> s = ActivityScenario.launch(OnboardingActivity.class);
        scenario = s;
        waitFor(withId(R.id.next), 8000);
        assertSelectedDot(s, 0);
        onView(withId(R.id.next)).perform(click());
        waitFor(allOf(withText(R.string.onboarding_2_title), isDisplayed()), 6000);
        assertSelectedDot(s, 1);
        onView(withId(R.id.next)).perform(click());
        waitFor(allOf(withText(R.string.onboarding_3_title), isDisplayed()), 6000);
        assertSelectedDot(s, 2);
    }

    private void assertSelectedDot(ActivityScenario<OnboardingActivity> s, int expected) {
        int[] state = new int[2];
        for (int attempt = 0; attempt < 30; attempt++) { // the selected dot grows with a short animation
            s.onActivity(a -> {
                LinearLayout dots = a.findViewById(R.id.dots);
                state[0] = dots.getChildCount();
                state[1] = -1;
                for (int i = 0; i < dots.getChildCount(); i++) {
                    if (dots.getChildAt(i).isSelected()) {
                        assertEquals("only one selected dot", -1, state[1]);
                        state[1] = i;
                    }
                }
            });
            if (state[1] == expected) break;
            android.os.SystemClock.sleep(100);
        }
        assertEquals(3, state[0]);
        assertEquals(expected, state[1]);
    }

    @Test public void backReturnsToThePreviousPageAndLeavesFromTheFirst() {
        ActivityScenario<OnboardingActivity> s = ActivityScenario.launch(OnboardingActivity.class);
        scenario = s;
        waitFor(withId(R.id.next), 8000);
        onView(withId(R.id.next)).perform(click());
        showsPage(R.string.onboarding_2_title, 2);
        androidx.test.espresso.Espresso.pressBack();
        showsPage(R.string.onboarding_1_title, 1);
        assertFalse("back is not completion", prefs.onboardingDone());
        pressBackUnconditionally(); // first page: back leaves, like any other root screen
        for (int i = 0; i < 30 && s.getState() != androidx.lifecycle.Lifecycle.State.DESTROYED; i++) {
            android.os.SystemClock.sleep(200);
        }
        assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED, s.getState());
        assertFalse(prefs.onboardingDone());
    }

    @Test public void returningUsersGoStraightToLogin() {
        prefs.setOnboardingDone(true);
        scenario = ActivityScenario.launch(SplashActivity.class);
        waitFor(withId(R.id.login_button), 8000);
    }

    @Test public void relaunchAfterCompletionDoesNotShowOnboardingAgain() {
        launchFromSplash();
        onView(withId(R.id.skip)).perform(click());
        waitFor(withId(R.id.login_button), 8000);
        closeQuietly(scenario);
        scenario = ActivityScenario.launch(SplashActivity.class);
        waitFor(withId(R.id.login_button), 8000);
    }

    @Test public void completionSurvivesLogout() {
        launchFromSplash();
        onView(withId(R.id.skip)).perform(click());
        waitFor(withId(R.id.login_button), 8000);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        waitFor(withText("Hello, Elysha"), 10000);
        onView(withId(R.id.nav_settings)).perform(click());
        onView(withId(R.id.logout)).perform(androidx.test.espresso.action.ViewActions.scrollTo(), click());
        onView(withText(R.string.logout)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
        waitFor(withId(R.id.login_button), 10000); // login, not onboarding
        assertTrue(prefs.onboardingDone());
        scenario = ActivityScenario.launch(SplashActivity.class);
        waitFor(withId(R.id.login_button), 8000);
    }

    @Test public void signedInUsersFromBeforeOnboardingSkipItAndAreMarkedDone() {
        scenario = ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        waitFor(withId(R.id.nav_bar), 15000);
        closeQuietly(scenario);
        prefs.setOnboardingDone(false);
        scenario = ActivityScenario.launch(SplashActivity.class);
        waitFor(withId(R.id.nav_bar), 10000);
        assertTrue(prefs.onboardingDone());
    }

    @Test public void packagedIllustrationsDecodeAtTheirOriginalAspectRatio() {
        int[][] expected = {{R.drawable.onboarding_welcome, 1000, 1000}, {R.drawable.onboarding_daily_care, 500, 500},
                {R.drawable.onboarding_all_pets, 740, 740}};
        for (int[] e : expected) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inScaled = false;
            Bitmap b = BitmapFactory.decodeResource(app.getResources(), e[0], o);
            assertNotNull("decodes", b);
            assertEquals(e[1], b.getWidth());
            assertEquals(e[2], b.getHeight());
        }
        // The circular art keeps transparent corners so it blends into the page background.
        Bitmap circle = BitmapFactory.decodeResource(app.getResources(), R.drawable.onboarding_daily_care);
        assertEquals(0, android.graphics.Color.alpha(circle.getPixel(2, 2)));
        assertEquals(255, android.graphics.Color.alpha(circle.getPixel(circle.getWidth() / 2, circle.getHeight() / 2)));
    }

    @Test public void eachPageShowsItsOwnIllustrationUndistorted() {
        ActivityScenario<OnboardingActivity> s = ActivityScenario.launch(OnboardingActivity.class);
        scenario = s;
        waitFor(withId(R.id.next), 8000);
        int[] titles = {R.string.onboarding_1_title, R.string.onboarding_2_title, R.string.onboarding_3_title};
        int[] images = {R.string.onboarding_1_image, R.string.onboarding_2_image, R.string.onboarding_3_image};
        for (int i = 0; i < 3; i++) {
            waitFor(allOf(withText(titles[i]), isDisplayed()), 6000);
            final int idx = i;
            onView(allOf(withContentDescription(images[i]), isDisplayed())).check(matches(isDisplayed()));
            onView(allOf(withContentDescription(images[i]), isDisplayed())).check((view, e) -> {
                ImageView iv = (ImageView) view;
                assertEquals(ImageView.ScaleType.FIT_CENTER, iv.getScaleType());
                assertNotNull(iv.getDrawable());
                assertTrue("has size", iv.getWidth() > 0 && iv.getHeight() > 0);
                float ratio = (float) iv.getDrawable().getIntrinsicWidth() / iv.getDrawable().getIntrinsicHeight();
                assertEquals("square artwork stays square (page " + idx + ")", 1f, ratio, 0.01f);
            });
            if (i < 2) onView(withId(R.id.next)).perform(click());
        }
    }

    @Test public void layoutFitsTheScreenAndTabletContentStaysNarrow() {
        launchFromSplash();
        onView(withId(R.id.next)).check((v, e) -> {
            int[] loc = new int[2];
            v.getLocationOnScreen(loc);
            int screenW = v.getRootView().getWidth();
            assertTrue("button inside the screen", loc[0] >= 0 && loc[0] + v.getWidth() <= screenW);
            float maxPx = v.getResources().getDimension(R.dimen.onboarding_content_max_width);
            assertTrue("button no wider than the content column", v.getWidth() <= maxPx + 1);
            if (isTablet()) assertTrue("tablet uses the wider column, not full width", v.getWidth() < screenW * 0.9f);
        });
        onView(allOf(withText(R.string.onboarding_1_title), isDisplayed())).check((v, e) -> {
            float maxPx = v.getResources().getDimension(R.dimen.onboarding_content_max_width);
            assertTrue("title wraps inside the column", v.getWidth() <= maxPx + 1);
        });
    }

    @Test public void darkThemeKeepsEverythingVisible() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES));
        launchFromSplash();
        onView(allOf(withText(R.string.onboarding_1_title), isDisplayed())).check(matches(isDisplayed()));
        onView(withId(R.id.next)).check(matches(isDisplayed()));
        onView(withId(R.id.skip)).check(matches(isDisplayed()));
        onView(withId(R.id.root)).check((v, e) -> {
            int night = v.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            assertEquals(android.content.res.Configuration.UI_MODE_NIGHT_YES, night);
        });
    }
}
