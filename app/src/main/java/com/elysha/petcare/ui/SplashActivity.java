package com.elysha.petcare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.common.Motion;

/**
 * Launcher screen: the leaf logo springs in, then we hand over to {@link MainActivity}, which
 * routes to login or home depending on the restored Firebase session. Skips the wait entirely
 * when system animations are off.
 */
public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable proceed = () -> {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    };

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
