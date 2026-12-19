package com.elysha.petcare.ui.common;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.R;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.ViewModelFactory;

/** Shared setup: edge-to-edge insets on the root view and access to the app container. */
public abstract class BaseActivity extends AppCompatActivity {
    protected AppContainer container;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        container = PetCareApp.container(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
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
