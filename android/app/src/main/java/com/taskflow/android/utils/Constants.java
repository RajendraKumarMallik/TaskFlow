package com.taskflow.android.utils;

public class Constants {
    // SharedPreferences
    public static final String PREF_NAME = "TaskFlowPrefs";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    public static final String KEY_IS_ONBOARDING_COMPLETED = "isOnboardingCompleted";
    public static final String KEY_ACCESS_TOKEN = "accessToken";
    public static final String KEY_REFRESH_TOKEN = "refreshToken";
    public static final String KEY_USER_ID = "userId";
    public static final String KEY_USER_NAME = "userName";
    public static final String KEY_USER_EMAIL = "userEmail";

    // Notification Channels
    public static final String CHANNEL_REMINDERS = "taskflow_reminders";
    public static final String CHANNEL_SYNC = "taskflow_sync";
    public static final String CHANNEL_GENERAL = "taskflow_general";

    // Deprecated — kept for backward compat
    public static final String NOTIFICATION_CHANNEL_ID = CHANNEL_REMINDERS;
    public static final String NOTIFICATION_CHANNEL_NAME = "TaskFlow Notifications";

    // Sync
    public static final int SYNC_INTERVAL_MINUTES = 15;

    private Constants() {
        // Utility class
    }
}
