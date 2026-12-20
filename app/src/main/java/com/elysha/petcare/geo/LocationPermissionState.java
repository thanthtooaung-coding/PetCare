package com.elysha.petcare.geo;

/** Where the location permission stands. Computed by a pure function so every case can be unit-tested. */
public enum LocationPermissionState {
    NOT_REQUESTED, GRANTED_PRECISE, GRANTED_APPROXIMATE, DENIED, PERMANENTLY_DENIED;

    /**
     * @param fine               ACCESS_FINE_LOCATION granted
     * @param coarse             ACCESS_COARSE_LOCATION granted
     * @param askedBefore        the system prompt was shown at least once
     * @param canShowRationale   shouldShowRequestPermissionRationale (true after a first refusal)
     */
    public static LocationPermissionState of(boolean fine, boolean coarse, boolean askedBefore, boolean canShowRationale) {
        if (fine) return GRANTED_PRECISE;
        if (coarse) return GRANTED_APPROXIMATE;
        if (!askedBefore) return NOT_REQUESTED;
        return canShowRationale ? DENIED : PERMANENTLY_DENIED;
    }

    public boolean isGranted() {
        return this == GRANTED_PRECISE || this == GRANTED_APPROXIMATE;
    }
}
