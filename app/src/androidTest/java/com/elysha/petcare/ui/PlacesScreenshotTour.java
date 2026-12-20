package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import android.util.Log;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.places.PlaceEditActivity;
import com.elysha.petcare.ui.places.PlacesActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Not an assertion test: walks the Places screens and logs "PLACESSHOT name" before pausing for a few seconds, so a
 * host script can take a real screenshot (adb screencap, which captures the GL map; View.draw cannot).
 * Run only on demand: -e class com.elysha.petcare.ui.PlacesScreenshotTour
 */
@RunWith(AndroidJUnit4.class)
public class PlacesScreenshotTour {
    @After public void tearDown() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        signOut();
    }

    private static void shot(String name) throws Exception {
        Thread.sleep(2500);                 // let tiles and animations settle
        Log.i("PLACESSHOT", name);
        Thread.sleep(3500);                 // the host grabs the screen in this window
    }

    private void addPlace(String name, String category, String phone, String notes) {
        onView(withId(R.id.add_place)).perform(click());
        waitFor(withId(R.id.name), 10000);
        typeInto(R.id.name, name);
        pickDropdown(R.id.category, category);
        onView(withId(R.id.phone)).perform(scrollTo(), replaceText(phone));
        onView(withId(R.id.notes)).perform(scrollTo(), replaceText(notes));
        closeSoftKeyboard();
        onView(withId(R.id.pick_on_map)).perform(scrollTo(), click());
        waitFor(withId(R.id.use_location), 15000);
        onView(withId(R.id.use_location)).perform(click());
        waitFor(withId(R.id.pick_on_map), 10000);
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(withId(R.id.search), 15000);
    }

    @Test public void tour() throws Exception {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO));   // the device may be in night mode
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Tour", uniqueEmail(), "Password123");
        waitFor(withId(R.id.nav_bar), 15000);
        addPet("Milo", "Cat");
        onView(withId(R.id.nav_dashboard)).perform(click());
        ActivityScenario<PlacesActivity> places = ActivityScenario.launch(PlacesActivity.class);
        waitFor(withId(R.id.search), 10000);
        shot("01-places-empty");
        if (!isTablet()) onView(withId(R.id.view_list)).perform(click());
        shot("02-places-list-empty");
        if (!isTablet()) onView(withId(R.id.view_map)).perform(click());

        addPlace("Happy Paws Vet", "Veterinary", "+95 9 123 456 789", "Ask for Dr Aye. Bring the vaccine card.");
        shot("03-places-map-one");
        if (!isTablet()) onView(withId(R.id.view_list)).perform(click());
        shot("04-places-list");
        if (!isTablet()) onView(withId(R.id.view_map)).perform(click());
        onView(withId(R.id.chip_DOG_PARK)).perform(scrollTo(), click());
        shot("05-places-filter-empty");
        onView(withId(R.id.chip_all)).perform(scrollTo(), click());

        // detail
        if (!isTablet()) onView(withId(R.id.view_list)).perform(click());
        onView(allOf(withId(R.id.name), withText("Happy Paws Vet"), isDisplayed())).perform(click());
        if (isTablet()) {
            shot("06-places-selected-preview");
            onView(allOf(withId(R.id.card), isDescendantOfA(withId(R.id.preview_container)), isDisplayed())).perform(click());
        }
        waitFor(withId(R.id.action_edit), 10000);
        shot("07-place-details");
        onView(withId(R.id.action_edit)).perform(click());
        waitFor(withId(R.id.name), 10000);
        shot("08-place-edit");
        androidx.test.espresso.Espresso.pressBack();
        androidx.test.espresso.Espresso.pressBack();
        waitFor(withId(R.id.search), 10000);

        // add form + picker + location permission dialogs
        if (!isTablet()) onView(withId(R.id.view_map)).perform(click());
        onView(withId(R.id.add_place)).perform(click());
        waitFor(withId(R.id.name), 10000);
        shot("09-add-place-empty");
        onView(withId(R.id.save)).perform(scrollTo(), click());
        shot("10-add-place-validation");
        PetCareApp.container(ApplicationProvider.getApplicationContext()).prefs.setLocationPermissionAsked(false);
        onView(withId(R.id.use_my_location)).perform(scrollTo(), click());
        shot("11-location-explanation");
        onView(withText(R.string.location_choose_on_map)).inRoot(isDialog()).perform(click());
        waitFor(withId(R.id.use_location), 15000);
        shot("12-select-location-on-map");
        androidx.test.espresso.Espresso.pressBack();
        waitFor(withId(R.id.use_my_location), 10000);
        PetCareApp.container(ApplicationProvider.getApplicationContext()).prefs.setLocationPermissionAsked(true);
        onView(withId(R.id.use_my_location)).perform(scrollTo(), click());
        shot("13-location-denied");
        onView(withText(R.string.location_choose_on_map)).inRoot(isDialog()).perform(click());
        waitFor(withId(R.id.use_location), 15000);

        // appointment form with a place
        ActivityScenario.launch(com.elysha.petcare.ui.tasks.TaskEditActivity.intent(ApplicationProvider.getApplicationContext(), null, null));
        waitFor(withId(R.id.title), 10000);
        typeInto(R.id.title, "Vaccination");
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, "Milo");
        closeSoftKeyboard();
        onView(withId(R.id.place)).perform(scrollTo(), click());
        shot("14-appointment-place-dropdown");
    }

    @Test public void darkTour() throws Exception {
        signOut();
        ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Elysha Dark", uniqueEmail(), "Password123");
        waitFor(withId(R.id.nav_bar), 15000);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES));
        ActivityScenario.launch(PlacesActivity.class);
        waitFor(withId(R.id.search), 10000);
        addPlace("Bark Park", "Dog Parks", "", "Off-leash area");
        shot("20-places-dark");
    }
}
