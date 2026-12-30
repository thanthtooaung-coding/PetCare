package com.elysha.petcare.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/** Device-level preferences. Holds no credentials and nothing about the account. */
public class AppPreferences {
    private static final String FILE = "petcare_prefs";
    private static final String KEY_REMINDERS = "reminders_enabled";
    private static final String KEY_LEAD = "reminder_lead_minutes";
    private static final String KEY_SHAKE = "shake_enabled";
    private static final String KEY_THEME = "theme_mode";
    public static final int THEME_SYSTEM = 0, THEME_LIGHT = 1, THEME_DARK = 2;
    private static final String KEY_NOTIF_ASKED = "notif_permission_asked";
    private static final String KEY_ONBOARDING = "onboarding_done";
    private static final String KEY_LOCATION_ASKED = "location_permission_asked";
    private static final String KEY_SCHEDULED = "scheduled_reminder_ids";

    private static final String KEY_CURRENCY = "expense_currency";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean remindersEnabled() { return prefs.getBoolean(KEY_REMINDERS, true); }
    public void setRemindersEnabled(boolean v) { prefs.edit().putBoolean(KEY_REMINDERS, v).apply(); }

    public int leadMinutes() { return prefs.getInt(KEY_LEAD, ReminderCalculator.DEFAULT_LEAD); }
    public void setLeadMinutes(int v) { prefs.edit().putInt(KEY_LEAD, v).apply(); }

    public boolean shakeEnabled() { return prefs.getBoolean(KEY_SHAKE, true); }
    public void setShakeEnabled(boolean v) { prefs.edit().putBoolean(KEY_SHAKE, v).apply(); }

    /** One of THEME_SYSTEM (default), THEME_LIGHT, THEME_DARK. */
    public int themeMode() { return prefs.getInt(KEY_THEME, THEME_SYSTEM); }
    public void setThemeMode(int mode) { prefs.edit().putInt(KEY_THEME, mode).apply(); }

    /** Maps the stored choice to the AppCompat night mode constant. */
    public static int nightModeFor(int themeMode) {
        switch (themeMode) {
            case THEME_LIGHT: return androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
            case THEME_DARK: return androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
            default: return androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }
    }

    /** Applies the saved theme; activities recreate themselves when the mode changes. */
    public void applyTheme() { androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(nightModeFor(themeMode())); }

    /** True once the user has finished or skipped onboarding. Survives logout; cleared only with the app data. */
    public boolean onboardingDone() { return prefs.getBoolean(KEY_ONBOARDING, false); }
    public void setOnboardingDone(boolean v) { prefs.edit().putBoolean(KEY_ONBOARDING, v).apply(); }

    /** True once the system location prompt has been shown. After a refusal PetCare never prompts again by itself. */
    public boolean locationPermissionAsked() { return prefs.getBoolean(KEY_LOCATION_ASKED, false); }
    public void setLocationPermissionAsked(boolean v) { prefs.edit().putBoolean(KEY_LOCATION_ASKED, v).apply(); }

    public boolean notificationPermissionAsked() { return prefs.getBoolean(KEY_NOTIF_ASKED, false); }
    public void setNotificationPermissionAsked(boolean v) { prefs.edit().putBoolean(KEY_NOTIF_ASKED, v).apply(); }

    /** Currency of the last saved expense, or null. */
    public String currency() { return prefs.getString(KEY_CURRENCY, null); }
    public void setCurrency(String code) { prefs.edit().putString(KEY_CURRENCY, code).apply(); }

    public Set<String> scheduledReminderIds() {
        return new HashSet<>(prefs.getStringSet(KEY_SCHEDULED, new HashSet<>()));
    }

    public void setScheduledReminderIds(Set<String> ids) {
        prefs.edit().putStringSet(KEY_SCHEDULED, new HashSet<>(ids)).apply();
    }

    /** Called on logout so the next user starts clean. Device preferences like shake stay. */
    public void clearSessionState() {
        prefs.edit().remove(KEY_SCHEDULED).remove(KEY_CURRENCY).apply();
    }
}
