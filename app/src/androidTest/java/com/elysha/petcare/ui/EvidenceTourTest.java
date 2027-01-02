package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.bin.RecycleBinActivity;
import com.elysha.petcare.ui.expenses.ExpenseEditActivity;
import com.elysha.petcare.ui.expenses.ExpensesActivity;
import com.elysha.petcare.ui.pets.PetDetailActivity;
import com.elysha.petcare.ui.pets.PetEditActivity;
import com.elysha.petcare.ui.places.PlacesActivity;
import com.elysha.petcare.ui.routines.RoutineHistoryActivity;
import com.elysha.petcare.ui.tasks.TaskEditActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;

/**
 * Not a check but a camera: puts the same demo records into the emulator and saves a picture of each screen, so the
 * pictures of two versions of the app can be put side by side. Skipped unless -e tourPrefix is given. The files go to
 * the app's external files folder (files/evidence/&lt;prefix&gt;-name.png).
 */
@RunWith(AndroidJUnit4.class)
public class EvidenceTourTest {
    /** False for the pictures of the version before the reviewers' changes. */
    private final boolean newScreens = !"before".equals(InstrumentationRegistry.getArguments().getString("tourPrefix", "").split("-")[0]);
    private String prefix;
    private File dir;

    @After public void tearDown() {
        signOut();
    }

    private static Context app() {
        return InstrumentationRegistry.getInstrumentation().getTargetContext();
    }

    /** The real screen, so dialogs and snackbars are in the picture too. */
    private void shot(String name) {
        android.os.SystemClock.sleep(1500);
        shell("screencap -p " + new File(dir, prefix + "-" + name + ".png").getAbsolutePath());
    }

    private void seed() throws Exception {
        put("pets", "milo", "name", "Milo", "species", "Cat", "breed", "British Shorthair", "gender", "MALE",
                "birthday", at(-900, 0, 0), "weight", 4.6, "description", "Shy with visitors.",
                "allergies", Arrays.asList(map("name", "Chicken", "type", "FOOD", "severity", "MODERATE", "recordedOn", at(-200, 0, 0), "notes", "Itchy skin")),
                "vaccinations", Arrays.asList(map("name", "Rabies", "givenOn", at(-120, 0, 0), "nextDue", at(245, 0, 0), "clinic", "Happy Paws Vet"),
                        map("name", "FVRCP", "givenOn", at(-400, 0, 0), "nextDue", at(-35, 0, 0), "clinic", "Happy Paws Vet")),
                "favouriteToys", Arrays.asList(map("name", "Feather wand", "category", "OTHER"), map("name", "Red ball", "category", "BALL")));
        put("pets", "biscuit", "name", "Biscuit", "species", "Dog", "breed", "Corgi", "gender", "FEMALE",
                "birthday", at(-1500, 0, 0), "weight", 11.2, "description", "Loves the park.");
        put("careRoutines", "breakfast", "petId", "milo", "petName", "Milo", "title", "Breakfast", "category", "FEEDING",
                "priority", "MEDIUM", "frequency", "DAILY", "hour", 7, "minute", 30, "active", true, "reminderEnabled", true,
                "supplies", "Wet food, clean bowl");
        for (int d = -6; d <= 0; d++) {
            if (d == -3) continue; // one missed day
            String id = "breakfast_" + LocalDate.now().plusDays(d).toString().replace("-", "");
            Date done = at(d, 7, d % 2 == 0 ? 42 : 25);
            put("careTasks", id, "petId", "milo", "petName", "Milo", "title", "Breakfast", "category", "FEEDING", "priority", "MEDIUM",
                    "dueAt", at(d, 7, 30), "completed", true, "completedAt", done, "routineId", "breakfast", "reminderEnabled", true);
            put("taskCompletions", id, "taskId", id, "routineId", "breakfast", "petId", "milo", "petName", "Milo", "title", "Breakfast",
                    "dueAt", at(d, 7, 30), "completedAt", done);
        }
        put("careTasks", "walk", "petId", "biscuit", "petName", "Biscuit", "title", "Evening walk", "category", "WALK", "priority", "HIGH",
                "dueAt", at(0, 23, 30), "completed", false, "reminderEnabled", false);
        put("careTasks", "vet", "petId", "biscuit", "petName", "Biscuit", "title", "Yearly check-up", "category", "VET", "priority", "HIGH", "placeId", newScreens ? "vet" : null,
                "dueAt", at(2, 10, 0), "completed", false, "reminderEnabled", false);
        put("careTasks", "brush", "petId", "milo", "petName", "Milo", "title", "Brush coat", "category", "GROOMING", "priority", "LOW",
                "dueAt", at(-1, 18, 0), "completed", false, "reminderEnabled", false);
        if (!newScreens) return;
        put("places", "vet", "name", "Happy Paws Vet", "category", "VETERINARY", "latitude", 16.8050, "longitude", 96.1560,
                "address", "Example Street 12, Yangon", "phone", "01 234 567", "associatedPetIds", Arrays.asList("biscuit"), "isFavorite", true);
        putExpense("e1", "Yearly check-up", 6500, "VETERINARY", at(0, 0, 0), "milo", "Milo");
        await(col("expenses").document("e1").update(map("provider", "Happy Paws Vet", "purpose", "Yearly check-up", "nextDate", at(180, 0, 0))));
        putExpense("e2", "Food for both", 4200, "FOOD", at(0, 0, 0), "milo", "biscuit", "Milo", "Biscuit");
        putExpense("e3", "Bath and trim", 3000, "GROOMING", at(-35, 0, 0), "biscuit", "Biscuit");
        putExpense("e4", "Worming tablets", 1250, "MEDICATION", at(-40, 0, 0), "milo", "Milo");
        await(col("expenses").document("e4").update(map("product", "Worming tablets", "purpose", "Worms", "dosage", "1 tablet, as prescribed", "provider", "Dr. Aye")));
        putExpense("e5", "Dry food", 2800, "FOOD", at(-70, 0, 0), "biscuit", "Biscuit");
        putExpense("e6", "Squeaky duck", 600, "TOYS", at(-100, 0, 0), "biscuit", "Biscuit");
        putExpense("e7", "New lead", 1500, "SUPPLIES", at(-130, 0, 0), "biscuit", "Biscuit");
        java.util.Date gone = at(-12, 9, 0);
        java.util.Date expire = com.elysha.petcare.bin.RetentionPolicy.expireAt(gone);
        put("careTasks", "old", "petId", "biscuit", "petName", "Biscuit", "title", "Clip nails", "dueAt", at(-13, 9, 0), "completed", false, "deletedAt", gone, "expireAt", expire);
        put("pets", "coco", "name", "Coco", "species", "Rabbit", "deletedAt", at(-1, 9, 0), "expireAt", com.elysha.petcare.bin.RetentionPolicy.expireAt(at(-1, 9, 0)));
    }

