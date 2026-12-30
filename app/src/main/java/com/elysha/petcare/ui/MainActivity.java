package com.elysha.petcare.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.elysha.petcare.R;
import com.elysha.petcare.sensors.ShakeDetector;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.Motion;
import com.elysha.petcare.ui.dashboard.DashboardFragment;
import com.elysha.petcare.ui.pets.PetListFragment;
import com.elysha.petcare.ui.routines.RoutineListFragment;
import com.elysha.petcare.ui.settings.SettingsFragment;
import com.elysha.petcare.ui.tasks.TaskListFragment;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.viewmodel.RoutineViewModel;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Hosts the five tabs. Phones get a bottom bar, tablets a navigation rail (same view id).
 * Also owns the things that must live as long as the signed-in session: the auth gate, the
 * shake gesture, reminder syncing, routine task generation and the offline banner.
 */
public class MainActivity extends BaseActivity {
    public static final String EXTRA_OPEN_TAB = "open_tab";
    public static final int TAB_TASKS = 2;

    private static final String STATE_TAB = "tab";

    private NavigationBarView nav;
    private TextView offlineBanner;
    private TaskViewModel taskVm;
    private RoutineViewModel routineVm;
    private ShakeDetector shake;
    private SensorManager sensors;
    private ConnectivityManager connectivity;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean shakeDialogOpen;
    private boolean sessionDialogOpen;
    private int currentItem = R.id.nav_dashboard;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) snackbar(getString(R.string.notifications_denied), Snackbar.LENGTH_LONG).show();
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!container.authRepository.isSignedIn()) {
            goToLogin();
            return;
        }
        setContentView(R.layout.activity_main);
        applyInsets();
        nav = findViewById(R.id.nav_bar);
        offlineBanner = findViewById(R.id.offline_banner);

        taskVm = viewModel(TaskViewModel.class);
        routineVm = viewModel(RoutineViewModel.class);

        nav.setOnItemSelectedListener(item -> {
            show(item.getItemId());
            return true;
        });

        int start = savedInstanceState != null ? savedInstanceState.getInt(STATE_TAB, R.id.nav_dashboard) : R.id.nav_dashboard;
        if (savedInstanceState == null) {
            nav.setSelectedItemId(start);
        } else {
            currentItem = start;
        }
        handleIntent(getIntent());

        // Keep generating routine tasks and the reminder alarms in sync while the app is open.
        routineVm.getGeneration().observe(this, v -> { });
        container.reminderRepository.observeReminders().observe(this, (Observer<Resource<List<com.elysha.petcare.data.model.Reminder>>>) r -> {
            if (r != null && r.isSuccess()) container.reminderScheduler.sync(r.data);
        });
        taskVm.getMessages().observe(this, ev -> {
            com.elysha.petcare.utils.UiMessage m = ev == null ? null : ev.getContentIfNotHandled();
            if (m != null) showMessage(m);
        });
        container.errors().observe(this, ev -> {
            Integer res = ev == null ? null : ev.getContentIfNotHandled();
            if (res != null) snackbar(getString(res), Snackbar.LENGTH_LONG).show();
        });
        container.sessionExpired().observe(this, ev -> {
            if (ev != null && ev.getContentIfNotHandled() != null) showSessionExpired();
        });

        sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        shake = new ShakeDetector(this::onShake);
        connectivity = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        askNotificationPermissionOnce();
        // Fails quietly without a connection; the next start tries again.
        if (savedInstanceState == null) container.recycleBin.purgeExpired(new java.util.Date());
    }

    private boolean hasShownTab;

    private void show(int itemId) {
        currentItem = itemId;
        Fragment f;
        if (itemId == R.id.nav_pets) f = new PetListFragment();
        else if (itemId == R.id.nav_tasks) f = new TaskListFragment();
        else if (itemId == R.id.nav_routines) f = new RoutineListFragment();
        else if (itemId == R.id.nav_settings) f = new SettingsFragment();
        else f = new DashboardFragment();
        androidx.fragment.app.FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
        // Fade-through between tabs; skipped for the first screen and when system animations are off.
        if (hasShownTab && Motion.enabled(this)) tx.setCustomAnimations(R.anim.fade_through_in, R.anim.fade_through_out);
        hasShownTab = true;
        tx.replace(R.id.fragment_container, f).commit();
    }

    /** Lets fragments switch tabs (for example the dashboard's quick actions). */
    public void openTab(int itemId) {
        nav.setSelectedItemId(itemId);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (nav != null) handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.getIntExtra(EXTRA_OPEN_TAB, -1) == TAB_TASKS) {
            nav.setSelectedItemId(R.id.nav_tasks);
            intent.removeExtra(EXTRA_OPEN_TAB);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(STATE_TAB, currentItem);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!container.authRepository.isSignedIn()) {
            goToLogin();
            return;
        }
        if (shake != null && container.prefs.shakeEnabled() && sensors != null) shake.start(sensors);
        registerNetworkCallback();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (shake != null) shake.stop();
        unregisterNetworkCallback();
    }

    /** Same path the accelerometer takes; lets UI tests exercise the gesture without moving a device. */
    @androidx.annotation.VisibleForTesting
    void simulateShake() {
        onShake();
    }

    private void onShake() {
        runOnUiThread(() -> {
            if (shakeDialogOpen || isFinishing()) return;
            int count = taskVm.completedToday().size();
            if (count == 0) {
                snackbar(getString(R.string.reset_nothing), Snackbar.LENGTH_SHORT).show();
                return;
            }
            shakeDialogOpen = true;
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.reset_title)
                    .setMessage(getResources().getQuantityString(R.plurals.reset_message, count, count))
                    .setPositiveButton(R.string.reset, (d, w) -> taskVm.resetToday())
                    .setNegativeButton(R.string.cancel, null)
                    .setOnDismissListener(d -> shakeDialogOpen = false)
                    .show();
        });
    }

    private void showMessage(com.elysha.petcare.utils.UiMessage m) {
        String text = m.arg == null ? getString(m.resId) : getString(m.resId, m.arg);
        Snackbar sb = snackbar(text, Snackbar.LENGTH_LONG);
        if (m.undoTask != null) {
            sb.setAction(R.string.undo, v -> taskVm.setCompleted(m.undoTask, m.undoToCompleted));
        }
        sb.show();
    }

    private void showSessionExpired() {
        if (sessionDialogOpen || isFinishing()) return;
        sessionDialogOpen = true;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.session_expired_title)
                .setMessage(R.string.session_expired_message)
                .setCancelable(false)
                .setPositiveButton(R.string.login, (d, w) -> {
                    container.signOut();
                    goToLogin();
                })
                .show();
    }

    private void askNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < 33) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return;
        if (container.prefs.notificationPermissionAsked()) return;
        container.prefs.setNotificationPermissionAsked(true);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.notif_permission_title)
                .setMessage(R.string.notif_permission_message)
                .setPositiveButton(R.string.allow, (d, w) -> notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS))
                .setNegativeButton(R.string.not_now, null)
                .show();
    }

    private void registerNetworkCallback() {
        if (connectivity == null || networkCallback != null) return;
        updateOffline(connectivity.getActiveNetwork() == null);
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                runOnUiThread(() -> updateOffline(false));
            }

            @Override
            public void onLost(Network network) {
                runOnUiThread(() -> updateOffline(connectivity.getActiveNetwork() == null));
            }
        };
        connectivity.registerDefaultNetworkCallback(networkCallback);
    }

    private void unregisterNetworkCallback() {
        if (connectivity != null && networkCallback != null) {
            try {
                connectivity.unregisterNetworkCallback(networkCallback);
            } catch (IllegalArgumentException ignored) {
            }
            networkCallback = null;
        }
    }

    private void updateOffline(boolean offline) {
        offlineBanner.setVisibility(offline ? View.VISIBLE : View.GONE);
    }

    private void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
