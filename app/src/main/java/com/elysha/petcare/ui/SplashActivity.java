package com.elysha.petcare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.ui.onboarding.OnboardingActivity;
import com.elysha.petcare.ui.common.Motion;

/**
 * Launcher screen: the leaf logo springs in, then we hand over to {@link MainActivity}, which
 * routes to login or home depending on the restored Firebase session. Skips the wait entirely
 * when system animations are off.
 */
public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable proceed = () -> {
        startActivity(new Intent(this, nextScreen()));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    };

    /** First launch of a signed-out install goes to onboarding; everyone else to MainActivity (which routes to login or home). */
    private Class<?> nextScreen() {
        AppContainer c = PetCareApp.container(this);
        if (c.prefs.onboardingDone()) return MainActivity.class;
        if (c.authRepository.isSignedIn()) {
            c.prefs.setOnboardingDone(true); // existing user from before onboarding existed
            return MainActivity.class;
        }
        return OnboardingActivity.class;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        View logo = findViewById(R.id.splash_logo);
        Motion.springIn(logo);
        handler.postDelayed(proceed, Motion.enabled(this) ? 800 : 0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(proceed);
        super.onDestroy();
    }
}
