package com.elysha.petcare.map;

import android.content.Context;
import android.graphics.PointF;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;

import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.Style;
import org.maplibre.android.style.expressions.Expression;
import org.maplibre.android.style.layers.CircleLayer;
import org.maplibre.android.style.layers.PropertyFactory;
import org.maplibre.android.style.layers.SymbolLayer;
import org.maplibre.android.style.sources.GeoJsonSource;
import org.maplibre.geojson.Feature;
import org.maplibre.geojson.FeatureCollection;
import org.maplibre.geojson.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * Owns one MapView: lifecycle forwarding, the base style, category pins, the selected pin, the "you are here" dot,
 * camera moves and tap handling. Everything requested before the style has loaded is remembered and applied when it
 * is ready, so callers never need to wait.
 */
public class PlaceMapController implements DefaultLifecycleObserver {
    public interface Listener {
        void onMapReady();

        void onPlaceClicked(String placeId);

        void onMapClicked(LatLng point);

        void onCameraIdle(LatLng center);

        /** The style could not be loaded (offline, bad provider URL...). */
        void onMapFailed(String message);
    }

    private static final String PLACES_SOURCE = "places-source";
    private static final String PLACES_LAYER = "places-layer";
    private static final String ME_SOURCE = "me-source";
    private static final String ME_HALO = "me-halo";
    private static final String ME_DOT = "me-dot";

    private final Context context;
    private final MapView mapView;
    private final Listener listener;
    private final boolean interactive;
    private MapLibreMap map;
    private Style style;

    private List<Place> places = new ArrayList<>();
    private String selectedId;
    private LatLng user;
    private CameraTarget pendingCamera;
    private boolean fitOnFirstData = true;
    private boolean destroyed;

    private static final class CameraTarget {
        final LatLng target;
        final double zoom;
        final boolean animate;

        CameraTarget(LatLng target, double zoom, boolean animate) {
            this.target = target;
            this.zoom = zoom;
            this.animate = animate;
        }
    }

    /** @param interactive false for the small preview on the details screen (no gestures). */
    public PlaceMapController(Context context, MapView mapView, Bundle savedState, boolean interactive,
                              LatLng initialCenter, double initialZoom, Listener listener) {
        MapSetup.init(context);
        this.context = context;
        this.mapView = mapView;
        this.listener = listener;
        this.interactive = interactive;
        this.pendingCamera = new CameraTarget(initialCenter, initialZoom, false);
        mapView.onCreate(savedState);
        mapView.addOnDidFailLoadingMapListener(message -> {
            if (!destroyed) listener.onMapFailed(message);
        });
        load();
    }

    private void load() {
        mapView.getMapAsync(m -> {
            if (destroyed) return;
            map = m;
            m.getUiSettings().setAttributionEnabled(false); // shown as visible text by the screen instead
            m.getUiSettings().setLogoEnabled(false);
            m.getUiSettings().setCompassEnabled(false);
            m.getUiSettings().setRotateGesturesEnabled(false);
            m.getUiSettings().setTiltGesturesEnabled(false);
            if (!interactive) m.getUiSettings().setAllGesturesEnabled(false);
            m.setMinZoomPreference(1.5);
            m.setMaxZoomPreference(19);
            if (pendingCamera != null) {
                m.moveCamera(CameraUpdateFactory.newLatLngZoom(pendingCamera.target, pendingCamera.zoom));
                pendingCamera = null;
            }
            m.addOnMapClickListener(point -> {
                if (interactive) {
                    String id = placeAt(point);
                    if (id != null) listener.onPlaceClicked(id);
                    else listener.onMapClicked(point);
                }
                return interactive;
            });
            m.addOnCameraIdleListener(() -> listener.onCameraIdle(m.getCameraPosition().target));
            m.setStyle(MapStyleProvider.styleBuilder(), s -> {
                if (destroyed) return;
                style = s;
                installLayers(s);
                applyData();
                listener.onMapReady();
            });
        });
    }

    private void installLayers(Style s) {
        for (PlaceCategory c : PlaceCategory.values()) s.addImage(MarkerIcons.imageName(c), MarkerIcons.create(context, c));
        s.addSource(new GeoJsonSource(PLACES_SOURCE, FeatureCollection.fromFeatures(new ArrayList<>())));
        s.addLayer(new SymbolLayer(PLACES_LAYER, PLACES_SOURCE).withProperties(
                PropertyFactory.iconImage(Expression.get("icon")),
                PropertyFactory.iconAnchor("bottom"),
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.iconSize(Expression.switchCase(Expression.eq(Expression.get("selected"), true),
                        Expression.literal(1.35f), Expression.literal(1f))),
                PropertyFactory.symbolSortKey(Expression.get("sort"))));
        s.addSource(new GeoJsonSource(ME_SOURCE, FeatureCollection.fromFeatures(new ArrayList<>())));
        s.addLayer(new CircleLayer(ME_HALO, ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(16f), PropertyFactory.circleColor("#4D1A73E8")));
        s.addLayer(new CircleLayer(ME_DOT, ME_SOURCE).withProperties(
                PropertyFactory.circleRadius(7f), PropertyFactory.circleColor("#1A73E8"),
                PropertyFactory.circleStrokeColor("#FFFFFF"), PropertyFactory.circleStrokeWidth(3f)));
    }

