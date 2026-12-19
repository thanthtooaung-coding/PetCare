package com.elysha.petcare.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.MainActivity;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.AuthViewModel;
import com.elysha.petcare.viewmodel.FormErrors;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends BaseActivity {
    private AuthViewModel vm;
    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText name;
    private TextInputEditText email;
    private TextInputEditText password;
    private TextInputEditText confirm;
    private MaterialButton button;
    private LinearProgressIndicator progress;
    private TextView errorBanner;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        applyInsets();
        vm = viewModel(AuthViewModel.class);
        nameLayout = findViewById(R.id.name_layout);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        confirmLayout = findViewById(R.id.confirm_layout);
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirm = findViewById(R.id.confirm);
        button = findViewById(R.id.register_button);
        progress = findViewById(R.id.progress);
        errorBanner = findViewById(R.id.error_banner);

        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        findViewById(R.id.go_login).setOnClickListener(v -> finish());
        button.setOnClickListener(v -> submit());
        confirm.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });

        vm.getState().observe(this, r -> {
            if (r == null) return;
            progress.setVisibility(r.isLoading() ? View.VISIBLE : View.INVISIBLE);
            button.setEnabled(!r.isLoading());
            if (r.isError()) {
                errorBanner.setText(ErrorMapper.message(r.error));
                errorBanner.setVisibility(View.VISIBLE);
            } else if (r.isSuccess()) {
                startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            }
        });
    }

    private String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString();
    }

    private void submit() {
        UiUtils.hideKeyboard(button);
        errorBanner.setVisibility(View.GONE);
        String n = text(name).trim();
        String e = text(email).trim();
        String p = text(password);
        String c = text(confirm);
        FormErrors errs = vm.validateRegister(n, e, p, c);
        UiUtils.setFieldError(nameLayout, errs.name, R.string.error_name_required, R.string.error_name_required);
        UiUtils.setFieldError(emailLayout, errs.email, R.string.error_email_required, R.string.error_email_invalid);
        UiUtils.setFieldError(passwordLayout, errs.password, R.string.error_password_required, R.string.error_password_required);
        UiUtils.setFieldError(confirmLayout, errs.confirm, R.string.error_password_required, R.string.error_password_mismatch);
        if (!errs.hasErrors()) vm.register(n, e, p, c);
    }
}
