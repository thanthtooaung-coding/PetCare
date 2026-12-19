package com.elysha.petcare.ui.tasks;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.utils.SmsMessageBuilder;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.Validators;
import com.elysha.petcare.viewmodel.TaskViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Hands a task to a caretaker by opening the device's SMS app with the number and text filled in.
 * The app never sends anything itself and holds no SMS permission: the user presses send there.
 */
public class SmsDelegationActivity extends BaseActivity {
    private static final String EXTRA_ID = "task_id";
    private static final String STATE_TASK = "task";

    public static Intent intent(Context c, String taskId) {
        return new Intent(c, SmsDelegationActivity.class).putExtra(EXTRA_ID, taskId);
    }

    private TaskViewModel vm;
    private final List<CareTask> choices = new ArrayList<>();
    private String selectedId;
    private boolean messageEdited;
    private AutoCompleteTextView taskField;
    private TextInputLayout taskLayout;
    private TextInputLayout phoneLayout;
    private TextInputEditText phone;
    private TextInputEditText message;
    private TextView errorBanner;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_sms_delegation);
        applyInsets();
        vm = viewModel(TaskViewModel.class);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        taskField = findViewById(R.id.task);
        taskLayout = findViewById(R.id.task_layout);
        phoneLayout = findViewById(R.id.phone_layout);
        phone = findViewById(R.id.phone);
        message = findViewById(R.id.message);
        errorBanner = findViewById(R.id.error_banner);

        selectedId = state != null ? state.getString(STATE_TASK) : getIntent().getStringExtra(EXTRA_ID);
        messageEdited = state != null;

        findViewById(R.id.open_sms).setOnClickListener(v -> openSms());

        vm.getTasks().observe(this, r -> {
            if (r == null || !r.isSuccess()) return;
            choices.clear();
            List<String> labels = new ArrayList<>();
            for (CareTask t : r.data) {
                if (t.isCompleted()) continue;
                choices.add(t);
                labels.add(t.getTitle() + " · " + t.getPetName());
            }
            String[] arr = labels.toArray(new String[0]);
            UiUtils.setupDropdown(taskField, arr);
            taskField.setOnItemClickListener((p, view, pos, id) -> {
                selectedId = choices.get(pos).getId();
                messageEdited = false;
                fillMessage();
            });
            if (choices.isEmpty()) {
                taskLayout.setHelperText(getString(R.string.sms_no_tasks));
            }
            if (selectedId != null) {
                for (int i = 0; i < choices.size(); i++) {
                    if (choices.get(i).getId().equals(selectedId)) UiUtils.select(taskField, arr[i]);
                }
                if (!messageEdited) fillMessage();
            }
        });
    }

    private CareTask selected() {
        for (CareTask t : choices) if (t.getId().equals(selectedId)) return t;
        return null;
    }

    private void fillMessage() {
        CareTask t = selected();
        if (t == null) return;
        String sender = container.authRepository.currentUser() == null ? null : container.authRepository.currentUser().getDisplayName();
        message.setText(SmsMessageBuilder.build(t, sender, ZoneId.systemDefault(), Locale.getDefault()));
    }

    private void openSms() {
        errorBanner.setVisibility(View.GONE);
        UiUtils.showError(taskLayout, selected() == null ? getString(R.string.error_task_required) : null);
        String raw = phone.getText() == null ? "" : phone.getText().toString();
        int code = Validators.phone(raw);
        UiUtils.setFieldError(phoneLayout, code, R.string.error_phone_required, R.string.error_phone_invalid);
        String body = message.getText() == null ? "" : message.getText().toString().trim();
        if (selected() == null || code != Validators.OK) return;
        if (body.isEmpty()) {
            errorBanner.setText(R.string.error_message_required);
            errorBanner.setVisibility(View.VISIBLE);
            return;
        }
        Intent sms = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(Validators.normalisePhone(raw))));
        sms.putExtra("sms_body", body);
        try {
            startActivity(sms);
        } catch (ActivityNotFoundException e) {
            errorBanner.setText(R.string.error_no_sms_app);
            errorBanner.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_TASK, selectedId);
    }
}
