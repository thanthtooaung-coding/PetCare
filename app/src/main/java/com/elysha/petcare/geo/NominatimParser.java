package com.elysha.petcare.geo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Maps Nominatim "jsonv2" responses to {@link GeoResult}. Separate from the HTTP code so it can be unit-tested. */
public final class NominatimParser {
    private NominatimParser() {
    }

    public static List<GeoResult> parseSearch(String json) throws JSONException {
        List<GeoResult> out = new ArrayList<>();
        JSONArray arr = new JSONArray(json);
        for (int i = 0; i < arr.length(); i++) {
            GeoResult r = fromObject(arr.getJSONObject(i));
            if (r != null) out.add(r);
        }
        return out;
    }

    /** Returns null for the {"error": "Unable to geocode"} reply. */
    public static GeoResult parseReverse(String json) throws JSONException {
        JSONObject o = new JSONObject(json);
        if (o.has("error")) return null;
        return fromObject(o);
    }

    private static GeoResult fromObject(JSONObject o) {
        String name = o.optString("display_name", "").trim();
        double lat;
        double lng;
        try {
            // Nominatim sends coordinates as strings.
            lat = Double.parseDouble(o.optString("lat", ""));
            lng = Double.parseDouble(o.optString("lon", ""));
        } catch (NumberFormatException e) {
            return null;
        }
        if (name.isEmpty() || Double.isNaN(lat) || Double.isNaN(lng) || Math.abs(lat) > 90 || Math.abs(lng) > 180) return null;
        return new GeoResult(name, lat, lng);
    }
}
