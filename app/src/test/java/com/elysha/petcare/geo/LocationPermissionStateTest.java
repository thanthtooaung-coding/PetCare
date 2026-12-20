package com.elysha.petcare.geo;

import static com.elysha.petcare.geo.LocationPermissionState.*;
import static org.junit.Assert.*;

import org.junit.Test;

public class LocationPermissionStateTest {
    @Test public void neverAskedMeansExplainFirst() {
        assertEquals(NOT_REQUESTED, of(false, false, false, false));
    }

    @Test public void preciseWinsOverApproximate() {
        assertEquals(GRANTED_PRECISE, of(true, true, true, false));
        assertEquals(GRANTED_PRECISE, of(true, false, true, false));
    }

    @Test public void approximateOnlyIsStillGranted() {
        LocationPermissionState s = of(false, true, true, false);
        assertEquals(GRANTED_APPROXIMATE, s);
        assertTrue(s.isGranted());
    }

    @Test public void refusedOnceCanStillBeExplainedAgain() {
        assertEquals(DENIED, of(false, false, true, true));
        assertFalse(DENIED.isGranted());
    }

    @Test public void refusedWithoutRationaleIsPermanent() {
        assertEquals(PERMANENTLY_DENIED, of(false, false, true, false));
    }
}
