package com.taskflow.android.data.repository;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.taskflow.android.data.local.SessionManager;
import com.taskflow.android.data.remote.ApiService;
import com.taskflow.android.data.remote.RetrofitClient;
import com.taskflow.android.data.remote.dto.AuthResponse;
import com.taskflow.android.data.remote.dto.ForgotPasswordRequest;
import com.taskflow.android.data.remote.dto.LoginRequest;
import com.taskflow.android.data.remote.dto.RegisterRequest;
import com.taskflow.android.data.local.db.TaskFlowDatabase;
import com.taskflow.android.utils.Resource;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final ApiService apiService;
    private final SessionManager sessionManager;
    private final TaskFlowDatabase database;

    public AuthRepository(Application application) {
        this.sessionManager = new SessionManager(application);
        this.apiService = RetrofitClient.getInstance(sessionManager).getApiService();
        this.database = TaskFlowDatabase.getInstance(application);
    }

    public LiveData<Resource<AuthResponse>> login(String email, String password) {
        MutableLiveData<Resource<AuthResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        LoginRequest request = new LoginRequest(email, password);
        apiService.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call,
                                   @NonNull Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    saveAuthData(authResponse);
                    result.setValue(Resource.success(authResponse));
                } else {
                    String errorMsg = "Login failed";
                    if (response.code() == 401) {
                        errorMsg = "Invalid email or password";
                    } else if (response.code() == 400) {
                        errorMsg = "Please check your input";
                    }
                    result.setValue(Resource.error(errorMsg, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Network error. Please check your connection.", null));
            }
        });

        return result;
    }

    public LiveData<Resource<AuthResponse>> register(String name, String email, String password) {
        MutableLiveData<Resource<AuthResponse>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        RegisterRequest request = new RegisterRequest(name, email, password);
        apiService.register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call,
                                   @NonNull Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse authResponse = response.body();
                    saveAuthData(authResponse);
                    result.setValue(Resource.success(authResponse));
                } else {
                    String errorMsg = "Registration failed";
                    if (response.code() == 409) {
                        errorMsg = "An account with this email already exists";
                    } else if (response.code() == 400) {
                        errorMsg = "Please check your input";
                    }
                    result.setValue(Resource.error(errorMsg, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Network error. Please check your connection.", null));
            }
        });

        return result;
    }

    public LiveData<Resource<Void>> forgotPassword(String email) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.forgotPassword(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(null));
                } else {
                    result.setValue(Resource.error("Failed to send reset email", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Network error. Please check your connection.", null));
            }
        });

        return result;
    }

    public void logout() {
        sessionManager.clearSession();
        RetrofitClient.resetInstance();
        // Clear local database on a background thread
        new Thread(() -> {
            database.taskDao().deleteAllTasks();
            database.categoryDao().deleteAllCategories();
        }).start();
    }

    public boolean isLoggedIn() {
        return sessionManager.isLoggedIn();
    }

    public boolean isOnboardingCompleted() {
        return sessionManager.isOnboardingCompleted();
    }

    public void setOnboardingCompleted() {
        sessionManager.setOnboardingCompleted(true);
    }

    private void saveAuthData(AuthResponse authResponse) {
        sessionManager.saveAccessToken(authResponse.getAccessToken());
        sessionManager.saveRefreshToken(authResponse.getRefreshToken());
        if (authResponse.getUser() != null) {
            sessionManager.saveUserId(authResponse.getUser().getId());
            sessionManager.saveUserName(authResponse.getUser().getName());
            sessionManager.saveUserEmail(authResponse.getUser().getEmail());
        }
        sessionManager.setLoggedIn(true);
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }
}