    @Test public void tour() throws Exception {
        prefix = InstrumentationRegistry.getArguments().getString("tourPrefix");
        org.junit.Assume.assumeTrue("only with -e tourPrefix", prefix != null);
        boolean night = "true".equals(InstrumentationRegistry.getArguments().getString("night"));
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(
                night ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO));
        dir = new File(app().getExternalFilesDir(null), "evidence");
        dir.mkdirs();
        signOut();
        ActivityScenario.launch(com.elysha.petcare.ui.onboarding.OnboardingActivity.class);
        shot("welcome");
        ActivityScenario.launch(com.elysha.petcare.ui.auth.ForgotPasswordActivity.class);
        shot("reset-password");
        ActivityScenario.launch(com.elysha.petcare.ui.auth.RegisterActivity.class);
        shot("register");
        ActivityScenario.launch(LoginActivity.class);
        shot("login");
        registerThroughUi("Emily Demo", uniqueEmail(), "Password123");
        if (newScreens) {
            shot("empty-home");
            openTab(R.id.nav_pets);
            shot("empty-pets");
            openTab(R.id.nav_tasks);
            onView(withId(R.id.mode_day)).perform(click());
            shot("empty-day");
            onView(withId(R.id.mode_list)).perform(click());
            open(ExpensesActivity.intent(app(), null), "empty-expenses");
            open(RecycleBinActivity.intent(app()), "empty-bin");
            openTab(R.id.nav_dashboard);
        }
        seed();
        android.os.SystemClock.sleep(4000);

