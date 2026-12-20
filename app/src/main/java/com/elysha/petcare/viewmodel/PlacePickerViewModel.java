package com.elysha.petcare.viewmodel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.geo.GeoResult;
import com.elysha.petcare.geo.GeocodingService;

import java.util.concurrent.ExecutorService;

/** Reverse-geocodes the spot under the picker pin, at most once the map has settled for a moment. */
public class PlacePickerViewModel extends ViewModel {
    private static final long SETTLE_MS = 700;

    public static final class Picked {
        public final double lat;
        public final double lng;
        /** null while looking up, empty when no address could be found. */
        public final String address;

        Picked(double lat, double lng, String address) {
            this.lat = lat;
            this.lng = lng;
            this.address = address;
        }
    }

    private final GeocodingService geocoder;
    private final ExecutorService io;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<Picked> picked = new MutableLiveData<>();
    private Runnable pending;
    private int token;

    public PlacePickerViewModel(GeocodingService geocoder, ExecutorService io) {
        this.geocoder = geocoder;
        this.io = io;
    }

    public LiveData<Picked> getPicked() { return picked; }

    public void onCenter(double lat, double lng) {
        if (pending != null) main.removeCallbacks(pending);
        final int my = ++token;
        picked.setValue(new Picked(lat, lng, null));
        pending = () -> io.execute(() -> {
            String address;
            try {
                GeoResult r = geocoder.reverse(lat, lng);
                address = r == null ? "" : r.displayName;
            } catch (Exception e) {
                address = "";
            }
            final String result = address;
            main.post(() -> {
                if (my == token) picked.setValue(new Picked(lat, lng, result));
            });
        });
        main.postDelayed(pending, SETTLE_MS);
    }

    @Override
    protected void onCleared() {
        if (pending != null) main.removeCallbacks(pending);
        token++;
    }
}
