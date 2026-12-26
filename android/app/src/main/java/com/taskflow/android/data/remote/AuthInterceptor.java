package com.taskflow.android.data.remote;

import androidx.annotation.NonNull;

import com.taskflow.android.data.local.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final SessionManager sessionManager;

    public AuthInterceptor(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Skip auth header for auth endpoints
        String url = originalRequest.url().toString();
        if (url.contains("/auth/login") || url.contains("/auth/register")
                || url.contains("/auth/forgot-password") || url.contains("/auth/reset-password")) {
            return chain.proceed(originalRequest);
        }

        String token = sessionManager.getAccessToken();
        if (token == null || token.isEmpty()) {
            return chain.proceed(originalRequest);
        }

        Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .build();

        return chain.proceed(authenticatedRequest);
    }
}
