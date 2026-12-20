package com.elysha.petcare.places;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.PlaceCategory;

/** Pure validation for the Add/Edit Place form and for coordinates. No Android classes, so it is unit-tested on the JVM. */
public final class PlaceValidator {
    public static final int NAME_MAX = 80;
    public static final int ADDRESS_MAX = 300;
    public static final int NOTES_MAX = 1000;
    public static final int PHONE_MAX = 30;

    private PlaceValidator() {
    }

    public static boolean isValidLatitude(Double lat) {
        return lat != null && !lat.isNaN() && !lat.isInfinite() && lat >= -90.0 && lat <= 90.0;
    }

    public static boolean isValidLongitude(Double lng) {
        return lng != null && !lng.isNaN() && !lng.isInfinite() && lng >= -180.0 && lng <= 180.0;
    }

    public static boolean isValidCoordinate(Double lat, Double lng) {
        return isValidLatitude(lat) && isValidLongitude(lng);
    }

    /** Returns a string resource id describing the problem, or 0 when the name is fine. */
    public static int nameError(String name) {
        if (name == null || name.trim().isEmpty()) return R.string.error_place_name_required;
        if (name.trim().length() > NAME_MAX) return R.string.error_place_name_long;
        return 0;
    }

    public static int categoryError(String category) {
        return PlaceCategory.isValid(category) ? 0 : R.string.error_place_category_required;
    }

    public static int locationError(Double lat, Double lng) {
        return isValidCoordinate(lat, lng) ? 0 : R.string.error_place_location_required;
    }

    /** Phone is optional; digits, spaces and + - ( ) . are accepted, with 5 to 20 digits. */
    public static int phoneError(String phone) {
        if (phone == null || phone.trim().isEmpty()) return 0;
        String p = phone.trim();
        if (p.length() > PHONE_MAX) return R.string.error_place_phone_invalid;
        int digits = 0;
        for (int i = 0; i < p.length(); i++) {
            char c = p.charAt(i);
            if (c >= '0' && c <= '9') digits++;
            else if (c != '+' && c != '-' && c != '(' && c != ')' && c != '.' && c != ' ') return R.string.error_place_phone_invalid;
        }
        return digits >= 5 && digits <= 20 ? 0 : R.string.error_place_phone_invalid;
    }

    /** True when the number can be dialled (non-blank and valid). */
    public static boolean canCall(String phone) {
        return phone != null && !phone.trim().isEmpty() && phoneError(phone) == 0;
    }
}
