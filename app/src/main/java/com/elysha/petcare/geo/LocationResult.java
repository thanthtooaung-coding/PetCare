package com.elysha.petcare.geo;

/** Outcome of one "where am I" request. */
public final class LocationResult {
    public enum Status { OK, NO_PERMISSION, SERVICES_OFF, TIMEOUT, UNAVAILABLE, ERROR }

    public final Status status;
    public final double latitude;
    public final double longitude;
    public final float accuracyMeters;
    /** True when only the approximate location permission is held. */
    public final boolean approximate;

    private LocationResult(Status status, double lat, double lng, float acc, boolean approximate) {
        this.status = status;
        this.latitude = lat;
        this.longitude = lng;
        this.accuracyMeters = acc;
        this.approximate = approximate;
    }

    public static LocationResult ok(double lat, double lng, float acc, boolean approximate) {
        return new LocationResult(Status.OK, lat, lng, acc, approximate);
    }

    public static LocationResult failure(Status status) {
        return new LocationResult(status, 0, 0, 0, false);
    }

    public boolean isOk() { return status == Status.OK; }
}
