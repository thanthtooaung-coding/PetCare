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
    }

    public synchronized AppContainer container() {
        if (container == null) container = new AppContainer(this);
        return container;
    }

    public static AppContainer container(Context context) {
        return ((PetCareApp) context.getApplicationContext()).container();
    }
}
