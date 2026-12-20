package com.elysha.petcare.ui.places;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.PopupMenu;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.elysha.petcare.geo.LocationProvider;
import com.elysha.petcare.geo.LocationResult;
import com.elysha.petcare.map.MapAttribution;
import com.elysha.petcare.map.PlaceMapController;
import com.elysha.petcare.places.DirectionsLauncher;
import com.elysha.petcare.places.PlaceFilter;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PlaceViewModel;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;

import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;

import java.util.List;

/**
 * Places home: one map and one list over the same filtered data. On phones a toggle swaps them; on wide screens they
 * sit side by side. Search, category, sort and the selected place live in {@link PlaceViewModel}, so switching view
 * or rotating changes nothing.
 */
public class PlacesActivity extends BaseActivity {
    private static final String EXTRA_SELECT = "select_id";

    public static Intent intent(Context c) { return new Intent(c, PlacesActivity.class); }

    private static final int[] CHIP_IDS = {R.id.chip_all, R.id.chip_VETERINARY, R.id.chip_GROOMING, R.id.chip_DOG_PARK,
            R.id.chip_PET_SHOP, R.id.chip_SHELTER, R.id.chip_OTHER};
    private static final PlaceCategory[] CHIP_CATEGORIES = {null, PlaceCategory.VETERINARY, PlaceCategory.GROOMING,
            PlaceCategory.DOG_PARK, PlaceCategory.PET_SHOP, PlaceCategory.SHELTER, PlaceCategory.OTHER};

    private PlaceViewModel vm;
    private PlaceMapController map;
    private LocationAccess locationAccess;
    private PlaceAdapter adapter;
    private PlaceAdapter.Holder previewHolder;
    private boolean twoPane;
    private boolean mapFailed;

    private View mapPane;
    private View listPane;
    private View mapLoading;
    private View listLoading;
    private View previewContainer;
    private EmptyView listEmpty;
    private EmptyView mapError;
    private Chip sortChip;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        com.elysha.petcare.map.MapSetup.init(this); // MapLibre must be initialised before a MapView is inflated
        setContentView(R.layout.activity_places);
        applyInsets();
        vm = viewModel(PlaceViewModel.class);
        twoPane = getResources().getBoolean(R.bool.places_two_pane);

