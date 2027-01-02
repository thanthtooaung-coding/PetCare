package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.SystemClock;
import android.util.Log;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.R;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Work without a connection and on slow connections. Needs rules-test/slow-network.js between the device and the
 * emulator, so it is skipped unless -e network true is given (use -e persistence true with it).
 * The measured times go to Logcat with the tag NetTest.
 */
@RunWith(AndroidJUnit4.class)
public class NetworkPerformanceTest {
    private static final int RUNS = 10;

    @Before public void setUp() throws Exception {
        org.junit.Assume.assumeTrue("only with -e network true",
                "true".equals(InstrumentationRegistry.getArguments().getString("network")));
        network("fast");
        signInFresh();
        putPet("milo", "Milo", "Cat");
        putTask("feed", "Feed Milo", "milo", "Milo", at(0, 23, 0), false);
    }

    @After public void tearDown() throws Exception {
        if (!"true".equals(InstrumentationRegistry.getArguments().getString("network"))) return;
        network("fast");
        signOut();
    }

    private static void network(String profile) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL("http://127.0.0.1:18081/" + profile).openConnection();
        try {
            assertEquals(200, c.getResponseCode());
        } finally {
            c.disconnect();
        }
        Log.i("NetTest", "network " + profile);
    }

    private static void shot(String name) {
        SystemClock.sleep(1200);
        File dir = new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir(null), "evidence");
        dir.mkdirs();
        shell("screencap -p " + new File(dir, name + ".png").getAbsolutePath());
    }

    private static org.hamcrest.Matcher<android.view.View> row(String title) {
        return allOf(withId(R.id.task_title), withText(title));
    }

    /** Right after reconnecting, a read from the server is refused until the connection is ready, so it is repeated. */
    private static <T> T fromServer(java.util.concurrent.Callable<com.google.android.gms.tasks.Task<T>> read) throws Exception {
        long end = SystemClock.elapsedRealtime() + 90000;
        while (true) {
            try {
                return Tasks.await(read.call(), 30, TimeUnit.SECONDS);
            } catch (java.util.concurrent.ExecutionException e) {
                if (SystemClock.elapsedRealtime() > end) throw e;
                SystemClock.sleep(500);
            }
        }
    }

    /** NET-OFF-001 and NET-SYN-001: a new task and a tick made offline are visible at once and reach the server later. */
    @Test public void changesMadeOfflineAreShownAndSyncedLater() throws Exception {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openTab(R.id.nav_tasks);
            waitFor(row("Feed Milo"), 15000);

            network("offline");
            addTask("Offline walk", "Milo");
            onView(allOf(withId(R.id.check_done), isDescendantOfA(allOf(withParent(withId(R.id.list)), hasDescendant(row("Feed Milo")))))).perform(click());
            waitFor(allOf(withId(R.id.task_status), withText(R.string.status_completed)), 10000);
            DocumentSnapshot local = Tasks.await(col("careTasks").document("feed").get(Source.CACHE), 10, TimeUnit.SECONDS);
            assertTrue("still waiting for the server", local.getMetadata().hasPendingWrites());
            shot("net-offline-tasks");

            network("fast");
            long start = SystemClock.elapsedRealtime();
            Tasks.await(FirebaseFirestore.getInstance().waitForPendingWrites(), 120, TimeUnit.SECONDS);
            Log.i("NetTest", "sync after reconnect ms=" + (SystemClock.elapsedRealtime() - start));
            assertEquals(1, fromServer(() -> col("careTasks").whereEqualTo("title", "Offline walk").get(Source.SERVER)).size());
            DocumentSnapshot server = fromServer(() -> col("careTasks").document("feed").get(Source.SERVER));
            assertEquals(Boolean.TRUE, server.getBoolean("completed"));
            assertFalse(server.getMetadata().hasPendingWrites());
            assertEquals("the completion is stored once", 1,
                    fromServer(() -> col("taskCompletions").get(Source.SERVER)).size());
            shot("net-synced-tasks");
        }
    }

    /** NET-OFF-002: records that were loaded before can be read after the app is opened again without a connection. */
    @Test public void savedRecordsCanBeReadOffline() throws Exception {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openTab(R.id.nav_pets);
            waitFor(allOf(withId(R.id.pet_name), withText("Milo")), 15000);
            openTab(R.id.nav_tasks);
            waitFor(row("Feed Milo"), 15000);
        }
        network("offline");
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            openTab(R.id.nav_pets);
            waitFor(allOf(withId(R.id.pet_name), withText("Milo")), 15000);
            shot("net-offline-pets");
            openTab(R.id.nav_tasks);
            waitFor(row("Feed Milo"), 15000);
        }
    }

    /** NET-PER-001: time to load 100 tasks, to store one task, and to see a new task in the list, for each network. */
    @Test public void timesOnDifferentNetworks() throws Exception {
        for (int i = 0; i < 99; i++) putTask("t" + i, "Task " + i, "milo", "Milo", at(1 + i % 20, 9, 0), false);
        for (String profile : new String[]{"fast", "4g", "3g", "slow"}) {
            network(profile);
            read("pets", "milo"); // the connection itself is not part of the times
            long[] load = new long[RUNS], save = new long[RUNS], show = new long[RUNS];
            for (int i = 0; i < RUNS; i++) {
                long t = SystemClock.elapsedRealtime();
                QuerySnapshot q = Tasks.await(col("careTasks").get(Source.SERVER), 60, TimeUnit.SECONDS);
                load[i] = SystemClock.elapsedRealtime() - t;
                assertTrue(q.size() >= 100);

                String id = "new_" + profile + i;
                java.util.concurrent.CountDownLatch shown = new java.util.concurrent.CountDownLatch(1);
                long[] seen = {0};
                com.google.firebase.firestore.ListenerRegistration reg = col("careTasks").document(id).addSnapshotListener(Runnable::run, (d, e) -> {
                    if (d != null && d.exists() && seen[0] == 0) {
                        seen[0] = SystemClock.elapsedRealtime();
                        shown.countDown();
                    }
                });
                t = SystemClock.elapsedRealtime();
                com.google.android.gms.tasks.Task<Void> write = col("careTasks").document(id).set(map("title", id, "petId", "milo",
                        "petName", "Milo", "category", "FEEDING", "priority", "MEDIUM", "dueAt", at(0, 22, 0), "completed", false,
                        "reminderEnabled", false, "ownerUid", com.google.firebase.auth.FirebaseAuth.getInstance().getUid()));
                assertTrue(shown.await(60, TimeUnit.SECONDS));
                show[i] = seen[0] - t;
                Tasks.await(write, 60, TimeUnit.SECONDS);
                save[i] = SystemClock.elapsedRealtime() - t;
                reg.remove();
            }
            Log.i("NetTest", profile + " load100 " + summary(load) + " | save " + summary(save) + " | visible " + summary(show));
        }
    }

    private static String summary(long[] v) {
        long[] s = v.clone();
        Arrays.sort(s);
        return "median=" + (s[RUNS / 2 - 1] + s[RUNS / 2]) / 2 + " min=" + s[0] + " max=" + s[RUNS - 1];
    }
}
