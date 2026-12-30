package com.elysha.petcare.ui.places;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.Place;
import com.elysha.petcare.data.model.PlaceCategory;
import com.elysha.petcare.geo.GeoResult;
import com.elysha.petcare.geo.LocationResult;
import com.elysha.petcare.map.MapAttribution;
import com.elysha.petcare.map.PlaceMapController;
import com.elysha.petcare.places.PlaceFormState;
import com.elysha.petcare.places.PlaceValidator;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.PlaceFormViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.maps.MapView;

import java.util.List;
import java.util.Locale;

/**
 * Add or edit one place. The draft lives in {@link PlaceFormViewModel}, so rotation keeps it and Cancel leaves the
 * stored place alone. A place can be saved without ever granting location permission: address search, "pick on
 * map" and typing the address are all alternatives to "use my location".
 */
public class PlaceEditActivity extends BaseActivity {
    private static final String EXTRA_ID = "place_id";

    public static Intent intent(Context c, @Nullable String placeId) {
        return new Intent(c, PlaceEditActivity.class).putExtra(EXTRA_ID, placeId);
    }

    private PlaceFormViewModel vm;
    private PlaceMapController miniMap;
    private LocationAccess locationAccess;
    private ActivityResultLauncher<Intent> picker;
    private boolean binding;       // true while code (not the user) sets field text

    private TextInputLayout nameLayout;
    private TextInputLayout categoryLayout;
    private TextInputLayout phoneLayout;
    private TextInputEditText name;
    private TextInputEditText address;
    private TextInputEditText phone;
    private TextInputEditText notes;
    private TextInputEditText searchAddress;
    private AutoCompleteTextView category;
    private TextView searchStatus;
    private TextView coords;
    private TextView locationError;
    private TextView miniEmpty;
    private View miniPin;
    private ViewGroup searchResults;
    private ChipGroup petChips;
    private MaterialSwitch favorite;
    private View save;
    private View progress;
    private String[] categoryLabels;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        com.elysha.petcare.map.MapSetup.init(this); // MapLibre must be initialised before a MapView is inflated
        setContentView(R.layout.activity_place_edit);
        applyInsets();
        vm = viewModel(PlaceFormViewModel.class);
        String placeId = getIntent().getStringExtra(EXTRA_ID);
        vm.init(placeId);

