package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.action.GeneralSwipeAction;
import androidx.test.espresso.action.Press;
import androidx.test.espresso.action.Swipe;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Swipes with system animations ON, as on a real phone. The rest of the suite runs with animations off, which
 * hid a bug: the completed row stayed off screen because the task update arrived during the row's change animation.
 */
@RunWith(AndroidJUnit4.class)
public class SwipeWithAnimationsTest {
    @Before public void setUp() {
        signOut();
        setAnimationScale(0f);
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Test", uniqueEmail(), "Password123");
        addPet("Milo", "Cat");
        addTask("Evening feed", "Milo");
        setAnimationScale(1f);
        android.os.SystemClock.sleep(1500); // the form is still closing: a swipe sent now never reaches the list
    }

    @After public void tearDown() {
        setAnimationScale(0f); // the rest of the suite runs with animations off
        signOut();
    }

    @Test public void theRowIsBackOnScreenAfterSwipeRightCompletesIt() {
        swipeFirstRow(R.id.list, true);
        android.os.SystemClock.sleep(2500);
        assertRowAtRest(R.id.list, R.string.status_completed);
    }

    @Test public void theRowIsBackOnScreenAfterSwipeLeftIsCancelled() {
        swipeFirstRow(R.id.list, false);
        waitFor(withText(R.string.delete_task_title), 5000);
        onView(withText(R.string.cancel)).inRoot(isDialog()).perform(click());
        android.os.SystemClock.sleep(1500);
        assertRowAtRest(R.id.list, null);
    }

    @Test public void theRowOnTheHomeScreenIsBackToo() {
        openTab(R.id.nav_dashboard);
        waitFor(withId(R.id.today_list), 10000);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            View list = resumed().findViewById(R.id.today_list);
            list.requestRectangleOnScreen(new android.graphics.Rect(0, 0, list.getWidth(), list.getHeight()), true);
        });
        android.os.SystemClock.sleep(800);
        swipeFirstRow(R.id.today_list, true);
        android.os.SystemClock.sleep(2500);
        assertRowAtRest(R.id.today_list, R.string.status_completed);
    }

    private static android.app.Activity resumed() {
        return ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).iterator().next();
    }

    private static void swipeFirstRow(int listId, boolean right) {
        onView(withId(listId)).perform(RecyclerViewActions.actionOnItemAtPosition(0, new GeneralSwipeAction(Swipe.SLOW,
                v -> point(v, right ? 0.1f : 0.9f), v -> point(v, right ? 0.98f : 0.02f), Press.FINGER)));
    }

    private static float[] point(View v, float fraction) {
        int[] xy = new int[2];
        v.getLocationOnScreen(xy);
        return new float[]{xy[0] + v.getWidth() * fraction, xy[1] + v.getHeight() / 2f};
    }

    /** Reads the row directly: Espresso would only say "not displayed" and hide why. */
    private static void assertRowAtRest(int listId, Integer statusRes) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            android.app.Activity a = resumed();
            RecyclerView list = a.findViewById(listId);
            RecyclerView.ViewHolder row = list.findViewHolderForAdapterPosition(0);
            assertNotNull("the row must be laid out", row);
            assertEquals("the row must be back in place", 0f, row.itemView.getTranslationX(), 0.5f);
            assertEquals("the row must be opaque", 1f, row.itemView.getAlpha(), 0.01f);
            if (statusRes != null) {
                assertEquals(a.getString(statusRes), ((TextView) row.itemView.findViewById(R.id.task_status)).getText().toString());
            }
        });
        assertNoSwipeColourLeft(listId);
    }

    private static int get(java.util.concurrent.Future<Integer> f) {
        try {
            return f.get(5, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new AssertionError("the screen copy did not finish", e);
        }
    }

    /** Looks at the real screen: after a cancelled swipe the row was back, but the red band stayed behind it. */
    private static void assertNoSwipeColourLeft(int listId) {
        android.app.Activity[] a = new android.app.Activity[1];
        android.graphics.Rect area = new android.graphics.Rect();
        java.util.List<android.graphics.Rect> labels = new java.util.ArrayList<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            a[0] = resumed();
            View list = a[0].findViewById(listId);
            int[] xy = new int[2];
            list.getLocationInWindow(xy);
            list.getLocalVisibleRect(area);
            area.offset(xy[0], xy[1]);
            // The "Completed" label has the same green on purpose; everything around it must be free of it.
            RecyclerView rows = (RecyclerView) list;
            for (int i = 0; i < rows.getChildCount(); i++) {
                View label = rows.getChildAt(i).findViewById(R.id.task_status);
                if (label == null) continue;
                label.getLocationInWindow(xy);
                labels.add(new android.graphics.Rect(xy[0], xy[1], xy[0] + label.getWidth(), xy[1] + label.getHeight()));
            }
        });
        android.graphics.Bitmap shot = android.graphics.Bitmap.createBitmap(area.width(), area.height(), android.graphics.Bitmap.Config.ARGB_8888);
        java.util.concurrent.CompletableFuture<Integer> copied = new java.util.concurrent.CompletableFuture<>();
        android.view.PixelCopy.request(a[0].getWindow(), area, shot, copied::complete, new android.os.Handler(android.os.Looper.getMainLooper()));
        assertEquals("the screen could not be read", android.view.PixelCopy.SUCCESS, get(copied));
        int[] pixels = new int[shot.getWidth() * shot.getHeight()];
        shot.getPixels(pixels, 0, shot.getWidth(), 0, 0, shot.getWidth(), shot.getHeight());
        int red = a[0].getColor(R.color.error), green = a[0].getColor(R.color.success), left = 0;
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] != red && pixels[i] != green) continue;
            int x = area.left + i % shot.getWidth(), y = area.top + i / shot.getWidth();
            boolean onLabel = false;
            for (android.graphics.Rect r : labels) onLabel |= r.contains(x, y);
            if (!onLabel) left++;
        }
        assertEquals("pixels of the swipe background still on screen", 0, left);
    }
}
