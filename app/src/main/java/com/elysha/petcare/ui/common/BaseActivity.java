package com.elysha.petcare.ui.common;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.ViewModelFactory;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

/** Shared setup: edge-to-edge insets on the root view and access to the app container. */
public abstract class BaseActivity extends AppCompatActivity {
    private static final int UNDO_MS = 7000;

    protected AppContainer container;

    /** Dark clock and icons on the light theme; without this they are white on a white screen. */
    public static void matchSystemBarsToTheme(Activity a) {
        boolean light = (a.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat bars = WindowCompat.getInsetsController(a.getWindow(), a.getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(light);
        bars.setAppearanceLightNavigationBars(light);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        container = PetCareApp.container(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        matchSystemBarsToTheme(this);
        container.recycleBin.deletions().observe(this, ev -> {
            // A screen that is closing leaves the message to the one below it.
            DeletedItem item = ev == null || isFinishing() ? null : ev.getContentIfNotHandled();
            if (item != null) showUndo(item);
        });
    }

    /** A message above the bottom tabs (if this screen has them), so they can still be used while it is up. */
    protected Snackbar snackbar(CharSequence text, int duration) {
        View nav = findViewById(R.id.nav_bar);
        return Snackbar.make(findViewById(R.id.root), text, duration).setAnchorView(nav instanceof BottomNavigationView ? nav : null);
    }

    /** Each message restores its own record, so an older one is never lost: it is still in the Recycle Bin. */
    private void showUndo(DeletedItem item) {
        if (findViewById(R.id.root) == null) return;
        snackbar(getString(R.string.bin_moved_fmt, item.name), UNDO_MS)
                .setAction(R.string.undo, v -> container.recycleBin.restore(item).addOnCompleteListener(this, t -> {
                    if (t.isSuccessful()) snackbar(getString(R.string.bin_restored_fmt, item.name), Snackbar.LENGTH_SHORT).show();
                    else snackbar(getString(ErrorMapper.message(t.getException())), Snackbar.LENGTH_LONG).show();
                }))
                .show();
    }

    /** Call after setContentView. */
    protected void applyInsets() {
        View root = findViewById(R.id.root);
        if (root != null) UiUtils.applySystemBarPadding(root);
    }

    protected <T extends androidx.lifecycle.ViewModel> T viewModel(Class<T> cls) {
        return new ViewModelProvider(this, new ViewModelFactory(container)).get(cls);
    }
}
