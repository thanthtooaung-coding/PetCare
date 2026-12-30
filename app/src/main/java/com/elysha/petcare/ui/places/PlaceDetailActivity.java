package com.elysha.petcare.ui.places;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.elysha.petcare.map.MapAttribution;
import com.elysha.petcare.map.PlaceMapController;
import com.elysha.petcare.places.DirectionsLauncher;
import com.elysha.petcare.places.PlaceValidator;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PlaceViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import org.maplibre.android.geometry.LatLng;

import java.util.Locale;

/** One saved place: map preview, facts, and the actions (directions, call, open in a map app, edit, delete). */
public class PlaceDetailActivity extends BaseActivity {
    private static final String EXTRA_ID = "place_id";

    public static Intent intent(Context c, String placeId) {
        return new Intent(c, PlaceDetailActivity.class).putExtra(EXTRA_ID, placeId);
    }

    private PlaceViewModel vm;
    private PlaceMapController map;
    private String placeId;
    private Place place;
    private boolean everLoaded;
    private boolean deleting;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        com.elysha.petcare.map.MapSetup.init(this); // MapLibre must be initialised before a MapView is inflated
        setContentView(R.layout.activity_place_detail);
        applyInsets();
        vm = viewModel(PlaceViewModel.class);
        placeId = getIntent().getStringExtra(EXTRA_ID);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (place == null) return true;
            if (item.getItemId() == R.id.action_edit) startActivity(PlaceEditActivity.intent(this, place.getId()));
            else if (item.getItemId() == R.id.action_delete) confirmDelete();
            return true;
        });
        MapAttribution.bind(findViewById(R.id.map_attribution));

        map = new PlaceMapController(this, findViewById(R.id.preview_map), state, false,
                new LatLng(Double.parseDouble(getString(R.string.places_default_lat)), Double.parseDouble(getString(R.string.places_default_lng))),
                15, new PlaceMapController.Listener() {
            @Override public void onMapReady() { findViewById(R.id.preview_unavailable).setVisibility(View.GONE); }
            @Override public void onPlaceClicked(String id) { }
            @Override public void onMapClicked(LatLng point) { }
            @Override public void onCameraIdle(LatLng center) { }
            @Override public void onMapFailed(String message) { findViewById(R.id.preview_unavailable).setVisibility(View.VISIBLE); }
        });
        getLifecycle().addObserver(map);

        findViewById(R.id.directions).setOnClickListener(v -> directions());
        findViewById(R.id.open_map).setOnClickListener(v -> directions());
        findViewById(R.id.call).setOnClickListener(v -> {
            if (place != null && !DirectionsLauncher.dial(this, place.getPhone())) {
                Snackbar.make(findViewById(R.id.root), R.string.call_unavailable, Snackbar.LENGTH_LONG).show();
            }
        });

        vm.getAllPlaces().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            place = vm.find(placeId);
            if (place == null) {
                if (everLoaded && !deleting) finish();         // deleted elsewhere
                else if (!everLoaded) {
                    Snackbar.make(findViewById(R.id.root), R.string.place_not_found, Snackbar.LENGTH_LONG).show();
                    findViewById(R.id.content).setVisibility(View.GONE);
                }
                return;
            }
            everLoaded = true;
            render();
        });
        vm.getPets().observe(this, r -> { if (place != null) render(); });
        vm.getDeleted().observe(this, e -> { if (e != null && e.getContentIfNotHandled() != null) finish(); });
    }

    private void render() {
        Place p = place;
        PlaceCategory cat = p.categoryEnum();
        findViewById(R.id.content).setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.name)).setText(p.getName());
        Chip chip = findViewById(R.id.category);
        chip.setText(cat.label);
        chip.setChipIconResource(cat.icon);
        findViewById(R.id.favorite_mark).setVisibility(p.isFavorite() ? View.VISIBLE : View.GONE);
        ((android.widget.ImageView) findViewById(R.id.preview_pin)).setColorFilter(androidx.core.content.ContextCompat.getColor(this, cat.color));

        set(R.id.address, p.getAddress(), getString(R.string.place_unnamed_address));
        boolean valid = PlaceValidator.isValidCoordinate(p.getLatitude(), p.getLongitude());
        ((TextView) findViewById(R.id.coords)).setText(valid
                ? String.format(Locale.US, getString(R.string.place_location_coords), p.getLatitude(), p.getLongitude())
                : getString(R.string.directions_invalid));
        set(R.id.phone, p.getPhone(), getString(R.string.place_no_phone));
        set(R.id.notes, p.getNotes(), getString(R.string.place_no_notes));
        ((TextView) findViewById(R.id.created)).setText(p.getCreatedAt() == null ? "" : getString(R.string.place_created, UiUtils.formatDate(this, p.getCreatedAt())));
        findViewById(R.id.created_row).setVisibility(p.getCreatedAt() == null ? View.GONE : View.VISIBLE);
        String petNames = PlaceAdapter.petNames(p, vm.petsNow());
        set(R.id.pets, petNames, getString(R.string.place_no_pets));

        boolean canCall = PlaceValidator.canCall(p.getPhone());
        findViewById(R.id.call).setVisibility(canCall ? View.VISIBLE : View.GONE);
        findViewById(R.id.directions).setEnabled(valid);
        findViewById(R.id.open_map).setEnabled(valid);
        if (valid) map.moveTo(p.getLatitude(), p.getLongitude(), 15, false);
        findViewById(R.id.preview_pin).setVisibility(valid ? View.VISIBLE : View.GONE);
    }

    private void set(int id, String value, String fallback) {
        TextView t = findViewById(id);
        boolean empty = value == null || value.trim().isEmpty();
        t.setText(empty ? fallback : value);
        t.setAlpha(empty ? 0.7f : 1f);
    }

    private void directions() {
        if (place == null) return;
        DirectionsLauncher.Result r = DirectionsLauncher.open(this, place);
        int msg = r == DirectionsLauncher.Result.NO_APP ? R.string.directions_no_app
                : r == DirectionsLauncher.Result.INVALID_LOCATION ? R.string.directions_invalid
                : r == DirectionsLauncher.Result.OPENED_BROWSER ? R.string.directions_browser : 0;
        if (msg != 0) Snackbar.make(findViewById(R.id.root), msg, Snackbar.LENGTH_LONG).show();
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                .setTitle(R.string.place_delete_title)
                .setMessage(getString(R.string.place_delete_message, place.getName()))
                .setPositiveButton(R.string.delete, (d, w) -> {
                    deleting = true;
                    finish();
                    vm.delete(place);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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
}
