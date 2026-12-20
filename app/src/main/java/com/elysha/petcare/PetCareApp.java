package com.elysha.petcare;

import android.app.Application;
import android.content.Context;

import com.elysha.petcare.notifications.NotificationHelper;

public class PetCareApp extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        new com.elysha.petcare.utils.AppPreferences(this).applyTheme();
        NotificationHelper.createChannels(this);
        try { // disk cache for pet photos (HttpURLConnection honours Cloudinary's cache headers)
            android.net.http.HttpResponseCache.install(new java.io.File(getCacheDir(), "http"), 20L * 1024 * 1024);
        } catch (java.io.IOException ignored) {
            // photos are then simply fetched again
        }
    }

    public synchronized AppContainer container() {
        if (container == null) container = new AppContainer(this);
        return container;
    }

    public static AppContainer container(Context context) {
        return ((PetCareApp) context.getApplicationContext()).container();
    }
}
