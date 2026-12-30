package com.elysha.petcare.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.elysha.petcare.BuildConfig;
import com.elysha.petcare.R;
import com.elysha.petcare.ui.auth.LoginActivity;
import com.elysha.petcare.ui.common.BaseFragment;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.utils.ReminderCalculator;
import com.elysha.petcare.viewmodel.SettingsViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.snackbar.Snackbar;


public class SettingsFragment extends BaseFragment {
    private SettingsViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle state) {
        super.onViewCreated(v, state);
        UiUtils.applyTopInset(v);
        vm = sharedViewModel(SettingsViewModel.class);

        TextView name = v.findViewById(R.id.profile_name);
        TextView email = v.findViewById(R.id.profile_email);
        String n = vm.displayName();
        name.setText(n == null || n.isEmpty() ? getString(R.string.app_name) : n);
        email.setText(vm.email());
        v.findViewById(R.id.row_profile).setOnClickListener(x -> startActivity(new Intent(requireContext(), ProfileActivity.class)));

        MaterialSwitch reminders = v.findViewById(R.id.switch_reminders);
        reminders.setChecked(vm.remindersEnabled());
        reminders.setOnCheckedChangeListener((b, checked) -> vm.setRemindersEnabled(checked));

        AutoCompleteTextView lead = v.findViewById(R.id.lead_dropdown);
        int[] opts = ReminderCalculator.LEAD_OPTIONS;
        String[] labels = new String[opts.length];
        for (int i = 0; i < opts.length; i++) {
            labels[i] = opts[i] == 0 ? getString(R.string.lead_at_time) : getString(R.string.lead_minutes_fmt, opts[i]);
        }
        UiUtils.setupDropdown(lead, labels);
        int cur = 0;
        for (int i = 0; i < opts.length; i++) if (opts[i] == vm.leadMinutes()) cur = i;
        UiUtils.select(lead, labels[cur]);
        lead.setOnItemClickListener((p, view, pos, id) -> vm.setLeadMinutes(opts[pos]));

        v.findViewById(R.id.open_notification_settings).setOnClickListener(x -> startActivity(
                new Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, requireContext().getPackageName())));

        // Appearance: System / Light / Dark, saved on the device and applied at once (the activity recreates itself).
        final com.elysha.petcare.utils.AppPreferences appPrefs = new com.elysha.petcare.utils.AppPreferences(requireContext());
        com.google.android.material.button.MaterialButtonToggleGroup themeGroup = v.findViewById(R.id.theme_group);
        int saved = appPrefs.themeMode();
        themeGroup.check(saved == com.elysha.petcare.utils.AppPreferences.THEME_LIGHT ? R.id.theme_light
                : saved == com.elysha.petcare.utils.AppPreferences.THEME_DARK ? R.id.theme_dark : R.id.theme_system);
        themeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            int mode = checkedId == R.id.theme_light ? com.elysha.petcare.utils.AppPreferences.THEME_LIGHT
                    : checkedId == R.id.theme_dark ? com.elysha.petcare.utils.AppPreferences.THEME_DARK
                    : com.elysha.petcare.utils.AppPreferences.THEME_SYSTEM;
            if (mode == appPrefs.themeMode()) return;
            appPrefs.setThemeMode(mode);
            appPrefs.applyTheme();
        });

        MaterialSwitch shake = v.findViewById(R.id.switch_shake);
        shake.setChecked(vm.shakeEnabled());
        shake.setOnCheckedChangeListener((b, checked) -> vm.setShakeEnabled(checked));

        v.findViewById(R.id.open_expenses).setOnClickListener(x -> startActivity(com.elysha.petcare.ui.expenses.ExpensesActivity.intent(requireContext(), null)));
        v.findViewById(R.id.open_bin).setOnClickListener(x -> startActivity(com.elysha.petcare.ui.bin.RecycleBinActivity.intent(requireContext())));
        v.findViewById(R.id.open_places).setOnClickListener(x -> startActivity(com.elysha.petcare.ui.places.PlacesActivity.intent(requireContext())));
        v.findViewById(R.id.clear_cache).setOnClickListener(x -> new MaterialAlertDialogBuilder(requireContext(), R.style.PetCare_Dialog_Destructive)
                .setTitle(R.string.delete_photos_title)
                .setMessage(R.string.delete_photos_message)
                .setPositiveButton(R.string.delete_photos_confirm, (d, w) -> vm.deleteAllPhotos(error -> {
                    if (!isAdded()) return;
                    requireActivity().runOnUiThread(() -> {
                        if (error == null) Snackbar.make(v, R.string.photos_deleted, Snackbar.LENGTH_SHORT).show();
                        else Snackbar.make(v, com.elysha.petcare.utils.ErrorMapper.message(error), Snackbar.LENGTH_LONG).show();
                    });
                }))
                .setNegativeButton(R.string.cancel, null)
                .show());

        ((TextView) v.findViewById(R.id.app_info)).setText(getString(R.string.app_info_fmt, BuildConfig.VERSION_NAME));

        v.findViewById(R.id.logout).setOnClickListener(x -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.logout_title)
                .setMessage(R.string.logout_message)
                .setPositiveButton(R.string.logout, (d, w) -> {
                    vm.logout();
                    startActivity(new Intent(requireContext(), LoginActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    requireActivity().finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
    }

    @Override
    public void onResume() {
        super.onResume();
        View banner = getView() == null ? null : getView().findViewById(R.id.notif_blocked);
        if (banner != null) {
            boolean blocked = !androidx.core.app.NotificationManagerCompat.from(requireContext()).areNotificationsEnabled();
            banner.setVisibility(blocked ? View.VISIBLE : View.GONE);
        }
    }
}
