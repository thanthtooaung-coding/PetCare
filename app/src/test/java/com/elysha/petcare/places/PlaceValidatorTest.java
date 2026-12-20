package com.elysha.petcare.places;

import static org.junit.Assert.*;

import com.elysha.petcare.R;

import org.junit.Test;

public class PlaceValidatorTest {
    @Test public void latitudeAndLongitudeBoundsAreInclusive() {
        assertTrue(PlaceValidator.isValidCoordinate(90.0, 180.0));
        assertTrue(PlaceValidator.isValidCoordinate(-90.0, -180.0));
        assertTrue(PlaceValidator.isValidCoordinate(0.0, 0.0));
        assertFalse(PlaceValidator.isValidCoordinate(90.0001, 0.0));
        assertFalse(PlaceValidator.isValidCoordinate(0.0, -180.0001));
    }

    @Test public void missingNanAndInfiniteCoordinatesAreRejected() {
        assertFalse(PlaceValidator.isValidCoordinate(null, 10.0));
        assertFalse(PlaceValidator.isValidCoordinate(10.0, null));
        assertFalse(PlaceValidator.isValidCoordinate(Double.NaN, 10.0));
        assertFalse(PlaceValidator.isValidCoordinate(10.0, Double.POSITIVE_INFINITY));
    }

    @Test public void nameIsRequiredAndLimited() {
        assertEquals(R.string.error_place_name_required, PlaceValidator.nameError(null));
        assertEquals(R.string.error_place_name_required, PlaceValidator.nameError("   "));
        assertEquals(0, PlaceValidator.nameError("Happy Paws"));
        assertEquals(0, PlaceValidator.nameError(new String(new char[80]).replace('\0', 'a')));
        assertEquals(R.string.error_place_name_long, PlaceValidator.nameError(new String(new char[81]).replace('\0', 'a')));
    }

    @Test public void categoryMustBeOneOfTheKnownValues() {
        assertEquals(0, PlaceValidator.categoryError("VETERINARY"));
        assertEquals(0, PlaceValidator.categoryError("OTHER"));
        assertEquals(R.string.error_place_category_required, PlaceValidator.categoryError(null));
        assertEquals(R.string.error_place_category_required, PlaceValidator.categoryError("CASINO"));
    }

    @Test public void locationIsRequired() {
        assertEquals(R.string.error_place_location_required, PlaceValidator.locationError(null, null));
        assertEquals(R.string.error_place_location_required, PlaceValidator.locationError(100.0, 10.0));
        assertEquals(0, PlaceValidator.locationError(16.84, 96.17));
    }

    @Test public void phoneIsOptionalButValidatedWhenGiven() {
        assertEquals(0, PlaceValidator.phoneError(null));
        assertEquals(0, PlaceValidator.phoneError(""));
        assertEquals(0, PlaceValidator.phoneError("+95 (9) 123-456"));
        assertEquals(R.string.error_place_phone_invalid, PlaceValidator.phoneError("call me"));
        assertEquals(R.string.error_place_phone_invalid, PlaceValidator.phoneError("123"));
        assertEquals(R.string.error_place_phone_invalid, PlaceValidator.phoneError("1234567890123456789012"));
    }

    @Test public void onlyValidNumbersCanBeCalled() {
        assertTrue(PlaceValidator.canCall("+95 9 123 456"));
        assertFalse(PlaceValidator.canCall(""));
        assertFalse(PlaceValidator.canCall(null));
        assertFalse(PlaceValidator.canCall("abc"));
    }
}
