package com.elysha.petcare.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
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

public class ForgotPasswordActivity extends BaseActivity {
    public static final String EXTRA_EMAIL = "email";

    private AuthViewModel vm;
    private TextInputLayout emailLayout;
    private TextInputEditText email;
    private MaterialButton send;
    private LinearProgressIndicator progress;
    private TextView message;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        applyInsets();
        vm = viewModel(AuthViewModel.class);
        emailLayout = findViewById(R.id.email_layout);
        email = findViewById(R.id.email);
        send = findViewById(R.id.send_button);
        progress = findViewById(R.id.progress);
        message = findViewById(R.id.message);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        String prefill = getIntent().getStringExtra(EXTRA_EMAIL);
        if (prefill != null && savedInstanceState == null) email.setText(prefill);

        send.setOnClickListener(v -> submit());
        email.setOnEditorActionListener((v, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });

        vm.getState().observe(this, r -> {
            if (r == null) return;
            progress.setVisibility(r.isLoading() ? View.VISIBLE : View.INVISIBLE);
            send.setEnabled(!r.isLoading());
            if (r.isError()) {
                message.setText(ErrorMapper.message(r.error));
                message.setTextColor(ContextCompat.getColor(this, R.color.on_error_container));
                message.setBackgroundResource(R.drawable.bg_error_banner);
                message.setVisibility(View.VISIBLE);
            } else if (r.isSuccess()) {
                message.setText(R.string.reset_link_sent);
                message.setTextColor(ContextCompat.getColor(this, R.color.on_secondary_container));
                message.setBackgroundResource(R.drawable.bg_status_chip);
                message.setVisibility(View.VISIBLE);
            }
        });
    }

    private void submit() {
        UiUtils.hideKeyboard(send);
        message.setVisibility(View.GONE);
        String e = email.getText() == null ? "" : email.getText().toString().trim();
        FormErrors errs = vm.validateEmailOnly(e);
        UiUtils.setFieldError(emailLayout, errs.email, R.string.error_email_required, R.string.error_email_invalid);
        if (!errs.hasErrors()) vm.resetPassword(e);
    }
}
