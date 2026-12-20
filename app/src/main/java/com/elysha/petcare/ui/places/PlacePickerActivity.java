package com.elysha.petcare.ui.places;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.elysha.petcare.geo.LocationResult;
import com.elysha.petcare.map.MapAttribution;
import com.elysha.petcare.map.PlaceMapController;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.viewmodel.PlacePickerViewModel;

import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;

import java.util.Locale;

/**
 * Pick a spot by moving the map under a fixed centre pin. Works without any permission; "my location" is optional
 * and only recentres the map. Returns latitude, longitude and (when found) the address.
 */
public class PlacePickerActivity extends BaseActivity {
    public static final String EXTRA_LAT = "lat";
    public static final String EXTRA_LNG = "lng";
    public static final String EXTRA_ADDRESS = "address";

    public static Intent intent(Context c, @Nullable Double lat, @Nullable Double lng) {
        Intent i = new Intent(c, PlacePickerActivity.class);
        if (lat != null && lng != null) i.putExtra(EXTRA_LAT, lat).putExtra(EXTRA_LNG, lng);
        return i;
    }

    private PlacePickerViewModel vm;
    private PlaceMapController map;
    private LocationAccess locationAccess;
    private TextView pickedAddress;
    private TextView pickedCoords;
    private View useLocation;
    private LatLng current;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        com.elysha.petcare.map.MapSetup.init(this); // MapLibre must be initialised before a MapView is inflated
        setContentView(R.layout.activity_place_picker);
        applyInsets();
        vm = viewModel(PlacePickerViewModel.class);
        pickedAddress = findViewById(R.id.picked_address);
        pickedCoords = findViewById(R.id.picked_coords);
        useLocation = findViewById(R.id.use_location);
        MapAttribution.bind(findViewById(R.id.map_attribution));
        findViewById(R.id.back).setOnClickListener(v -> finish());

        double lat = getIntent().getDoubleExtra(EXTRA_LAT, Double.parseDouble(getString(R.string.places_default_lat)));
        double lng = getIntent().getDoubleExtra(EXTRA_LNG, Double.parseDouble(getString(R.string.places_default_lng)));
        boolean hasInitial = getIntent().hasExtra(EXTRA_LAT);
        MapView mapView = findViewById(R.id.map_view);
        map = new PlaceMapController(this, mapView, state, true, new LatLng(lat, lng), hasInitial ? 16 : 12,
                new PlaceMapController.Listener() {
                    @Override public void onMapReady() { }
                    @Override public void onPlaceClicked(String placeId) { }
                    @Override public void onMapClicked(LatLng point) { }

                    @Override
                    public void onCameraIdle(LatLng center) {
                        current = center;
                        vm.onCenter(center.getLatitude(), center.getLongitude());
                    }

                    @Override
                    public void onMapFailed(String message) {
                        pickedAddress.setText(R.string.map_error_title);
                    }
                });
        getLifecycle().addObserver(map);

        locationAccess = new LocationAccess(this, container.newLocationProvider(), container.prefs, new LocationAccess.Listener() {
            @Override
            public void onLocation(LocationResult r) {
                map.showUserLocation(r.latitude, r.longitude);
                map.moveTo(r.latitude, r.longitude, 16, true);
            }

            @Override
            public void onManualSelection() { /* already on the map */ }
        });
        findViewById(R.id.my_location).setOnClickListener(v -> locationAccess.request());

        vm.getPicked().observe(this, p -> {
            if (p == null) return;
            pickedCoords.setText(String.format(Locale.US, getString(R.string.place_location_coords), p.lat, p.lng));
            if (p.address == null) pickedAddress.setText(R.string.picker_finding_address);
            else if (p.address.isEmpty()) pickedAddress.setText(R.string.picker_address_unknown);
            else pickedAddress.setText(p.address);
        });

        useLocation.setOnClickListener(v -> {
            vm.getPicked().getValue();
            LatLng c = map.center();
            Intent out = new Intent().putExtra(EXTRA_LAT, c.getLatitude()).putExtra(EXTRA_LNG, c.getLongitude());
            PlacePickerViewModel.Picked p = vm.getPicked().getValue();
            if (p != null && p.address != null && !p.address.isEmpty()) out.putExtra(EXTRA_ADDRESS, p.address);
            setResult(RESULT_OK, out);
            finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        map.onSaveInstanceState(out);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        map.onLowMemory();
    }

    @Override
    protected void onStop() {
        super.onStop();
        locationAccess.cancel();
    }
}
