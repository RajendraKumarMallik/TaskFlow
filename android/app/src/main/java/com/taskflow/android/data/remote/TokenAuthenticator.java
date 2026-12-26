package com.taskflow.android.data.remote;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.taskflow.android.BuildConfig;
import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.remote.dto.AuthResponse;
import com.taskflow.android.data.remote.dto.RefreshTokenRequest;

import java.io.IOException;

import okhttp3.Authenticator;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Route;

public class TokenAuthenticator implements Authenticator {

    private static final String TAG = "TokenAuthenticator";
    private final SessionManager sessionManager;
    private final Object lock = new Object();

    public TokenAuthenticator(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Nullable
    @Override
    public Request authenticate(@Nullable Route route, @NonNull Response response) throws IOException {
        // If we've already tried to refresh and still got 401, give up
        if (responseCount(response) >= 2) {
            Log.w(TAG, "Token refresh failed after multiple attempts, logging out");
            sessionManager.clearSession();
            return null;
        }

        synchronized (lock) {
            String currentToken = sessionManager.getAccessToken();
            String requestToken = response.request().header("Authorization");

            // If another thread already refreshed the token, retry with new token
            if (requestToken != null && currentToken != null
                    && !requestToken.contains(currentToken)) {
                return response.request().newBuilder()
                        .header("Authorization", "Bearer " + currentToken)
                        .build();
            }

            // Try to refresh the token
            String refreshToken = sessionManager.getRefreshToken();
            if (refreshToken == null || refreshToken.isEmpty()) {
                Log.w(TAG, "No refresh token available, logging out");
                sessionManager.clearSession();
                return null;
            }

            try {
                AuthResponse authResponse = refreshAccessToken(refreshToken);
                if (authResponse != null && authResponse.getAccessToken() != null) {
                    sessionManager.saveAccessToken(authResponse.getAccessToken());
                    if (authResponse.getRefreshToken() != null) {
                        sessionManager.saveRefreshToken(authResponse.getRefreshToken());
                    }

                    return response.request().newBuilder()
                            .header("Authorization", "Bearer " + authResponse.getAccessToken())
                            .build();
                }
            } catch (Exception e) {
                Log.e(TAG, "Token refresh failed", e);
            }

            sessionManager.clearSession();
            return null;
        }
    }

    private AuthResponse refreshAccessToken(String refreshToken) throws IOException {
        OkHttpClient client = new OkHttpClient.Builder().build();

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(refreshToken);
        String json = new Gson().toJson(refreshRequest);

        RequestBody body = RequestBody.create(
                json, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(BuildConfig.BASE_URL + "auth/refresh")
                .post(body)
                .build();

        try (okhttp3.Response refreshResponse = client.newCall(request).execute()) {
            if (refreshResponse.isSuccessful() && refreshResponse.body() != null) {
                String responseBody = refreshResponse.body().string();
                return new Gson().fromJson(responseBody, AuthResponse.class);
            }
        }

        return null;
    }

    private int responseCount(Response response) {
        int count = 1;
        Response prior = response.priorResponse();
        while (prior != null) {
            count++;
            prior = prior.priorResponse();
        }
        return count;
    }
}
