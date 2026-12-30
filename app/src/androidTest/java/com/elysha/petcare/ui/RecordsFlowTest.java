package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.*;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.bin.RecycleBinActivity;
import com.elysha.petcare.ui.expenses.ExpenseEditActivity;
import com.elysha.petcare.ui.expenses.ExpensesActivity;
import com.elysha.petcare.ui.pets.PetDetailActivity;
import com.elysha.petcare.ui.pets.PetEditActivity;
import com.elysha.petcare.ui.routines.RoutineHistoryActivity;
import com.elysha.petcare.utils.UiUtils;
import com.google.firebase.firestore.DocumentSnapshot;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Recycle Bin, schedule, expenses, pet health and routine history through the real screens. */
@RunWith(AndroidJUnit4.class)
public class RecordsFlowTest {
    private final Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final List<ActivityScenario<?>> open = new ArrayList<>();

    @Before public void setUp() throws Exception {
        signInFresh();
        putPet("p1", "Milo", "Cat");
    }

    @After public void tearDown() {
        for (ActivityScenario<?> s : open) closeQuietly(s);
        signOut();
    }

    private void start(Intent i) { open.add(ActivityScenario.launch(i)); }

    private void startMain() {
        start(new Intent(app, MainActivity.class));
        waitFor(withId(R.id.nav_bar), 15000);
    }

    private static Matcher<View> text(int id, String text) { return allOf(withId(id), withText(text)); }

    private static void tap(int id) { onView(withId(id)).perform(scrollTo(), click()); }

    private static void dialogButton(int which) { onView(withId(which)).inRoot(isDialog()).perform(click()); }

    private void deleteTask(String title) {
        waitFor(text(R.id.task_title, title), 15000);
        onView(text(R.id.task_title, title)).perform(click());
        waitFor(text(R.id.title, title), 8000);
        tap(R.id.delete);
        dialogButton(android.R.id.button1);
        waitFor(withText(app.getString(R.string.bin_moved_fmt, title)), 8000);
    }

    private static Matcher<View> onCard(int id, String name) {
        return allOf(withId(id), isDescendantOfA(allOf(withId(R.id.list))), withContentDescription(containsString(name)));
    }

    // ---- Recycle Bin ----

    @Test public void undoBringsADeletedTaskBack() throws Exception {
        putTask("t", "Feed", "p1", "Milo", at(0, 23, 0), false);
        startMain();
        openTab(R.id.nav_tasks);
        deleteTask("Feed");
        onView(text(R.id.task_title, "Feed")).check(doesNotExist());
        onView(withText(R.string.undo)).perform(click());
        waitFor(text(R.id.task_title, "Feed"), 8000);
        assertFalse(read("careTasks", "t").contains("deletedAt"));
    }

    @Test public void afterTwoDeletionsBothWaitInTheBin() throws Exception {
        putTask("a", "Feed", "p1", "Milo", at(0, 22, 0), false);
        putTask("b", "Brush", "p1", "Milo", at(0, 23, 0), false);
        startMain();
        openTab(R.id.nav_tasks);
        deleteTask("Feed");
        deleteTask("Brush"); // replaces the first message
        openTab(R.id.nav_settings);
        waitFor(withId(R.id.row_profile), 5000);
        onView(withId(R.id.logout)).perform(scrollTo()); // moves the button out from under the Undo message
        onView(withId(R.id.open_bin)).perform(scrollTo(), click());
        waitFor(text(R.id.deleted_name, "Feed"), 10000);
        onView(text(R.id.deleted_name, "Brush")).check(matches(isDisplayed()));
        onView(allOf(withId(R.id.deleted_type), hasSibling(text(R.id.deleted_name, "Feed")))).check(matches(withText("Care task · Milo")));
        onView(allOf(withId(R.id.deleted_days_left), hasSibling(hasDescendant(text(R.id.deleted_name, "Feed"))))).check(matches(withText("30 days left")));

        onView(onCard(R.id.restore, "Feed")).perform(click());
        waitFor(withText(app.getString(R.string.bin_restored_fmt, "Feed")), 8000);
        onView(text(R.id.deleted_name, "Feed")).check(doesNotExist());

        onView(onCard(R.id.delete_forever, "Brush")).perform(click());
        dialogButton(android.R.id.button2); // cancel keeps it
        onView(text(R.id.deleted_name, "Brush")).check(matches(isDisplayed()));
        assertTrue(read("careTasks", "b").exists());
        onView(onCard(R.id.delete_forever, "Brush")).perform(click());
        dialogButton(android.R.id.button1);
        waitFor(withText(R.string.bin_empty_title), 8000);
        android.os.SystemClock.sleep(1000);
        assertFalse(read("careTasks", "b").exists());
        assertTrue(read("careTasks", "a").exists());
    }

