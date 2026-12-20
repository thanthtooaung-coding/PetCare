package com.elysha.petcare.ui.places;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.elysha.petcare.R;
import com.elysha.petcare.geo.LocationPermissionState;
import com.elysha.petcare.geo.LocationProvider;
import com.elysha.petcare.geo.LocationResult;
import com.elysha.petcare.utils.AppPreferences;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/**
 * The whole "use my location" experience for one screen: friendly explanation first, one system prompt at most,
 * never a second automatic prompt after a refusal, a path to settings, and always a way to pick manually instead.
 * Construct it in onCreate (it registers an ActivityResult launcher).
 */
public class LocationAccess {
    public interface Listener {
        /** A fix is available. */
        void onLocation(LocationResult result);

        /** The user chose (or was left with) manual selection: no location will be used. */
        void onManualSelection();
    }

    private final AppCompatActivity activity;
    private final LocationProvider provider;
    private final AppPreferences prefs;
    private final Listener listener;
    private final ActivityResultLauncher<String[]> launcher;
    private boolean busy;

    public LocationAccess(AppCompatActivity activity, LocationProvider provider, AppPreferences prefs, Listener listener) {
        this.activity = activity;
        this.provider = provider;
        this.prefs = prefs;
        this.listener = listener;
        this.launcher = activity.registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), grants -> {
            prefs.setLocationPermissionAsked(true);
            if (provider.hasFine() || provider.hasCoarse()) fetch();
            else {
                busy = false;
                showDenied();
            }
        });
    }

    public LocationPermissionState state() {
        return LocationPermissionState.of(provider.hasFine(), provider.hasCoarse(), prefs.locationPermissionAsked(),
                activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION));
    }

    public boolean isBusy() { return busy; }

    /** Entry point for the "my location" buttons. */
    public void request() {
        if (busy) return;
        switch (state()) {
            case GRANTED_PRECISE:
            case GRANTED_APPROXIMATE:
                fetch();
                break;
            case NOT_REQUESTED:
                showExplanation();
                break;
            default:
                showDenied(); // never prompt again on our own
        }
    }

    public void cancel() {
        provider.cancel();
        busy = false;
    }

    private void showExplanation() {
        new MaterialAlertDialogBuilder(activity)
                .setIcon(R.drawable.ic_my_location)
                .setTitle(R.string.location_explain_title)
                .setMessage(R.string.location_explain_message)
                .setPositiveButton(R.string.location_explain_continue, (d, w) -> {
                    busy = true;
                    launcher.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
                })
                .setNegativeButton(R.string.location_choose_on_map, (d, w) -> listener.onManualSelection())
                .setOnCancelListener(d -> listener.onManualSelection())
                .show();
    }

    private void showDenied() {
        new MaterialAlertDialogBuilder(activity)
                .setIcon(R.drawable.ic_my_location)
                .setTitle(R.string.location_denied_title)
                .setMessage(R.string.location_denied_message)
                .setPositiveButton(R.string.location_open_settings, (d, w) -> {
                    activity.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.getPackageName(), null)));
                    listener.onManualSelection();
                })
                .setNegativeButton(R.string.location_choose_on_map, (d, w) -> listener.onManualSelection())
                .setOnCancelListener(d -> listener.onManualSelection())
                .show();
    }

    private void showServicesOff() {
        new MaterialAlertDialogBuilder(activity)
                .setIcon(R.drawable.ic_my_location)
                .setTitle(R.string.location_off_title)
                .setMessage(R.string.location_off_message)
                .setPositiveButton(R.string.location_open_location_settings, (d, w) -> {
                    activity.startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    listener.onManualSelection();
                })
                .setNegativeButton(R.string.location_choose_on_map, (d, w) -> listener.onManualSelection())
                .setOnCancelListener(d -> listener.onManualSelection())
                .show();
    }

    private void fetch() {
        busy = true;
        provider.requestOnce(result -> {
            busy = false;
            if (activity.isFinishing() || activity.isDestroyed()) return;
            switch (result.status) {
                case OK:
                    listener.onLocation(result);
                    break;
                case SERVICES_OFF:
                    showServicesOff();
                    break;
                case NO_PERMISSION:
                    showDenied();
                    break;
                default:
                    int msg = result.status == LocationResult.Status.TIMEOUT ? R.string.location_timeout
                            : result.status == LocationResult.Status.UNAVAILABLE ? R.string.location_unavailable : R.string.location_error;
                    View root = activity.findViewById(android.R.id.content);
                    Snackbar.make(root, msg, Snackbar.LENGTH_LONG).show();
                    listener.onManualSelection();
            }
        });
    }
}
