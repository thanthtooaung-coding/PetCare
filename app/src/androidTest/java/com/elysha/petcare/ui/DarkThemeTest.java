package com.elysha.petcare.ui;

import static com.elysha.petcare.ui.TestSupport.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.util.TypedValue;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.ui.auth.LoginActivity;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

/** The Plum & Marigold palette has a dark variant that really is applied when night mode is on. */
@RunWith(AndroidJUnit4.class)
public class DarkThemeTest {
    @After public void tearDown() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        signOut();
    }

    private int surfaceColor(int nightMode) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> AppCompatDelegate.setDefaultNightMode(nightMode));
        int[] color = new int[1];
        ActivityScenario<LoginActivity> s = ActivityScenario.launch(LoginActivity.class);
        try {
            s.onActivity(a -> {
                TypedValue tv = new TypedValue();
                a.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurface, tv, true);
                color[0] = tv.data;
            });
        } finally {
            closeQuietly(s);
        }
        return color[0];
    }

    @Test public void darkModeUsesTheDarkSurfaceAndLightModeTheLightOne() {
        signOut();
        int dark = surfaceColor(AppCompatDelegate.MODE_NIGHT_YES);
        int light = surfaceColor(AppCompatDelegate.MODE_NIGHT_NO);
        assertEquals("dark surface from values-night/colors.xml", 0xFF141318, dark);
        assertEquals("light surface from values/colors.xml", 0xFFFDF8FF, light);
        assertNotEquals(dark, light);
    }
}