        nameLayout = findViewById(R.id.name_layout);
        categoryLayout = findViewById(R.id.category_layout);
        phoneLayout = findViewById(R.id.phone_layout);
        name = findViewById(R.id.name);
        address = findViewById(R.id.address);
        phone = findViewById(R.id.phone);
        notes = findViewById(R.id.notes);
        searchAddress = findViewById(R.id.search_address);
        category = findViewById(R.id.category);
        searchStatus = findViewById(R.id.search_status);
        coords = findViewById(R.id.coords);
        locationError = findViewById(R.id.location_error);
        miniEmpty = findViewById(R.id.mini_empty);
        miniPin = findViewById(R.id.mini_pin);
        searchResults = findViewById(R.id.search_results);
        petChips = findViewById(R.id.pet_chips);
        favorite = findViewById(R.id.favorite);
        save = findViewById(R.id.save);
        progress = findViewById(R.id.progress);

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (placeId != null) toolbar.setTitle(R.string.place_edit_title);
        toolbar.setNavigationOnClickListener(v -> confirmClose());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() { confirmClose(); }
        });

        categoryLabels = new String[PlaceCategory.values().length];
        for (int i = 0; i < categoryLabels.length; i++) categoryLabels[i] = getString(PlaceCategory.values()[i].label);
        UiUtils.setupDropdown(category, categoryLabels);
        category.setOnItemClickListener((p, v, pos, id) -> {
            vm.form.category = PlaceCategory.values()[pos].name();
            categoryLayout.setError(null);
            updateLocationUi();
        });

        // mini map: a non-interactive preview centred under the pin overlay
        MapView mini = findViewById(R.id.mini_map);
        MapAttribution.bind(findViewById(R.id.mini_attribution));
        miniMap = new PlaceMapController(this, mini, state, false, new LatLng(
                Double.parseDouble(getString(R.string.places_default_lat)), Double.parseDouble(getString(R.string.places_default_lng))),
                14, new PlaceMapController.Listener() {
            @Override public void onMapReady() { }
            @Override public void onPlaceClicked(String placeId) { }
            @Override public void onMapClicked(LatLng point) { }
            @Override public void onCameraIdle(LatLng center) { }
            @Override public void onMapFailed(String message) { }
        });
        getLifecycle().addObserver(miniMap);

        picker = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), r -> {
            Intent data = r.getData();
            if (r.getResultCode() != RESULT_OK || data == null || !data.hasExtra(PlacePickerActivity.EXTRA_LAT)) return;
            double lat = data.getDoubleExtra(PlacePickerActivity.EXTRA_LAT, 0);
            double lng = data.getDoubleExtra(PlacePickerActivity.EXTRA_LNG, 0);
            String addr = data.getStringExtra(PlacePickerActivity.EXTRA_ADDRESS);
            vm.setLocation(lat, lng);
            if (addr != null && !addr.isEmpty()) {
                vm.form.address = addr;
                vm.onAddressTyped(addr);
                vm.form.address = addr;
                bindAddress();
            }
            updateLocationUi();
        });

        locationAccess = new LocationAccess(this, container.newLocationProvider(), container.prefs, new LocationAccess.Listener() {
            @Override
            public void onLocation(LocationResult r) {
                vm.setLocation(r.latitude, r.longitude);
                vm.reverseGeocode(r.latitude, r.longitude);
                updateLocationUi();
                if (r.approximate) Snackbar.make(findViewById(R.id.root), R.string.location_approximate, Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onManualSelection() { openPicker(); }
        });
        findViewById(R.id.use_my_location).setOnClickListener(v -> locationAccess.request());
        findViewById(R.id.pick_on_map).setOnClickListener(v -> openPicker());
        save.setOnClickListener(v -> save());

        fillFromForm();
        watchFields();
        observe(placeId);
    }

    private void fillFromForm() {
        binding = true;
        PlaceFormState f = vm.form;
        name.setText(f.name);
        address.setText(f.address);
        phone.setText(f.phone);
        notes.setText(f.notes);
        favorite.setChecked(f.favorite);
        if (f.category != null) {
            PlaceCategory c = PlaceCategory.fromStored(f.category);
            UiUtils.select(category, getString(c.label));
        }
        binding = false;
        updateLocationUi();
    }

    private void bindAddress() {
        binding = true;
        address.setText(vm.form.address);
        binding = false;
    }

    private void watchFields() {
        name.addTextChangedListener(watcher(s -> { if (!binding) { vm.form.name = s; nameLayout.setError(null); } }));
        address.addTextChangedListener(watcher(s -> { if (!binding) vm.onAddressTyped(s); }));
        phone.addTextChangedListener(watcher(s -> { if (!binding) { vm.form.phone = s; phoneLayout.setError(null); } }));
        notes.addTextChangedListener(watcher(s -> { if (!binding) vm.form.notes = s; }));
        favorite.setOnCheckedChangeListener((b, checked) -> { if (!binding) vm.form.favorite = checked; });
        searchAddress.addTextChangedListener(watcher(s -> { if (!binding) vm.onSearchQueryChanged(s); }));
        searchAddress.setOnEditorActionListener((v, id, e) -> {
            searchAddress();
            return true;
        });
        ((com.google.android.material.textfield.TextInputLayout) findViewById(R.id.search_layout)).setEndIconOnClickListener(v -> searchAddress());
    }

    private void searchAddress() {
        UiUtils.hideKeyboard(searchAddress);
        vm.searchNow(String.valueOf(searchAddress.getText()));
    }

    private interface TextConsumer { void accept(String s); }

    private static TextWatcher watcher(TextConsumer c) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void afterTextChanged(Editable s) { c.accept(s.toString()); }
        };
    }

    private void observe(String placeId) {
        if (placeId != null) {
            vm.getPlaces().observe(this, r -> {
                if (r == null || !r.isSuccess() || vm.isLoaded()) return;
                for (Place p : r.data) {
                    if (placeId.equals(p.getId())) {
                        vm.onPlaceLoaded(p);
                        fillFromForm();
                        renderPets(vm.getPets().getValue() == null ? null : vm.getPets().getValue().data);
                        return;
                    }
                }
            });
        }
        vm.getPets().observe(this, r -> { if (r != null && r.isSuccess()) renderPets(r.data); });
        vm.getSearch().observe(this, this::renderSearch);
        vm.getSaving().observe(this, s -> {
            save.setEnabled(!s);
            progress.setVisibility(s ? View.VISIBLE : View.INVISIBLE);
        });
        vm.getSaved().observe(this, e -> {
            if (e != null && e.getContentIfNotHandled() != null) {
                setResult(RESULT_OK);
                finish();
            }
        });
        vm.getAddressFromMap().observe(this, e -> {
            if (e != null && e.getContentIfNotHandled() != null) bindAddress();
        });
    }

    private void renderPets(@Nullable List<Pet> pets) {
        petChips.removeAllViews();
        boolean none = pets == null || pets.isEmpty();
        findViewById(R.id.pets_none).setVisibility(none ? View.VISIBLE : View.GONE);
        if (none) return;
        for (Pet p : pets) {
            Chip chip = new Chip(this, null, com.google.android.material.R.attr.chipStyle);
            chip.setText(p.getName());
            chip.setCheckable(true);
            chip.setChecked(vm.form.petIds.contains(p.getId()));
            chip.setOnCheckedChangeListener((b, checked) -> {
                if (checked) vm.form.petIds.add(p.getId());
                else vm.form.petIds.remove(p.getId());
            });
            petChips.addView(chip);
        }
    }

    private void renderSearch(PlaceFormViewModel.SearchUi ui) {
        searchResults.removeAllViews();
        if (ui == null) return;
        switch (ui.status) {
            case IDLE:
                searchStatus.setVisibility(View.GONE);
                break;
            case SEARCHING:
                searchStatus.setText(R.string.place_search_searching);
                searchStatus.setVisibility(View.VISIBLE);
                break;
            case NONE:
                searchStatus.setText(R.string.place_search_no_results);
                searchStatus.setVisibility(View.VISIBLE);
                break;
            case RATE_LIMITED:
                searchStatus.setText(R.string.place_search_rate);
                searchStatus.setVisibility(View.VISIBLE);
                break;
            case ERROR:
                searchStatus.setText(R.string.place_search_error);
                searchStatus.setVisibility(View.VISIBLE);
                break;
            case RESULTS:
                searchStatus.setVisibility(View.GONE);
                for (GeoResult r : ui.results) {
                    TextView row = new TextView(this);
                    row.setText(r.displayName);
                    row.setMinHeight((int) (56 * getResources().getDisplayMetrics().density));
                    row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                    row.setPadding(48, 16, 48, 16);
                    row.setMaxLines(3);
                    row.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    row.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_BodyMedium);
                    android.util.TypedValue tv = new android.util.TypedValue();
                    getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
                    row.setBackgroundResource(tv.resourceId);
                    row.setClickable(true);
                    row.setFocusable(true);
                    row.setOnClickListener(v -> {
                        vm.chooseSearchResult(r);
                        binding = true;
                        searchAddress.setText("");
                        binding = false;
                        bindAddress();
                        updateLocationUi();
                        UiUtils.hideKeyboard(v);
                    });
                    searchResults.addView(row);
                }
                break;
            default:
        }
    }

    private void updateLocationUi() {
        Double lat = vm.form.latitude;
        Double lng = vm.form.longitude;
        boolean valid = PlaceValidator.isValidCoordinate(lat, lng);
        miniEmpty.setVisibility(valid ? View.GONE : View.VISIBLE);
        miniPin.setVisibility(valid ? View.VISIBLE : View.GONE);
        if (vm.form.category != null) {
            miniPin.setBackground(null);
            ((android.widget.ImageView) miniPin).setColorFilter(ContextCompat.getColor(this, PlaceCategory.fromStored(vm.form.category).color));
        }
        if (valid) {
            coords.setText(getString(R.string.place_location_coords, lat, lng));
            miniMap.moveTo(lat, lng, 15, false);
            locationError.setVisibility(View.GONE);
        } else {
            coords.setText(R.string.place_location_none);
        }
    }

    private void openPicker() {
        picker.launch(PlacePickerActivity.intent(this, vm.form.latitude, vm.form.longitude));
    }

    private void save() {
        UiUtils.hideKeyboard(save);
        PlaceFormState.Errors e = vm.save(ex -> container.reportError(ex));
        UiUtils.setFieldError(nameLayout, 0, 0, 0);
        nameLayout.setError(e.name == 0 ? null : getString(e.name));
        categoryLayout.setError(e.category == 0 ? null : getString(e.category));
        phoneLayout.setError(e.phone == 0 ? null : getString(e.phone));
        if (e.location != 0) {
            locationError.setText(e.location);
            locationError.setVisibility(View.VISIBLE);
        } else {
            locationError.setVisibility(View.GONE);
        }
        UiUtils.showFirstError(findViewById(R.id.root), locationError);
    }

    private void confirmClose() {
        if (!vm.hasUnsavedChanges()) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.place_discard_title)
                .setMessage(R.string.place_discard_message)
                .setPositiveButton(R.string.place_discard, (d, w) -> finish())
                .setNegativeButton(R.string.place_keep_editing, null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        miniMap.onSaveInstanceState(out);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        miniMap.onLowMemory();
    }

    @Override
    protected void onStop() {
        super.onStop();
        locationAccess.cancel();
    }
}
