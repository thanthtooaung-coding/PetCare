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

    /**
     * Closes a scenario without failing the test when the device is slow to destroy the activity. BlueStacks
     * sometimes leaves a finished root activity in STOPPING ("Queue is too deep! Purged item" in logcat), which
     * makes ActivityScenario.close() time out after the assertions under test have already passed.
     */
    static void closeQuietly(androidx.test.core.app.ActivityScenario<?> scenario) {
        try {
            scenario.close();
        } catch (AssertionError e) {
            android.util.Log.w("PetCareTest", "scenario did not reach DESTROYED in time: " + e.getMessage());
        }
    }

    /**
     * Clicks a view, retrying when the window has not got input focus yet. On BlueStacks the first touch after an
     * activity switch is sometimes rejected ("Error performing 'click (after 3 attempts)'").
     */
    static void clickWithRetry(int viewId) {
        androidx.test.espresso.PerformException last = null;
        for (int i = 0; i < 4; i++) {
            try {
                androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(viewId))
                        .perform(androidx.test.espresso.action.ViewActions.click());
                return;
            } catch (androidx.test.espresso.PerformException e) {
                last = e;
                android.os.SystemClock.sleep(1500);
            }
        }
        throw last;
    }

    static boolean isTablet() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext().getResources()
                .getConfiguration().smallestScreenWidthDp >= 600;
    }

    /** Turns system animations on (1) or off (0) for the device, as the Motion helpers read the global setting. */
    static void setAnimationScale(float scale) {
        try {
            android.os.ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation().getUiAutomation()
                    .executeShellCommand("settings put global animator_duration_scale " + scale);
            new java.io.FileInputStream(fd.getFileDescriptor()).read(new byte[64]);
            fd.close();
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Runs a shell command as the shell user and returns its output. */
    static String shell(String command) {
        try {
            android.os.ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            try (java.io.InputStream in = new java.io.FileInputStream(fd.getFileDescriptor())) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Opens a tab of the main screen. A tap sent while the screen is still opening is lost, so the tab bar is
     * checked and the tap repeated.
     */
    static void openTab(int itemId) {
        for (int i = 0; i < 5; i++) {
            onView(withId(itemId)).perform(click());
            for (int k = 0; k < 5; k++) {
                if (selectedTab() == itemId) return;
                android.os.SystemClock.sleep(200);
            }
        }
        throw new AssertionError("the tab did not open");
    }

    private static int selectedTab() {
        int[] id = {0};
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            for (android.app.Activity a : androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED)) {
                com.google.android.material.navigation.NavigationBarView bar = a.findViewById(R.id.nav_bar);
                if (bar != null) id[0] = bar.getSelectedItemId();
            }
        });
        return id[0];
    }

    static void addPet(String name, String species) {
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.name, name);
        pickDropdown(R.id.species, species);
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(androidx.test.espresso.action.ViewActions.scrollTo(), click());
        waitFor(org.hamcrest.Matchers.allOf(withId(R.id.pet_name), withText(name)), 15000);
    }

    static void addTask(String title, String petName) {
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, title);
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, petName);
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(androidx.test.espresso.action.ViewActions.scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        onView(withId(R.id.save)).perform(androidx.test.espresso.action.ViewActions.scrollTo(), click());
        waitFor(org.hamcrest.Matchers.allOf(withId(R.id.task_title), withText(title)), 15000);
    }

    // ---- Records written straight to the emulator, for tests that start from existing data ----

    /** Creates an account in the Auth emulator and leaves it signed in; returns its uid. */
    static String signInFresh() throws Exception {
        signOut();
        return com.google.android.gms.tasks.Tasks.await(com.google.firebase.auth.FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(uniqueEmail(), "Password123"), 20, java.util.concurrent.TimeUnit.SECONDS).getUser().getUid();
    }

    static com.google.firebase.firestore.CollectionReference col(String name) {
        return com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users")
                .document(com.google.firebase.auth.FirebaseAuth.getInstance().getUid()).collection(name);
    }

    static java.util.Map<String, Object> map(Object... kv) {
        java.util.Map<String, Object> m = new java.util.HashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    static void put(String col, String id, Object... kv) throws Exception {
        java.util.Map<String, Object> m = map(kv);
        m.put("ownerUid", com.google.firebase.auth.FirebaseAuth.getInstance().getUid());
        await(col(col).document(id).set(m));
    }

    static <T> T await(com.google.android.gms.tasks.Task<T> t) throws Exception {
        return com.google.android.gms.tasks.Tasks.await(t, 15, java.util.concurrent.TimeUnit.SECONDS);
    }

    static com.google.firebase.firestore.DocumentSnapshot read(String col, String id) throws Exception {
        return await(col(col).document(id).get(com.google.firebase.firestore.Source.SERVER));
    }

    static java.util.Date at(int daysFromToday, int hour, int minute) {
        return com.elysha.petcare.utils.DateUtils.toDate(java.time.LocalDate.now().plusDays(daysFromToday), hour, minute, java.time.ZoneId.systemDefault());
    }

    static void putPet(String id, String name, String species) throws Exception {
        put("pets", id, "name", name, "species", species, "gender", "UNKNOWN");
    }

    static void putTask(String id, String title, String petId, String petName, java.util.Date due, boolean done) throws Exception {
        put("careTasks", id, "title", title, "petId", petId, "petName", petName, "category", "FEEDING", "priority", "MEDIUM",
                "dueAt", due, "completed", done, "reminderEnabled", true);
    }

    static void putExpense(String id, String title, long minor, String category, java.util.Date date, String... petIdsThenNames) throws Exception {
        int n = petIdsThenNames.length / 2;
        java.util.List<String> all = java.util.Arrays.asList(petIdsThenNames);
        put("expenses", id, "title", title, "amountMinor", minor, "currency", "USD", "category", category, "date", date,
                "petIds", new java.util.ArrayList<>(all.subList(0, n)), "petNames", new java.util.ArrayList<>(all.subList(n, 2 * n)));
    }
}