    private void applyData() {
        if (style == null) return;
        GeoJsonSource src = style.getSourceAs(PLACES_SOURCE);
        if (src != null) {
            List<Feature> features = new ArrayList<>();
            for (Place p : places) {
                Feature f = Feature.fromGeometry(Point.fromLngLat(p.getLongitude(), p.getLatitude()));
                f.addStringProperty("id", p.getId());
                f.addStringProperty("icon", MarkerIcons.imageName(p.categoryEnum()));
                boolean sel = p.getId() != null && p.getId().equals(selectedId);
                f.addBooleanProperty("selected", sel);
                f.addNumberProperty("sort", sel ? -1000 : -p.getLatitude()); // southern pins draw on top; selected wins
                features.add(f);
            }
            src.setGeoJson(FeatureCollection.fromFeatures(features));
        }
        GeoJsonSource me = style.getSourceAs(ME_SOURCE);
        if (me != null) {
            List<Feature> f = new ArrayList<>();
            if (user != null) f.add(Feature.fromGeometry(Point.fromLngLat(user.getLongitude(), user.getLatitude())));
            me.setGeoJson(FeatureCollection.fromFeatures(f));
        }
    }

    private String placeAt(LatLng point) {
        if (map == null) return null;
        PointF px = map.getProjection().toScreenLocation(point);
        float pad = 12 * context.getResources().getDisplayMetrics().density;
        android.graphics.RectF box = new android.graphics.RectF(px.x - pad, px.y - pad, px.x + pad, px.y + pad);
        List<Feature> hit = map.queryRenderedFeatures(box, PLACES_LAYER);
        if (hit.isEmpty()) return null;
        return hit.get(0).getStringProperty("id");
    }

    // ------------------------------------------------------------ data and camera
    public void setPlaces(List<Place> list) {
        places = list == null ? new ArrayList<>() : new ArrayList<>(list);
        applyData();
        if (fitOnFirstData && !places.isEmpty() && map != null && pendingCamera == null) {
            fitOnFirstData = false;
            fitAll(false);
        }
    }

    public void setSelectedId(String id) {
        selectedId = id;
        applyData();
    }

    public void showUserLocation(double lat, double lng) {
        user = new LatLng(lat, lng);
        applyData();
    }

    public void moveTo(double lat, double lng, double zoom, boolean animate) {
        LatLng target = new LatLng(lat, lng);
        if (map == null) {
            pendingCamera = new CameraTarget(target, zoom, animate);
            return;
        }
        if (animate) map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, zoom), 450);
        else map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, zoom));
    }

    /** Frames all current places (or zooms to the single one). */
    public void fitAll(boolean animate) {
        if (map == null || places.isEmpty()) return;
        if (places.size() == 1) {
            moveTo(places.get(0).getLatitude(), places.get(0).getLongitude(), 15, animate);
            return;
        }
        LatLngBounds.Builder b = new LatLngBounds.Builder();
        for (Place p : places) b.include(new LatLng(p.getLatitude(), p.getLongitude()));
        int pad = Math.round(72 * context.getResources().getDisplayMetrics().density);
        if (animate) map.animateCamera(CameraUpdateFactory.newLatLngBounds(b.build(), pad), 450);
        else map.moveCamera(CameraUpdateFactory.newLatLngBounds(b.build(), pad));
    }

    public LatLng center() {
        return map == null ? null : map.getCameraPosition().target;
    }

    public double zoom() {
        return map == null ? 0 : map.getCameraPosition().zoom;
    }

    /** Tries loading the style again after a failure. */
    public void reload() {
        if (map != null && !destroyed) {
            map.setStyle(MapStyleProvider.styleBuilder(), s -> {
                style = s;
                installLayers(s);
                applyData();
                listener.onMapReady();
            });
        }
    }

    public boolean isReady() { return style != null; }

    // ------------------------------------------------------------ lifecycle
    @Override public void onStart(@NonNull LifecycleOwner o) { mapView.onStart(); }
    @Override public void onResume(@NonNull LifecycleOwner o) { mapView.onResume(); }
    @Override public void onPause(@NonNull LifecycleOwner o) { mapView.onPause(); }
    @Override public void onStop(@NonNull LifecycleOwner o) { mapView.onStop(); }

    @Override
    public void onDestroy(@NonNull LifecycleOwner o) {
        destroyed = true;
        map = null;
        style = null;
        mapView.onDestroy();
    }

    public void onSaveInstanceState(Bundle out) { mapView.onSaveInstanceState(out); }

    public void onLowMemory() { mapView.onLowMemory(); }
}