    @Test public void aDeletedPetComesBackWithItsTasks() throws Exception {
        putTask("t", "Feed", "p1", "Milo", at(0, 23, 0), false);
        startMain();
        openTab(R.id.nav_pets);
        waitFor(text(R.id.pet_name, "Milo"), 10000);
        onView(text(R.id.pet_name, "Milo")).perform(click());
        waitFor(withId(R.id.details), 8000);
        tap(R.id.delete_pet);
        dialogButton(android.R.id.button1);
        waitFor(withText(app.getString(R.string.bin_moved_fmt, "Milo")), 8000);
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 5000);
        onView(text(R.id.task_title, "Feed")).check(doesNotExist());
        start(RecycleBinActivity.intent(app));
        waitFor(text(R.id.deleted_name, "Milo"), 10000);
        onView(text(R.id.deleted_name, "Feed")).check(doesNotExist()); // listed under the pet, not on its own
        onView(onCard(R.id.restore, "Milo")).perform(click());
        waitFor(withText(R.string.bin_empty_title), 8000);
        android.os.SystemClock.sleep(1000);
        assertFalse(read("careTasks", "t").contains("deletedAt"));
        assertFalse(read("pets", "p1").contains("deletedAt"));
    }

    @Test public void anEmptyBinSaysSo() {
        start(RecycleBinActivity.intent(app));
        waitFor(withText(R.string.bin_empty_title), 10000);
        onView(withId(R.id.bin_info)).check(matches(not(isDisplayed())));
    }

    // ---- Schedule ----

    @Test public void theDailyViewMovesBetweenDaysAndSharesTheTaskStatus() throws Exception {
        putTask("today", "Feed", "p1", "Milo", at(0, 23, 0), false);
        putTask("tomorrow", "Vet", "p1", "Milo", at(1, 10, 0), false);
        startMain();
        openTab(R.id.nav_tasks);
        waitFor(text(R.id.task_title, "Feed"), 15000);
        onView(withId(R.id.mode_day)).perform(click());
        waitFor(withText(app.getString(R.string.schedule_today_fmt, UiUtils.formatWeekday(LocalDate.now()))), 5000);
        waitFor(text(R.id.task_title, "Feed"), 5000);
        onView(text(R.id.task_title, "Vet")).check(doesNotExist());
        onView(allOf(withId(R.id.check_done), isDisplayed())).perform(click());
        android.os.SystemClock.sleep(1500);
        assertEquals(true, read("careTasks", "today").getBoolean("completed"));

        onView(withId(R.id.period_next)).perform(click());
        waitFor(text(R.id.task_title, "Vet"), 5000);
        onView(text(R.id.task_title, "Feed")).check(doesNotExist());
        onView(withId(R.id.period_next)).perform(click());
        waitFor(withText(R.string.schedule_empty_message), 5000);
        onView(withId(R.id.period_today)).perform(click());
        waitFor(text(R.id.task_title, "Feed"), 5000);
        onView(allOf(withId(R.id.check_done), isDisplayed())).check(matches(isChecked()));
        onView(withId(R.id.mode_list)).perform(click());
        waitFor(text(R.id.task_title, "Vet"), 5000);
    }

    @Test public void theWeeklyViewShowsSevenDaysAndAnotherWeek() throws Exception {
        putTask("today", "Feed", "p1", "Milo", at(0, 23, 0), true);
        putTask("next", "Vet", "p1", "Milo", at(7, 10, 0), false);
        startMain();
        openTab(R.id.nav_tasks);
        waitFor(text(R.id.task_title, "Feed"), 15000);
        onView(withId(R.id.mode_week)).perform(click());
        android.os.SystemClock.sleep(1500);
        onView(withId(R.id.list)).perform(androidx.test.espresso.contrib.RecyclerViewActions.scrollTo(hasDescendant(text(R.id.task_title, "Feed"))));
        onView(text(R.id.task_title, "Feed")).check(matches(isDisplayed()));
        onView(withId(R.id.list)).perform(androidx.test.espresso.contrib.RecyclerViewActions.scrollTo(hasDescendant(withText("1 of 1 done"))));
        onView(withId(R.id.period_next)).perform(click());
        android.os.SystemClock.sleep(1500);
        onView(withId(R.id.list)).perform(androidx.test.espresso.contrib.RecyclerViewActions.scrollTo(hasDescendant(text(R.id.task_title, "Vet"))));
        onView(text(R.id.task_title, "Feed")).check(doesNotExist());
        assertEquals("looking at the schedule writes nothing", 2, await(col("careTasks").get()).size());
    }

    @Test public void aTapOnTheWeekStripOpensThatDay() throws Exception {
        LocalDate other = LocalDate.now().getDayOfWeek() == java.time.DayOfWeek.MONDAY ? LocalDate.now().plusDays(1) : LocalDate.now().minusDays(1);
        int offset = other.isAfter(LocalDate.now()) ? 1 : -1; // always in the same Monday to Sunday week
        putTask("today", "Feed", "p1", "Milo", at(0, 23, 0), false);
        putTask("other", "Vet", "p1", "Milo", at(offset, 10, 0), false);
        startMain();
        openTab(R.id.nav_tasks);
        waitFor(text(R.id.task_title, "Feed"), 15000);
        onView(withId(R.id.day_strip)).check(matches(not(isDisplayed()))); // the plain list has no days
        onView(withId(R.id.mode_day)).perform(click());
        Matcher<View> day = allOf(withContentDescription(UiUtils.formatWeekday(other)), isDescendantOfA(withId(R.id.day_strip)));
        waitFor(day, 5000);
        onView(day).perform(click());
        waitFor(text(R.id.task_title, "Vet"), 5000);
        onView(text(R.id.task_title, "Feed")).check(doesNotExist());
        onView(day).check(matches(isSelected()));
        onView(withId(R.id.mode_week)).perform(click());
        waitFor(allOf(withContentDescription(app.getResources().getQuantityString(R.plurals.schedule_day_cd, 1, UiUtils.formatWeekday(other), 1)), isDisplayed()), 5000);
    }

    @Test public void aTaskAddedInTheDailyViewStartsOnThatDay() {
        startMain();
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.mode_day), 10000);
        onView(withId(R.id.mode_day)).perform(click());
        onView(withId(R.id.period_next)).perform(click());
        onView(withId(R.id.fab)).perform(click());
        waitFor(withId(R.id.date), 8000);
        onView(withId(R.id.date)).check(matches(withText(UiUtils.formatDate(app, at(1, 0, 0)))));
    }

    // ---- Routine history ----

    @Test public void routineHistoryShowsDaysAndWeeks() throws Exception {
        put("careRoutines", "r", "title", "Breakfast", "petId", "p1", "petName", "Milo", "category", "FEEDING", "frequency", "DAILY", "hour", 7, "minute", 30, "active", false);
        for (int d : new int[]{0, 1, 14}) {
            put("taskCompletions", "c" + d, "routineId", "r", "petId", "p1", "petName", "Milo", "title", "Breakfast", "dueAt", at(-d, 7, 30), "completedAt", at(-d, 7, 40));
        }
        start(RoutineHistoryActivity.intent(app, "r", "Breakfast"));
        waitFor(withText(containsString("Completed 3 times")), 10000);
        onView(withText(R.string.stat_today)).check(matches(isDisplayed())); // newest first
        onView(withId(R.id.history_weekly)).perform(click());
        onView(allOf(withId(R.id.week_label), withText(R.string.history_this_week))).check(matches(isDisplayed()));
    }

    @Test public void routineHistoryWithoutRecordsSaysSo() {
        start(RoutineHistoryActivity.intent(app, "none", "Breakfast"));
        waitFor(withText(R.string.empty_history_title), 10000);
        onView(withId(R.id.history_mode)).check(matches(not(isDisplayed())));
    }

    // ---- Expenses ----

    @Test public void anExpenseIsCheckedSavedChangedAndDeleted() throws Exception {
        start(ExpensesActivity.intent(app, null));
        waitFor(withText(R.string.exp_empty_title), 10000);
        onView(withId(R.id.fab)).perform(click());
        waitFor(withId(R.id.amount), 8000);
        tap(R.id.save);
        waitFor(withText(R.string.error_title_required), 3000); // the form goes to the first error by itself
        onView(withText(R.string.error_amount_required)).perform(scrollTo()).check(matches(isDisplayed()));
        assertEquals(0, await(col("expenses").get()).size());

        onView(withId(R.id.title)).perform(scrollTo(), replaceText("Yearly check"));
        pickDropdown(R.id.currency, "USD");
        onView(withId(R.id.amount)).perform(scrollTo(), replaceText("0"));
        pickDropdown(R.id.category, "Veterinary");
        tap(R.id.save);
        onView(withText(R.string.error_amount_positive)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.amount)).perform(scrollTo(), replaceText("45.50"));
        onView(withId(R.id.provider)).perform(scrollTo(), replaceText("Happy Paws"));
        closeSoftKeyboard();
        tap(R.id.save);

        waitFor(allOf(withId(R.id.month_total), withText(containsString("45.50"))), 10000);
        DocumentSnapshot d = await(col("expenses").get()).getDocuments().get(0);
        assertEquals(4550L, (long) d.getLong("amountMinor"));
        assertEquals(Collections.singletonList("p1"), d.get("petIds"));
        assertEquals("Happy Paws", d.getString("provider"));

        onView(text(R.id.expense_title, "Yearly check")).perform(scrollTo(), click());
        waitFor(text(R.id.title, "Yearly check"), 8000);
        onView(withId(R.id.amount)).perform(scrollTo(), replaceText("60"));
        closeSoftKeyboard();
        tap(R.id.save);
        waitFor(withId(R.id.fab), 8000);
        onView(withId(R.id.month_total)).perform(scrollTo()); // the list is still scrolled down to the expense
        waitFor(allOf(withId(R.id.month_total), withText(containsString("60.00"))), 10000);

        onView(text(R.id.expense_title, "Yearly check")).perform(scrollTo(), click());
        waitFor(text(R.id.title, "Yearly check"), 8000);
        tap(R.id.delete);
        dialogButton(android.R.id.button1);
        waitFor(withText(app.getString(R.string.bin_moved_fmt, "Yearly check")), 8000);
        waitFor(withText(R.string.exp_empty_title), 8000);
        onView(withText(R.string.undo)).perform(click());
        waitFor(text(R.id.expense_title, "Yearly check"), 8000);
        onView(withId(R.id.month_total)).perform(scrollTo());
        waitFor(allOf(withId(R.id.month_total), withText(containsString("60.00"))), 8000);
    }

    @Test public void aSharedExpenseIsSplitOnThePetsPage() throws Exception {
        putPet("p2", "Biscuit", "Dog");
        putExpense("e1", "Big food bag", 5000, "FOOD", at(0, 0, 0), "p1", "p2", "Milo", "Biscuit");
        putExpense("e2", "Ball", 700, "TOYS", at(0, 0, 0), "p2", "Biscuit");
        start(ExpensesActivity.intent(app, null));
        waitFor(allOf(withId(R.id.month_total), withText(containsString("57.00"))), 10000);
        onView(text(R.id.bar_name, "Milo")).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.month_total), withText(containsString("25.00"))), 10000);
        onView(withText(containsString("Part of"))).perform(scrollTo()).check(matches(isDisplayed()));
        onView(text(R.id.expense_title, "Ball")).check(doesNotExist());
        pressBack();
        onView(text(R.id.bar_name, "Biscuit")).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.month_total), withText(containsString("32.00"))), 10000);
    }

    @Test public void thePetChipsChooseWhoseSpendingIsShown() throws Exception {
        putPet("p2", "Biscuit", "Dog");
        putExpense("e1", "Food", 5000, "FOOD", at(0, 0, 0), "p1", "Milo");
        putExpense("e2", "Ball", 700, "TOYS", at(0, 0, 0), "p2", "Biscuit");
        start(ExpensesActivity.intent(app, null));
        waitFor(allOf(withId(R.id.month_total), withText(containsString("57.00"))), 10000);
        onView(allOf(withText("Biscuit"), isDescendantOfA(withId(R.id.pet_chips)))).perform(click());
        waitFor(allOf(withId(R.id.month_total), withText(containsString("7.00")), not(withText(containsString("57.00")))), 5000);
        open.get(0).recreate();
        waitFor(allOf(withText("Biscuit"), isDescendantOfA(withId(R.id.pet_chips)), isChecked()), 10000);
        waitFor(allOf(withId(R.id.month_total), withText(containsString("7.00")), not(withText(containsString("57.00")))), 5000);
        onView(allOf(withText(R.string.filter_all_pets), isDescendantOfA(withId(R.id.pet_chips)))).perform(click());
        waitFor(allOf(withId(R.id.month_total), withText(containsString("57.00"))), 5000);
    }

    // ---- Home ----

    @Test public void homeOpensAPetAndTheProfile() {
        startMain();
        waitFor(text(R.id.home_pet_name, "Milo"), 10000);
        onView(text(R.id.home_pet_name, "Milo")).perform(scrollTo(), click());
        waitFor(withId(R.id.details), 10000);
        pressBack();
        waitFor(withId(R.id.profile_button), 10000);
        onView(withId(R.id.profile_button)).perform(scrollTo(), click());
        waitFor(withId(R.id.email), 8000);
    }

    @Test public void theCategoryDecidesTheExtraFieldsAndTheFormSurvivesATurn() throws Exception {
        putPet("p2", "Biscuit", "Dog");
        start(ExpenseEditActivity.intent(app, null, "p2"));
        waitFor(withId(R.id.amount), 8000);
        onView(withId(R.id.dosage_layout)).check(matches(not(isDisplayed())));
        pickDropdown(R.id.category, "Medication");
        onView(withId(R.id.dosage)).perform(scrollTo(), replaceText("One tablet a day"));
        open.get(0).recreate();
        waitFor(withId(R.id.amount), 8000);
        onView(withId(R.id.dosage)).perform(scrollTo()).check(matches(withText("One tablet a day")));
        onView(allOf(withText("Biscuit"), isDescendantOfA(withId(R.id.pet_chips)))).perform(scrollTo()).check(matches(isChecked()));
        onView(allOf(withText("Milo"), isDescendantOfA(withId(R.id.pet_chips)))).check(matches(isNotChecked()));
        closeSoftKeyboard();
        android.os.SystemClock.sleep(500);
        onView(withId(R.id.category)).perform(scrollTo());
        android.os.SystemClock.sleep(500);
        pickDropdown(R.id.category, "Food");
        onView(withId(R.id.dosage_layout)).check(matches(not(isDisplayed())));
    }

    // ---- Pet health ----

    private static Matcher<View> in(int section, int id) { return allOf(withId(id), isDescendantOfA(withId(section))); }

    @SuppressWarnings("unchecked")
    @Test public void allergyVaccinationAndToyAreAddedShownAndRemoved() throws Exception {
        start(PetEditActivity.intent(app, "p1"));
        waitFor(text(R.id.name, "Milo"), 10000);
        onView(in(R.id.allergies, R.id.health_header)).perform(scrollTo(), click());
        onView(in(R.id.allergies, R.id.health_add)).perform(scrollTo(), click());
        dialogButton(android.R.id.button1);
        onView(withText(R.string.health_name_required)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withId(R.id.health_name_field)).inRoot(isDialog()).perform(replaceText("Chicken"));
        dialogButton(android.R.id.button1);
        onView(in(R.id.allergies, R.id.health_name)).perform(scrollTo()).check(matches(withText("Chicken")));

        onView(in(R.id.vaccinations, R.id.health_header)).perform(scrollTo(), click());
        onView(in(R.id.vaccinations, R.id.health_add)).perform(scrollTo(), click());
        onView(withId(R.id.health_name_field)).inRoot(isDialog()).perform(replaceText("Rabies"));
        dialogButton(android.R.id.button1);
        onView(withText(R.string.health_given_required)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withId(R.id.health_date)).inRoot(isDialog()).perform(click());
        onView(withId(com.google.android.material.R.id.confirm_button)).perform(click()); // today
        dialogButton(android.R.id.button1);
        onView(in(R.id.vaccinations, R.id.health_text)).perform(scrollTo()).check(matches(withText(containsString(app.getString(R.string.health_no_next)))));

        onView(in(R.id.toys, R.id.health_header)).perform(scrollTo(), click());
        onView(in(R.id.toys, R.id.health_add)).perform(scrollTo(), click());
        onView(withId(R.id.health_name_field)).inRoot(isDialog()).perform(replaceText("Red ball"));
        dialogButton(android.R.id.button1);
        onView(in(R.id.toys, R.id.health_name)).perform(scrollTo()).check(matches(withText("Red ball")));
        tap(R.id.save);
        android.os.SystemClock.sleep(2500);
        DocumentSnapshot d = read("pets", "p1");
        assertEquals("Chicken", ((List<Map<String, Object>>) d.get("allergies")).get(0).get("name"));
        assertEquals(1, ((List<?>) d.get("vaccinations")).size());

        start(PetDetailActivity.intent(app, "p1"));
        waitFor(withId(R.id.details), 10000);
        android.os.SystemClock.sleep(1000);
        onView(in(R.id.allergies, R.id.health_count)).perform(scrollTo()).check(matches(withText("1 entry")));
        onView(in(R.id.allergies, R.id.health_header)).perform(click());
        onView(in(R.id.allergies, R.id.health_name)).perform(scrollTo()).check(matches(withText("Chicken")));
        onView(in(R.id.allergies, R.id.health_remove)).check(matches(not(isDisplayed()))); // only the form can change it

        start(PetEditActivity.intent(app, "p1"));
        waitFor(text(R.id.name, "Milo"), 10000);
        onView(in(R.id.toys, R.id.health_header)).perform(scrollTo(), click());
        onView(in(R.id.toys, R.id.health_remove)).perform(scrollTo(), click());
        onView(in(R.id.toys, R.id.health_count)).check(matches(withText(R.string.health_none)));
        tap(R.id.save);
        android.os.SystemClock.sleep(2500);
        assertEquals(Collections.emptyList(), read("pets", "p1").get("favouriteToys"));
        assertEquals("the rest is kept", 1, ((List<?>) read("pets", "p1").get("allergies")).size());
    }
}
