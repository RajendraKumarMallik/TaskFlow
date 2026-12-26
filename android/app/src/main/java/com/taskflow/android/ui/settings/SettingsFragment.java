package com.taskflow.android.ui.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.taskflow.android.BuildConfig;
import com.taskflow.android.R;

public class SettingsFragment extends Fragment {

    private static final String PREFS_SETTINGS = "taskflow_settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_REMINDER_DEFAULT = "default_reminder_minutes";

    private MaterialSwitch switchDarkMode, switchNotifications;
    private TextView tvReminderDefault, tvAppVersion;
    private SharedPreferences settingsPrefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        settingsPrefs = requireContext().getSharedPreferences(PREFS_SETTINGS,
                android.content.Context.MODE_PRIVATE);

        initViews(view);
        loadSettings();
        setupListeners();
    }

    private void initViews(View view) {
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        tvReminderDefault = view.findViewById(R.id.tvReminderDefault);
        tvAppVersion = view.findViewById(R.id.tvAppVersion);

        View rowReminder = view.findViewById(R.id.rowReminderDefault);
        View rowAbout = view.findViewById(R.id.rowAbout);
        View rowPrivacy = view.findViewById(R.id.rowPrivacyPolicy);
        View rowTerms = view.findViewById(R.id.rowTermsOfService);

        rowReminder.setOnClickListener(v -> showReminderPicker());
        rowAbout.setOnClickListener(v -> showAboutDialog());
        rowPrivacy.setOnClickListener(v -> openUrl("https://rajendrakumarmallik.github.io/TaskFlow/privacy-policy.html"));
        rowTerms.setOnClickListener(v -> openUrl("https://rajendrakumarmallik.github.io/TaskFlow/terms.html"));

        tvAppVersion.setText("v" + BuildConfig.VERSION_NAME);
    }

    private void loadSettings() {
        boolean darkMode = settingsPrefs.getBoolean(KEY_DARK_MODE, false);
        switchDarkMode.setChecked(darkMode);

        boolean notifications = settingsPrefs.getBoolean(KEY_NOTIFICATIONS, true);
        switchNotifications.setChecked(notifications);

        int reminderMinutes = settingsPrefs.getInt(KEY_REMINDER_DEFAULT, 15);
        tvReminderDefault.setText(formatReminderTime(reminderMinutes));
    }

    private void setupListeners() {
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsPrefs.edit().putBoolean(KEY_DARK_MODE, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES
                              : AppCompatDelegate.MODE_NIGHT_NO);
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settingsPrefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply();
        });
    }

    private void showReminderPicker() {
        String[] options = {"5 minutes before", "10 minutes before", "15 minutes before",
                "30 minutes before", "1 hour before", "2 hours before", "1 day before"};
        int[] values = {5, 10, 15, 30, 60, 120, 1440};

        int current = settingsPrefs.getInt(KEY_REMINDER_DEFAULT, 15);
        int selectedIndex = 2; // default to 15 min
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                selectedIndex = i;
                break;
            }
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Default Reminder")
                .setSingleChoiceItems(options, selectedIndex, (dialog, which) -> {
                    settingsPrefs.edit().putInt(KEY_REMINDER_DEFAULT, values[which]).apply();
                    tvReminderDefault.setText(formatReminderTime(values[which]));
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("About TaskFlow")
                .setMessage("TaskFlow v" + BuildConfig.VERSION_NAME + "\n\n"
                        + "A modern task management app to help you stay organized and productive.\n\n"
                        + "Built with ❤ using Android + Spring Boot")
                .setPositiveButton("OK", null)
                .show();
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    private String formatReminderTime(int minutes) {
        if (minutes < 60) {
            return minutes + " min before";
        } else if (minutes < 1440) {
            int hours = minutes / 60;
            return hours + (hours == 1 ? " hour before" : " hours before");
        } else {
            int days = minutes / 1440;
            return days + (days == 1 ? " day before" : " days before");
        }
    }
}
