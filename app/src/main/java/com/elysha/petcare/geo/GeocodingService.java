package com.elysha.petcare.geo;

import java.io.IOException;
import java.util.List;

/**
 * Address search and reverse geocoding. Blocking: call from a background thread. Activities never talk to a
 * provider directly, so Nominatim can be replaced by another implementation in AppContainer.
 */
public interface GeocodingService {
    /** Up to a handful of matches for free text; empty list when nothing matches. */
    List<GeoResult> search(String query) throws IOException;

    /** The address of a coordinate, or null when the provider has none. */
    GeoResult reverse(double latitude, double longitude) throws IOException;
}