        shot("home");
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> ((MainActivity) resumed()).simulateShake());
        shot("reset-dialog");
        androidx.test.espresso.Espresso.pressBack();
        openTab(R.id.nav_pets);
        waitFor(withId(R.id.fab), 10000);
        shot("pets");
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 10000);
        shot("tasks");
        if (newScreens) {
            onView(withId(R.id.mode_day)).perform(click());
            shot("schedule-day");
            onView(withId(R.id.mode_week)).perform(click());
            shot("schedule-week");
            onView(withId(R.id.mode_list)).perform(click());
        }
        openTab(R.id.nav_routines);
        shot("routines");
        if (newScreens) {
            onView(withId(R.id.routine_calendar)).perform(click());
            shot("routine-calendar");
            onView(withId(R.id.routine_manage)).perform(click());
            onView(withId(R.id.routine_filter)).perform(click());
            shot("routine-filter");
            androidx.test.espresso.Espresso.pressBack();
        }
        openTab(R.id.nav_settings);
        shot("settings");
        open(RoutineHistoryActivity.intent(app(), "breakfast", "Breakfast"), "routine-history");
        open(PetDetailActivity.intent(app(), "milo"), "pet-details");
        open(PetEditActivity.intent(app(), "milo"), "pet-edit");
        if (!newScreens) return;
        openWeekly();
        openHealth(PetDetailActivity.intent(app(), "milo"), "pet-details-health");
        openHealth(PetEditActivity.intent(app(), "milo"), "pet-edit-health");
        openScrolled(ExpensesActivity.intent(app(), null), "expenses", R.id.pets);
        openScrolled(ExpensesActivity.intent(app(), "milo"), "pet-expenses", R.id.care);
        openScrolled(ExpenseEditActivity.intent(app(), "e1", null), "expense-edit", R.id.next);
        open(TaskEditActivity.intent(app(), "vet", null), "task-edit");
        open(PlacesActivity.intent(app()), "places");
        open(com.elysha.petcare.ui.places.PlaceDetailActivity.intent(app(), "vet"), "place-details");
        open(com.elysha.petcare.ui.places.PlaceEditActivity.intent(app(), "vet"), "place-edit");
        open(com.elysha.petcare.ui.places.PlacePickerActivity.intent(app(), 16.8050, 96.1560), "place-picker");
        open(com.elysha.petcare.ui.routines.RoutineEditActivity.intent(app(), "breakfast"), "routine-edit");
        open(com.elysha.petcare.ui.tasks.SmsDelegationActivity.intent(app(), "vet"), "sms");
        launch(TaskEditActivity.intent(app(), "vet", null));
        onView(withId(R.id.place)).perform(scrollTo(), click());
        shot("task-place");
        androidx.test.espresso.Espresso.pressBack();
        close();
        openTab(R.id.nav_dashboard);
        onView(withId(R.id.recent_list)).perform(scrollTo());
        shot("home-2");
        launch(TaskEditActivity.intent(app(), "brush", null));
        onView(withId(R.id.delete)).perform(scrollTo(), click());
        shot("delete-dialog");
        close();
        // The message after deleting, then the bin with it.
        PetCareApp.container(app()).recycleBin.delete(new DeletedItem(DeletedItem.Type.TASK, "brush", "Brush coat"));
        shot("undo");
        open(RecycleBinActivity.intent(app()), "recycle-bin");
    }

    private static android.app.Activity resumed() {
        return androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).iterator().next();
    }

    private void open(Intent intent, String name) {
        app().startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        android.os.SystemClock.sleep(2500);
        shot(name);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> resumed().finish());
        android.os.SystemClock.sleep(1000);
    }

    private static void launch(Intent intent) {
        app().startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        android.os.SystemClock.sleep(2500);
    }

    private static void close() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> resumed().finish());
        android.os.SystemClock.sleep(1000);
    }

    private void openWeekly() {
        launch(RoutineHistoryActivity.intent(app(), "breakfast", "Breakfast"));
        onView(withId(R.id.history_weekly)).perform(click());
        shot("routine-history-weekly");
        close();
    }

    private void openHealth(Intent intent, String name) {
        launch(intent);
        for (int section : new int[]{R.id.allergies, R.id.vaccinations, R.id.toys}) {
            onView(allOf(withId(R.id.health_header), isDescendantOfA(withId(section)))).perform(scrollTo(), click());
        }
        onView(allOf(withId(R.id.health_header), isDescendantOfA(withId(R.id.toys)))).perform(scrollTo());
        shot(name);
        close();
    }

    private void openScrolled(Intent intent, String name, int target) {
        launch(intent);
        shot(name);
        onView(withId(target)).perform(scrollTo());
        shot(name + "-2");
        close();
    }
}
