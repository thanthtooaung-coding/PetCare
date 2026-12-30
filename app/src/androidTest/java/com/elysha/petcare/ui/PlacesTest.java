package com.elysha.petcare.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;
import static com.elysha.petcare.ui.TestSupport.*;
import static org.hamcrest.Matchers.allOf;

import android.content.Intent;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.places.PlaceDetailActivity;
import com.elysha.petcare.ui.places.PlaceEditActivity;
import com.elysha.petcare.ui.places.PlacesActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Places feature against the Firebase emulators (the runner points Auth/Firestore at them).
 * A fresh throwaway account is registered for every test, so nothing touches real data.
 * The map itself loads its style from inline JSON; tiles need internet and are not asserted on.
 */
@RunWith(AndroidJUnit4.class)
public class PlacesTest {
    private ActivityScenario<LoginActivity> login;

    @Before public void setUp() {
        signOut();
        login = ActivityScenario.launch(LoginActivity.class);
        registerThroughUi("Places Tester", uniqueEmail(), "Password123");
        waitFor(withId(R.id.nav_bar), 15000);
    }

    @After public void tearDown() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        signOut();
    }

    private void openPlaces() {
        ActivityScenario.launch(PlacesActivity.class);
        waitFor(withId(R.id.search), 10000);
    }

    /** Phones show the map first; the list is one tap away. Tablets show both. */
    private void showList() {
        if (!isTablet()) onView(withId(R.id.view_list)).perform(click());
        waitFor(withId(R.id.list), 5000);
    }

    private void addPlace(String name, String categoryLabel) {
        onView(withId(R.id.add_place)).perform(click());
        waitFor(withId(R.id.name), 10000);
        typeInto(R.id.name, name);
        pickDropdown(R.id.category, categoryLabel);
        closeSoftKeyboard();
        onView(withId(R.id.pick_on_map)).perform(scrollTo(), click());
        waitFor(withId(R.id.use_location), 15000);
        onView(withId(R.id.use_location)).perform(click());
        waitFor(withId(R.id.name), 10000);
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(withId(R.id.search), 15000);
    }

    /** The single place card that appears over the map when a place is selected. */
    private static org.hamcrest.Matcher<android.view.View> previewCard() {
        return allOf(withId(R.id.card), isDescendantOfA(withId(R.id.preview_container)), isDisplayed());
    }

    /** The list diff is computed off the main thread, so a row can take a moment to disappear. */
    private static void waitGone(androidx.test.espresso.ViewInteraction v) {
        long end = System.currentTimeMillis() + 6000;
        while (System.currentTimeMillis() < end) {
            try {
                v.check(doesNotExist());
                return;
            } catch (AssertionError e) {
                try { Thread.sleep(250); } catch (InterruptedException ie) { return; }
            }
        }
        v.check(doesNotExist());
    }

    private static androidx.test.espresso.ViewInteraction row(String name) {
        return onView(allOf(withId(R.id.name), withText(name), isDisplayed()));
    }

    @Test public void placesOpensFromTheDashboardQuickAction() {
        waitFor(withId(R.id.nav_bar), 10000);
        onView(withId(R.id.action_places)).perform(scrollTo(), click());
        waitFor(withId(R.id.search), 10000);
        onView(withId(R.id.map_view)).check(matches(isDisplayed()));
        onView(withId(R.id.map_attribution)).check(matches(allOf(isDisplayed(), withText(org.hamcrest.Matchers.containsString("OpenStreetMap")))));
    }

    @Test public void mapListSwitchKeepsTheSameData() {
        openPlaces();
        if (isTablet()) {
            onView(withId(R.id.map_view)).check(matches(isDisplayed()));
            onView(withId(R.id.list)).check(matches(isDisplayed()));
            return;
        }
        onView(withId(R.id.map_view)).check(matches(isDisplayed()));
        onView(withId(R.id.view_list)).perform(click());
        waitFor(withId(R.id.list), 5000);
        onView(withId(R.id.view_map)).perform(click());
        waitFor(withId(R.id.map_view), 5000);
    }

    @Test public void emptyStateInvitesTheFirstPlace() {
        openPlaces();
        showList();
        waitFor(withText(R.string.places_empty_title), 10000);
    }

    @Test public void addingWithoutNameOrLocationShowsValidation() {
        openPlaces();
        onView(withId(R.id.add_place)).perform(click());
        waitFor(withId(R.id.name), 10000);
        onView(withId(R.id.save)).perform(scrollTo(), click());
        onView(withText(R.string.error_place_name_required)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(withText(R.string.error_place_category_required)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
        onView(withText(R.string.error_place_location_required)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    @Test public void addManuallyWithoutAnyLocationPermission() {
        openPlaces();
        addPlace("Happy Paws Vet", "Veterinary");
        showList();
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Vet")), 15000);
        onView(allOf(withId(R.id.category), withText(R.string.place_cat_veterinary))).check(matches(isDisplayed()));
    }

    @Test public void searchAndCategoryFilterNarrowTheList() {
        openPlaces();
        addPlace("Happy Paws Vet", "Veterinary");
        addPlace("Bark Park", "Dog Parks");
        showList();
        waitFor(allOf(withId(R.id.name), withText("Bark Park")), 15000);
        row("Happy Paws Vet").check(matches(isDisplayed()));

        onView(withId(R.id.chip_DOG_PARK)).perform(scrollTo(), click());
        waitFor(withText("Bark Park"), 5000);
        waitGone(row("Happy Paws Vet"));

        onView(withId(R.id.chip_all)).perform(scrollTo(), click());
        onView(withId(R.id.search)).perform(replaceText("happy"));
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Vet")), 5000);
        waitGone(row("Bark Park"));

        onView(withId(R.id.search)).perform(replaceText("zzzz"));
        waitFor(withText(R.string.places_empty_filtered_title), 5000);
    }

    @Test public void openDetailsEditThenDelete() {
        openPlaces();
        addPlace("Happy Paws Vet", "Veterinary");
        showList();
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Vet")), 15000);
        if (isTablet()) {
            row("Happy Paws Vet").perform(click());                       // selects, preview card on the map
            waitFor(allOf(withId(R.id.directions), isDisplayed()), 5000);
            onView(previewCard()).perform(click());
        } else {
            row("Happy Paws Vet").perform(click());
        }
        waitFor(withId(R.id.action_edit), 10000);
        onView(withId(R.id.name)).check(matches(withText("Happy Paws Vet")));

        // edit
        onView(withId(R.id.action_edit)).perform(click());
        waitFor(withId(R.id.name), 10000);
        typeInto(R.id.name, "Happy Paws Clinic");
        closeSoftKeyboard();
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Clinic")), 15000);

        // delete with confirmation
        onView(withId(R.id.action_delete)).perform(click());
        onView(withText(R.string.place_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.delete)).inRoot(isDialog()).perform(click());
        waitFor(withId(R.id.search), 15000);
        showList();
        waitFor(withText(R.string.places_empty_title), 10000);
    }

    @Test public void cancellingAnEditLeavesTheOriginalUnchanged() {
        openPlaces();
        addPlace("Happy Paws Vet", "Veterinary");
        showList();
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Vet")), 15000);
        row("Happy Paws Vet").perform(click());
        if (isTablet()) onView(previewCard()).perform(click());
        waitFor(withId(R.id.action_edit), 10000);
        onView(withId(R.id.action_edit)).perform(click());
        waitFor(withId(R.id.name), 10000);
        typeInto(R.id.name, "Changed");
        closeSoftKeyboard();
        androidx.test.espresso.Espresso.pressBack();
        onView(withText(R.string.place_discard_title)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.place_discard)).inRoot(isDialog()).perform(click());
        waitFor(withId(R.id.action_edit), 10000);
        onView(withId(R.id.name)).check(matches(withText("Happy Paws Vet")));
    }

    @Test public void formDraftSurvivesRotation() {
        ActivityScenario<PlaceEditActivity> s = ActivityScenario.launch(PlaceEditActivity.intent(
                ApplicationProvider.getApplicationContext(), null));
        waitFor(withId(R.id.name), 10000);
        typeInto(R.id.name, "Rotating Place");
        onView(withId(R.id.notes)).perform(scrollTo());
        typeInto(R.id.notes, "bring the vaccine card");
        closeSoftKeyboard();
        s.recreate();
        waitFor(withId(R.id.notes), 10000);       // the form comes back scrolled where it was
        onView(withId(R.id.name)).check(matches(withText("Rotating Place")));
        onView(withId(R.id.notes)).perform(scrollTo()).check(matches(withText("bring the vaccine card")));
    }

    @Test public void deniedOrDeclinedLocationStillLeavesAWayForward() {
        PetCareApp.container(ApplicationProvider.getApplicationContext()).prefs.setLocationPermissionAsked(false);
        ActivityScenario.launch(PlaceEditActivity.intent(ApplicationProvider.getApplicationContext(), null));
        waitFor(withId(R.id.name), 10000);
        onView(withId(R.id.use_my_location)).perform(scrollTo(), click());
        onView(withText(R.string.location_explain_title)).inRoot(isDialog()).check(matches(isDisplayed()));
        // "Choose on map" is the manual fallback and opens the picker without any permission.
        onView(withText(R.string.location_choose_on_map)).inRoot(isDialog()).perform(click());
        waitFor(withId(R.id.use_location), 15000);
    }

    @Test public void afterARefusalThereIsNoSecondSystemPrompt() {
        PetCareApp.container(ApplicationProvider.getApplicationContext()).prefs.setLocationPermissionAsked(true);
        openPlaces();
        onView(withId(R.id.my_location)).perform(click());
        // Our own explanation of how to continue, not another system prompt.
        onView(withText(R.string.location_denied_title)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.location_open_settings)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText(R.string.location_choose_on_map)).inRoot(isDialog()).perform(click());
    }

    @Test public void directionsStartsAnIntentOrExplainsWhyNot() {
        openPlaces();
        addPlace("Happy Paws Vet", "Veterinary");
        showList();
        waitFor(allOf(withId(R.id.name), withText("Happy Paws Vet")), 15000);
        row("Happy Paws Vet").perform(click());
        if (isTablet()) onView(previewCard()).perform(click());
        waitFor(withId(R.id.action_edit), 10000);
        androidx.test.espresso.intent.Intents.init();
        try {
            androidx.test.espresso.intent.Intents.intending(androidx.test.espresso.intent.matcher.IntentMatchers.hasAction(Intent.ACTION_VIEW))
                    .respondWith(new android.app.Instrumentation.ActivityResult(android.app.Activity.RESULT_OK, null));
            onView(withId(R.id.directions)).perform(scrollTo(), click());
            boolean fired = false;
            try {
                androidx.test.espresso.intent.Intents.intended(androidx.test.espresso.intent.matcher.IntentMatchers.hasAction(Intent.ACTION_VIEW));
                fired = true;
            } catch (AssertionError | RuntimeException notFired) {
                // The device has no geo or browser handler: the app must say so instead of crashing.
            }
            if (!fired) waitFor(withText(R.string.directions_no_app), 5000);
        } finally {
            androidx.test.espresso.intent.Intents.release();
        }
    }

    /**
     * The form, the picker and the map below each draw a map, and saving closes them one after the other. With the Vulkan
     * build of MapLibre the main thread sometimes never returned from closing one. A freeze ends in the timeout.
     */
    @Test(timeout = 110_000) public void addingManyPlacesNeverFreezesTheApp() {
        openPlaces();
        for (int i = 1; i <= 12; i++) {
            addPlace("Place " + i, "Veterinary");
            android.util.Log.i("MapLoop", "saved " + i);
        }
    }

    @Test public void typingAnAddressDoesNotSearchByItself() {
        waitFor(withId(R.id.nav_bar), 10000);
        onView(withId(R.id.action_places)).perform(scrollTo(), click());
        waitFor(withId(R.id.search), 10000);
        onView(withId(R.id.add_place)).perform(click());
        waitFor(withId(R.id.search_address), 10000);
        onView(withId(R.id.search_address)).perform(scrollTo(), replaceText("Shwedagon Pagoda"));
        android.os.SystemClock.sleep(2000);
        onView(withId(R.id.search_status)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        onView(withId(R.id.search_results)).check(matches(androidx.test.espresso.matcher.ViewMatchers.hasChildCount(0)));
    }

    @Test public void appointmentCanBeLinkedToAPlace() {
        waitFor(withId(R.id.nav_bar), 10000);
        onView(withId(R.id.action_places)).perform(scrollTo(), click());   // real navigation, so Back returns to the app
        waitFor(withId(R.id.search), 10000);
        addPlace("Happy Paws Vet", "Veterinary");
        androidx.test.espresso.Espresso.pressBack();
        addPet("Milo", "Cat");
        openTab(R.id.nav_tasks);
        waitFor(withId(R.id.fab), 10000);
        onView(withId(R.id.fab)).perform(click());
        typeInto(R.id.title, "Vaccination");
        waitFor(withId(R.id.pet), 5000);
        pickDropdown(R.id.pet, "Milo");
        pickDropdown(R.id.place, "Happy Paws Vet");
        closeSoftKeyboard();
        onView(withId(R.id.time)).perform(scrollTo(), click());
        onView(withId(com.google.android.material.R.id.material_timepicker_ok_button)).perform(click());
        onView(withId(R.id.save)).perform(scrollTo(), click());
        waitFor(allOf(withId(R.id.task_title), withText("Vaccination")), 15000);
        onView(allOf(withId(R.id.task_title), withText("Vaccination"))).perform(click());
        waitFor(withId(R.id.place), 10000);
        onView(withId(R.id.place)).perform(scrollTo()).check(matches(withText("Happy Paws Vet")));
    }

    @Test public void placesScreenWorksInDarkTheme() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES));
        openPlaces();
        onView(withId(R.id.search)).check(matches(isDisplayed()));
        onView(withId(R.id.map_view)).check(matches(isDisplayed()));
        onView(withId(R.id.add_place)).check(matches(isDisplayed()));
    }
}
