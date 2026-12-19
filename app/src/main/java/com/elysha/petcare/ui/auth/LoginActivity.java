package com.elysha.petcare.ui.auth;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends BaseActivity {
    private AuthViewModel vm;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText email;
    private TextInputEditText password;
    private MaterialButton loginButton;
    private LinearProgressIndicator progress;
    private TextView errorBanner;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (container.authRepository.isSignedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_login);
        applyInsets();
        vm = viewModel(AuthViewModel.class);
        emailLayout = findViewById(R.id.email_layout);
        passwordLayout = findViewById(R.id.password_layout);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.login_button);
        progress = findViewById(R.id.progress);
        errorBanner = findViewById(R.id.error_banner);

        loginButton.setOnClickListener(v -> submit());
        password.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });
        findViewById(R.id.go_register).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.forgot_password).setOnClickListener(v -> {
            Intent i = new Intent(this, ForgotPasswordActivity.class);
            i.putExtra(ForgotPasswordActivity.EXTRA_EMAIL, text(email));
            startActivity(i);
        });

        vm.getState().observe(this, r -> {
            if (r == null) return;
            boolean loading = r.isLoading();
            progress.setVisibility(loading ? android.view.View.VISIBLE : android.view.View.INVISIBLE);
            loginButton.setEnabled(!loading);
            if (r.isError()) {
                errorBanner.setText(ErrorMapper.message(r.error));
                errorBanner.setVisibility(android.view.View.VISIBLE);
            } else if (r.isSuccess()) {
                openMain();
            }
        });
    }

    private String text(TextInputEditText t) {
        return t.getText() == null ? "" : t.getText().toString().trim();
    }

    private void submit() {
        UiUtils.hideKeyboard(loginButton);
        errorBanner.setVisibility(android.view.View.GONE);
        String e = text(email);
        String p = password.getText() == null ? "" : password.getText().toString();
        FormErrors errs = vm.validateLogin(e, p);
        UiUtils.setFieldError(emailLayout, errs.email, R.string.error_email_required, R.string.error_email_invalid);
        UiUtils.setFieldError(passwordLayout, errs.password, R.string.error_password_required, R.string.error_password_required);
        if (!errs.hasErrors()) vm.login(e, p);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
