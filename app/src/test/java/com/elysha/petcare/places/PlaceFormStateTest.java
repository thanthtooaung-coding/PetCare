package com.elysha.petcare.places;

import static org.junit.Assert.*;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Place;

import org.junit.Test;

import java.util.Arrays;

public class PlaceFormStateTest {
    private static PlaceFormState valid() {
        PlaceFormState s = new PlaceFormState();
        s.name = "  Happy Paws ";
        s.category = "VETERINARY";
        s.latitude = 16.84;
        s.longitude = 96.17;
        return s;
    }

    @Test public void emptyFormReportsEveryRequiredField() {
        PlaceFormState.Errors e = new PlaceFormState().validate();
        assertEquals(R.string.error_place_name_required, e.name);
        assertEquals(R.string.error_place_category_required, e.category);
        assertEquals(R.string.error_place_location_required, e.location);
        assertTrue(e.any());
    }

    @Test public void manualPlaceWithoutLocationPermissionIsValid() {
        // Only name, category and a coordinate (from search or the map picker) are required.
        assertFalse(valid().validate().any());
    }

    @Test public void applyToTrimsAndTurnsBlankOptionalsIntoNull() {
        PlaceFormState s = valid();
        s.address = "   ";
        s.phone = "";
        s.notes = " note ";
        s.petIds.addAll(Arrays.asList("p1", "p2"));
        s.favorite = true;
        Place p = s.applyTo(new Place());
        assertEquals("Happy Paws", p.getName());
        assertNull(p.getAddress());
        assertNull(p.getPhone());
        assertEquals("note", p.getNotes());
        assertEquals(Arrays.asList("p1", "p2"), p.getAssociatedPetIds());
        assertTrue(p.isFavorite());
        assertEquals(16.84, p.getLatitude(), 0.0);
    }

    @Test public void roundTripKeepsEveryField() {
        Place p = valid().applyTo(new Place());
        p.setAddress("1 Main St");
        p.setPhone("+95 9 123 456");
        PlaceFormState back = PlaceFormState.from(p);
        assertEquals("Happy Paws", back.name);
        assertEquals("1 Main St", back.address);
        assertEquals("VETERINARY", back.category);
        assertFalse(back.differsFrom(p));
    }

    @Test public void cancelDetectionComparesAgainstTheOriginal() {
        Place original = valid().applyTo(new Place());
        PlaceFormState edit = PlaceFormState.from(original);
        assertFalse(edit.differsFrom(original));
        edit.name = "Other";
        assertTrue(edit.differsFrom(original));
        edit.name = "Happy Paws";
        edit.petIds.add("p9");
        assertTrue(edit.differsFrom(original));
    }

    @Test public void blankNewFormHasNothingToDiscard() {
        assertTrue(new PlaceFormState().isBlank());
        assertFalse(new PlaceFormState().differsFrom(null));
        PlaceFormState s = new PlaceFormState();
        s.notes = "x";
        assertTrue(s.differsFrom(null));
    }
}
