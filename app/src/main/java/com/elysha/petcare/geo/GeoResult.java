package com.elysha.petcare.geo;

/** One geocoding result: a display address and a coordinate. */
public final class GeoResult {
    public final String displayName;
    public final double latitude;
    public final double longitude;

    public GeoResult(String displayName, double latitude, double longitude) {
        this.displayName = displayName;
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
