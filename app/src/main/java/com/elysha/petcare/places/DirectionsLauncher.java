package com.elysha.petcare.places;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.elysha.petcare.data.model.Place;

import java.util.Locale;

/** Opens an installed navigation app for a saved place. PetCare itself does not route or navigate. */
public final class DirectionsLauncher {
    public enum Result { OPENED_NAVIGATION_APP, OPENED_BROWSER, NO_APP, INVALID_LOCATION }

    private DirectionsLauncher() {
    }

    /** geo: URI with a label, understood by every maps/navigation app. Returns null for an invalid coordinate. */
    public static Uri geoUri(double lat, double lng, String label) {
        if (!PlaceValidator.isValidCoordinate(lat, lng)) return null;
        String name = label == null || label.trim().isEmpty() ? "Place" : label.trim();
        return Uri.parse(String.format(Locale.US, "geo:%.6f,%.6f?q=%.6f,%.6f(%s)", lat, lng, lat, lng, Uri.encode(name)));
    }

    /** Web fallback that opens in a browser (OpenStreetMap directions, no key needed). */
    public static Uri webUri(double lat, double lng) {
        if (!PlaceValidator.isValidCoordinate(lat, lng)) return null;
        return Uri.parse(String.format(Locale.US, "https://www.openstreetmap.org/directions?route=%%3B%.6f%%2C%.6f", lat, lng));
    }

    public static Result open(Context context, Place place) {
        if (place == null) return Result.INVALID_LOCATION;
        Uri geo = geoUri(place.getLatitude(), place.getLongitude(), place.getName());
        if (geo == null) return Result.INVALID_LOCATION;
        if (start(context, new Intent(Intent.ACTION_VIEW, geo))) return Result.OPENED_NAVIGATION_APP;
        Uri web = webUri(place.getLatitude(), place.getLongitude());
        if (web != null && start(context, new Intent(Intent.ACTION_VIEW, web))) return Result.OPENED_BROWSER;
        return Result.NO_APP;
    }

    private static boolean start(Context context, Intent intent) {
        if (intent.resolveActivity(context.getPackageManager()) == null) return false;
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            return false;
        }
    }

    /** Opens the dialler with the number filled in; the user presses call. */
    public static boolean dial(Context context, String phone) {
        if (!PlaceValidator.canCall(phone)) return false;
        return start(context, new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(phone.trim()))));
    }
}
