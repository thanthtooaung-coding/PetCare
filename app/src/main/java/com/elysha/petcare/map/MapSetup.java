package com.elysha.petcare.map;

import android.content.Context;

import org.maplibre.android.MapLibre;
import org.maplibre.android.module.http.HttpRequestUtil;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;

/** One-time MapLibre initialisation. Called lazily by the first screen that shows a map, never at app start. */
public final class MapSetup {
    private static boolean done;

    private MapSetup() {
    }

    public static synchronized void init(Context context) {
        if (done) return;
        MapLibre.getInstance(context.getApplicationContext());
        // The OpenStreetMap tile policy asks for an application-identifying User-Agent on tile requests.
        Interceptor ua = chain -> chain.proceed(chain.request().newBuilder()
                .header("User-Agent", "PetCare-Android/1.0 (MapLibre Native)").build());
        // Must come after MapLibre.getInstance: the HTTP layer reads the application context.
        HttpRequestUtil.setOkHttpClient(new OkHttpClient.Builder().addInterceptor(ua).build());
        done = true;
    }
}