        ((com.google.android.material.appbar.MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        mapPane = findViewById(R.id.map_pane);
        listPane = findViewById(R.id.list_pane);
        mapLoading = findViewById(R.id.map_loading);
        listLoading = findViewById(R.id.list_loading);
        previewContainer = findViewById(R.id.preview_container);
        listEmpty = new EmptyView(findViewById(R.id.list_empty));
        mapError = new EmptyView(findViewById(R.id.map_error));
        listEmpty.hide();
        mapError.hide();
        MapAttribution.bind(findViewById(R.id.map_attribution));

        PlaceAdapter.Callbacks callbacks = new PlaceAdapter.Callbacks() {
            @Override
            public void onOpen(Place p) { openDetails(p); }

            @Override
            public void onFavorite(Place p) { vm.toggleFavorite(p); }

            @Override
            public void onDirections(Place p) { directions(p); }
        };
        adapter = new PlaceAdapter(new PlaceAdapter.Callbacks() {
            @Override
            public void onOpen(Place p) {
                if (twoPane) vm.select(p.getId());
                else openDetails(p);
            }

            @Override
            public void onFavorite(Place p) { vm.toggleFavorite(p); }

            @Override
            public void onDirections(Place p) { directions(p); }
        });
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        // preview card on the map
        View card = getLayoutInflater().inflate(R.layout.item_place, (android.view.ViewGroup) previewContainer, false);
        ((android.view.ViewGroup) previewContainer).addView(card);
        previewHolder = new PlaceAdapter.Holder(card);
        this.previewCallbacks = callbacks;

        setUpMap(state);
        setUpControls();
        locationAccess = new LocationAccess(this, container.newLocationProvider(), container.prefs, new LocationAccess.Listener() {
            @Override
            public void onLocation(LocationResult r) {
                map.showUserLocation(r.latitude, r.longitude);
                map.moveTo(r.latitude, r.longitude, 14, true);
                setMapMode(true);
            }

            @Override
            public void onManualSelection() { /* the map is already on screen */ }
        });
        findViewById(R.id.my_location).setOnClickListener(v -> locationAccess.request());

        observe();
        String sel = getIntent().getStringExtra(EXTRA_SELECT);
        if (sel != null && state == null) vm.select(sel);
    }

    private PlaceAdapter.Callbacks previewCallbacks;

    private void setUpMap(Bundle state) {
        MapView mapView = findViewById(R.id.map_view);
        double lat = Double.parseDouble(getString(R.string.places_default_lat));
        double lng = Double.parseDouble(getString(R.string.places_default_lng));
        map = new PlaceMapController(this, mapView, state, true, new LatLng(lat, lng), 10, new PlaceMapController.Listener() {
            @Override
            public void onMapReady() {
                mapFailed = false;
                mapLoading.setVisibility(View.GONE);
                mapError.hide();
            }

            @Override
            public void onPlaceClicked(String placeId) { vm.select(placeId); }

            @Override
            public void onMapClicked(LatLng point) { vm.select(null); }

            @Override
            public void onCameraIdle(LatLng center) { }

            @Override
            public void onMapFailed(String message) {
                mapFailed = true;
                mapLoading.setVisibility(View.GONE);
                mapError.show(R.drawable.ic_map_off, R.string.map_error_title, R.string.map_error_message, R.string.places_retry, v -> {
                    mapError.hide();
                    mapLoading.setVisibility(View.VISIBLE);
                    map.reload();
                });
            }
        });
        getLifecycle().addObserver(map);
    }

    private void setUpControls() {
        findViewById(R.id.add_place).setOnClickListener(v -> startActivity(PlaceEditActivity.intent(this, null)));
        View addList = findViewById(R.id.add_place_list);
        if (addList != null) addList.setOnClickListener(v -> startActivity(PlaceEditActivity.intent(this, null)));

        android.widget.EditText search = findViewById(R.id.search);
        search.setText(vm.getQuery());
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) { vm.setQuery(s.toString()); }
        });
        search.setOnEditorActionListener((v, id, e) -> {
            UiUtils.hideKeyboard(v);
            return true;
        });

        ChipGroup chips = findViewById(R.id.category_chips);
        PlaceCategory current = vm.getCategory();
        for (int i = 0; i < CHIP_IDS.length; i++) if (CHIP_CATEGORIES[i] == current) chips.check(CHIP_IDS[i]);
        chips.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            for (int i = 0; i < CHIP_IDS.length; i++) if (CHIP_IDS[i] == id) vm.setCategory(CHIP_CATEGORIES[i]);
        });

        sortChip = findViewById(R.id.sort);
        sortChip.setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(this, v);
            pm.getMenu().add(0, 1, 0, R.string.places_sort_name);
            pm.getMenu().add(0, 2, 1, R.string.places_sort_newest);
            pm.getMenu().add(0, 3, 2, R.string.places_sort_favorites);
            pm.setOnMenuItemClickListener(item -> {
                vm.setSort(item.getItemId() == 1 ? PlaceFilter.Sort.NAME
                        : item.getItemId() == 2 ? PlaceFilter.Sort.NEWEST : PlaceFilter.Sort.FAVORITES_FIRST);
                return true;
            });
            pm.show();
        });

        MaterialButtonToggleGroup toggle = findViewById(R.id.view_toggle);
        if (toggle != null) {
            toggle.addOnButtonCheckedListener((g, id, checked) -> {
                if (checked) vm.setMapMode(id == R.id.view_map);
            });
        }
    }

    private void setMapMode(boolean mapMode) { vm.setMapMode(mapMode); }

    private void observe() {
        vm.getMapMode().observe(this, mapMode -> {
            if (twoPane) {
                mapPane.setVisibility(View.VISIBLE);
                listPane.setVisibility(View.VISIBLE);
                return;
            }
            mapPane.setVisibility(mapMode ? View.VISIBLE : View.GONE);
            listPane.setVisibility(mapMode ? View.GONE : View.VISIBLE);
            MaterialButtonToggleGroup toggle = findViewById(R.id.view_toggle);
            if (toggle != null) toggle.check(mapMode ? R.id.view_map : R.id.view_list);
        });
        vm.getFilteredPlaces().observe(this, r -> {
            if (r == null || r.isLoading()) {
                listLoading.setVisibility(View.VISIBLE);
                return;
            }
            listLoading.setVisibility(View.GONE);
            if (r.isError()) {
                listEmpty.show(R.drawable.ic_map_off, R.string.places_error_title, R.string.map_error_message, R.string.places_retry,
                        v -> recreate());
                adapter.submitList(new java.util.ArrayList<>());
                return;
            }
            List<Place> places = r.data;
            adapter.submitList(places);
            map.setPlaces(places);
            if (places.isEmpty()) {
                boolean filtering = !vm.getQuery().trim().isEmpty() || vm.getCategory() != null;
                if (filtering) listEmpty.show(R.drawable.ic_search, R.string.places_empty_filtered_title, R.string.places_empty_filtered_message, 0, null);
                else listEmpty.show(R.drawable.ic_place, R.string.places_empty_title, R.string.places_empty_message, R.string.places_add,
                        v -> startActivity(PlaceEditActivity.intent(this, null)));
            } else {
                listEmpty.hide();
            }
            renderPreview();
        });
        vm.getPets().observe(this, r -> {
            if (r != null && r.isSuccess()) {
                adapter.setPets(r.data);
                renderPreview();
            }
        });
        vm.getSort().observe(this, s -> sortChip.setText(s == PlaceFilter.Sort.NEWEST ? R.string.places_sort_newest
                : s == PlaceFilter.Sort.FAVORITES_FIRST ? R.string.places_sort_favorites : R.string.places_sort_name));
        vm.getSelectedId().observe(this, id -> {
            map.setSelectedId(id);
            adapter.setSelectedId(id);
            renderPreview();
            Place p = vm.find(id);
            if (p != null && com.elysha.petcare.places.PlaceValidator.isValidCoordinate(p.getLatitude(), p.getLongitude())) {
                map.moveTo(p.getLatitude(), p.getLongitude(), Math.max(map.zoom(), 14), true);
            }
        });
    }

    private void renderPreview() {
        Place p = vm.find(vm.getSelectedId().getValue());
        if (p == null) {
            previewContainer.setVisibility(View.GONE);
            return;
        }
        PlaceAdapter.bind(previewHolder, p, false, true, vm.petsNow(), previewCallbacks);
        previewContainer.setVisibility(View.VISIBLE);
    }

    private void openDetails(Place p) {
        startActivity(PlaceDetailActivity.intent(this, p.getId()));
    }

    private void directions(Place p) {
        DirectionsLauncher.Result r = DirectionsLauncher.open(this, p);
        int msg = r == DirectionsLauncher.Result.NO_APP ? R.string.directions_no_app
                : r == DirectionsLauncher.Result.INVALID_LOCATION ? R.string.directions_invalid
                : r == DirectionsLauncher.Result.OPENED_BROWSER ? R.string.directions_browser : 0;
        if (msg != 0) Snackbar.make(findViewById(R.id.root), msg, Snackbar.LENGTH_LONG).show();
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
