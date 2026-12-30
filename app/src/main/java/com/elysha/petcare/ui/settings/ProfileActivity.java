package com.elysha.petcare.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;
import com.elysha.petcare.viewmodel.SettingsViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileActivity extends BaseActivity {
    private SettingsViewModel vm;
    private LinearProgressIndicator progress;
    private TextInputLayout nameLayout;
    private TextInputEditText name;
    private String pending = "";
    private boolean deleting;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_profile);
        applyInsets();
        vm = viewModel(SettingsViewModel.class);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        progress = findViewById(R.id.progress);
        nameLayout = findViewById(R.id.name_layout);
        name = findViewById(R.id.name);
        ((TextInputEditText) findViewById(R.id.email)).setText(vm.email());
        if (state == null) name.setText(vm.displayName());

        findViewById(R.id.save).setOnClickListener(v -> {
            UiUtils.hideKeyboard(v);
            String n = name.getText() == null ? "" : name.getText().toString().trim();
            UiUtils.showError(nameLayout, Validators.name(n) == Validators.OK ? null : getString(R.string.error_name_required));
            if (Validators.name(n) != Validators.OK) return;
            pending = getString(R.string.profile_saved);
            vm.saveName(n);
        });
        findViewById(R.id.change_password).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.change_password)
                .setMessage(getString(R.string.change_password_message, vm.email()))
                .setPositiveButton(R.string.send, (d, w) -> {
                    pending = getString(R.string.reset_link_sent);
                    vm.sendPasswordReset();
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
        findViewById(R.id.delete_account).setOnClickListener(v -> askDelete());

        vm.getAction().observe(this, r -> {
            if (r == null) return;
            progress.setVisibility(r.isLoading() ? View.VISIBLE : View.INVISIBLE);
            if (r.isSuccess()) {
                if (deleting) {
                    startActivity(new Intent(this, LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                } else {
                    Snackbar.make(findViewById(R.id.root), pending, Snackbar.LENGTH_LONG).show();
                }
            } else if (r.isError()) {
                deleting = false;
                Snackbar.make(findViewById(R.id.root), ErrorMapper.message(r.error), Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void askDelete() {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_password, null);
        TextInputLayout layout = content.findViewById(R.id.password_layout);
        TextInputEditText pw = content.findViewById(R.id.password);
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                .setTitle(R.string.delete_account_title)
                .setMessage(R.string.delete_account_message)
                .setView(content)
                .setPositiveButton(R.string.delete, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
            String p = pw.getText() == null ? "" : pw.getText().toString();
            if (Validators.loginPassword(p) != Validators.OK) {
                UiUtils.showError(layout, getString(R.string.error_password_required));
                return;
            }
            deleting = true;
            vm.deleteAccount(p);
            dialog.dismiss();
        }));
        dialog.show();
    }
}
