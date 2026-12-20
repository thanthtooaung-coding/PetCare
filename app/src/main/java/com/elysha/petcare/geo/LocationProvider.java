package com.elysha.petcare.geo;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;

import com.google.android.gms.location.CurrentLocationRequest;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

/**
 * One-shot foreground location through the Fused Location Provider. Nothing is tracked or stored: each call asks for
 * a single fix, times out after {@link #TIMEOUT_MS} and leaves no callback behind.
 */
public class LocationProvider {
    public interface Callback {
        void onResult(LocationResult result);
    }

    static final long TIMEOUT_MS = 12_000;

    private final Context app;
    private final FusedLocationProviderClient fused;
    private final Handler main = new Handler(Looper.getMainLooper());
    private CancellationTokenSource token;
    private Runnable timeout;
    private Callback pending;

    public LocationProvider(Context context) {
        this.app = context.getApplicationContext();
        this.fused = LocationServices.getFusedLocationProviderClient(app);
    }

    public boolean hasFine() {
        return ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public boolean hasCoarse() {
        return ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public boolean servicesEnabled() {
        LocationManager lm = (LocationManager) app.getSystemService(Context.LOCATION_SERVICE);
        return lm != null && LocationManagerCompat.isLocationEnabled(lm);
    }

    /** Requests one location. Any earlier unfinished request is cancelled first. Callback runs on the main thread. */
    @SuppressLint("MissingPermission") // checked just below
    public void requestOnce(Callback callback) {
        cancel();
        boolean fine = hasFine();
        if (!fine && !hasCoarse()) {
            callback.onResult(LocationResult.failure(LocationResult.Status.NO_PERMISSION));
            return;
        }
        if (!servicesEnabled()) {
            callback.onResult(LocationResult.failure(LocationResult.Status.SERVICES_OFF));
            return;
        }
        pending = callback;
        token = new CancellationTokenSource();
        CancellationTokenSource mine = token;
        boolean approximate = !fine;
        timeout = () -> {
            if (token != mine) return;
            mine.cancel();
            finish(LocationResult.failure(LocationResult.Status.TIMEOUT));
        };
        main.postDelayed(timeout, TIMEOUT_MS);
        CurrentLocationRequest request = new CurrentLocationRequest.Builder()
                .setPriority(fine ? Priority.PRIORITY_HIGH_ACCURACY : Priority.PRIORITY_BALANCED_POWER_ACCURACY)
                .setDurationMillis(TIMEOUT_MS - 1500)
                .setMaxUpdateAgeMillis(60_000)
                .build();
        try {
            fused.getCurrentLocation(request, mine.getToken()).addOnCompleteListener(t -> {
                if (token != mine) return; // cancelled or superseded
                Location l = t.isSuccessful() ? t.getResult() : null;
                if (l != null) {
                    finish(LocationResult.ok(l.getLatitude(), l.getLongitude(), l.getAccuracy(), approximate));
                } else {
                    lastKnown(mine, approximate, t.isSuccessful());
                }
            });
        } catch (SecurityException e) {
            finish(LocationResult.failure(LocationResult.Status.NO_PERMISSION));
        }
    }

    @SuppressLint("MissingPermission")
    private void lastKnown(CancellationTokenSource mine, boolean approximate, boolean serviceAnswered) {
        try {
            fused.getLastLocation().addOnCompleteListener(t -> {
                if (token != mine) return;
                Location l = t.isSuccessful() ? t.getResult() : null;
                if (l != null) finish(LocationResult.ok(l.getLatitude(), l.getLongitude(), l.getAccuracy(), approximate));
                else finish(LocationResult.failure(serviceAnswered ? LocationResult.Status.UNAVAILABLE : LocationResult.Status.ERROR));
            });
        } catch (SecurityException e) {
            finish(LocationResult.failure(LocationResult.Status.NO_PERMISSION));
        }
    }

    private void finish(LocationResult result) {
        Callback cb = pending;
        clear();
        if (cb != null) cb.onResult(result);
    }

    /** Drops the request without calling back. Safe to call any time (screen stopped or destroyed). */
    public void cancel() {
        if (token != null) token.cancel();
        clear();
    }

    private void clear() {
        if (timeout != null) main.removeCallbacks(timeout);
        timeout = null;
        token = null;
        pending = null;
    }
}
