package com.elysha.petcare;

import android.app.Application;
import android.os.Bundle;

import androidx.test.runner.AndroidJUnitRunner;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

/**
 * Points Firebase at the local emulator before the app starts, so UI tests never touch real data.
 * Pass the emulator host with: -Pandroid.testInstrumentationRunnerArguments.emulatorHost=10.0.2.2
 */
public class PetCareTestRunner extends AndroidJUnitRunner {
    private String host = "10.0.2.2";
    /** -e persistence true keeps the offline copy on, as in the real app. */
    private boolean persistence;

    @Override
    public void onCreate(Bundle arguments) {
        if (arguments != null && arguments.getString("emulatorHost") != null) {
            host = arguments.getString("emulatorHost");
        }
        persistence = arguments != null && "true".equals(arguments.getString("persistence"));
        super.onCreate(arguments);
    }

    @Override
    public void callApplicationOnCreate(Application app) {
        super.callApplicationOnCreate(app);
        try {
            FirebaseAuth.getInstance().useEmulator(host, 9099);
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.useEmulator(host, 8080);
            db.setFirestoreSettings(new FirebaseFirestoreSettings.Builder(db.getFirestoreSettings())
                    .setPersistenceEnabled(persistence).build());
        } catch (IllegalStateException alreadyStarted) {
            // The app container already used Firebase; the emulator settings must come first.
            throw new IllegalStateException("Firebase was used before the emulator was configured", alreadyStarted);
        }
    }
}
