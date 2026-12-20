package com.elysha.petcare.map;

import com.elysha.petcare.BuildConfig;

import org.maplibre.android.maps.Style;

import java.util.Locale;

/**
 * The only place that decides where map tiles come from. Configure it in maps.properties (see
 * MAP-PROVIDER-CONFIGURATION.md); the Places screens just ask for a style.
 */
public final class MapStyleProvider {
    private MapStyleProvider() {
    }

    /** Raster style for one XYZ tile URL (OpenStreetMap standard tiles by default). */
    public static String rasterStyleJson(String tileUrl, String attribution) {
        return String.format(Locale.US,
                "{\"version\":8,\"name\":\"PetCare raster\",\"sources\":{\"base\":{\"type\":\"raster\",\"tiles\":[\"%s\"],"
                        + "\"tileSize\":256,\"maxzoom\":19,\"attribution\":\"%s\"}},"
                        + "\"layers\":[{\"id\":\"base\",\"type\":\"raster\",\"source\":\"base\"}]}",
                escape(tileUrl), escape(attribution));
    }

    public static boolean usesStyleUrl() {
        return !BuildConfig.MAP_STYLE_URL.trim().isEmpty();
    }

    public static Style.Builder styleBuilder() {
        if (usesStyleUrl()) return new Style.Builder().fromUri(BuildConfig.MAP_STYLE_URL.trim());
        return new Style.Builder().fromJson(rasterStyleJson(BuildConfig.MAP_TILE_URL, BuildConfig.MAP_ATTRIBUTION));
    }

    /** Text that must stay visible on every map (OpenStreetMap licence). */
    public static String attributionText() {
        return BuildConfig.MAP_ATTRIBUTION;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
