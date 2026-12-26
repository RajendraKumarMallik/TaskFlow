package com.taskflow.android.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.taskflow.android.utils.Constants;

public class SessionManager {
    private SharedPreferences prefs;

    public SessionManager(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context,
                    Constants.PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback to regular SharedPreferences if encryption fails
            prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    // ==================== Access Token ====================

    public void saveAccessToken(String token) {
        prefs.edit().putString(Constants.KEY_ACCESS_TOKEN, token).apply();
    }

    public String getAccessToken() {
        return prefs.getString(Constants.KEY_ACCESS_TOKEN, null);
    }

    // ==================== Refresh Token ====================

    public void saveRefreshToken(String token) {
        prefs.edit().putString(Constants.KEY_REFRESH_TOKEN, token).apply();
    }

    public String getRefreshToken() {
        return prefs.getString(Constants.KEY_REFRESH_TOKEN, null);
    }

    // ==================== User Info ====================

    public void saveUserId(long userId) {
        prefs.edit().putLong(Constants.KEY_USER_ID, userId).apply();
    }

    public long getUserId() {
        return prefs.getLong(Constants.KEY_USER_ID, -1);
    }

    public void saveUserName(String name) {
        prefs.edit().putString(Constants.KEY_USER_NAME, name).apply();
    }

    public String getUserName() {
        return prefs.getString(Constants.KEY_USER_NAME, "");
    }

    public void saveUserEmail(String email) {
        prefs.edit().putString(Constants.KEY_USER_EMAIL, email).apply();
    }

    public String getUserEmail() {
        return prefs.getString(Constants.KEY_USER_EMAIL, "");
    }

    // ==================== Auth State ====================

    public void setLoggedIn(boolean isLoggedIn) {
        prefs.edit().putBoolean(Constants.KEY_IS_LOGGED_IN, isLoggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    // ==================== Onboarding ====================

    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(Constants.KEY_IS_ONBOARDING_COMPLETED, completed).apply();
    }

    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(Constants.KEY_IS_ONBOARDING_COMPLETED, false);
    }

    // ==================== Session Management ====================

    public void clearSession() {
        String onboardingDone = prefs.getBoolean(Constants.KEY_IS_ONBOARDING_COMPLETED, false) ? "true" : "false";
        prefs.edit().clear().apply();
        // Preserve onboarding state across logouts
        prefs.edit().putBoolean(Constants.KEY_IS_ONBOARDING_COMPLETED,
                "true".equals(onboardingDone)).apply();
    }

    /** @deprecated Use saveAccessToken instead */
    @Deprecated
    public void saveAuthToken(String token) {
        saveAccessToken(token);
    }

    /** @deprecated Use getAccessToken instead */
    @Deprecated
    public String getAuthToken() {
        return getAccessToken();
    }
}
