package com.taskflow.android.data.remote;

import com.taskflow.android.data.remote.dto.AuthResponse;
import com.taskflow.android.data.remote.dto.CategoryRequest;
import com.taskflow.android.data.remote.dto.CategoryResponse;
import com.taskflow.android.data.remote.dto.ChangePasswordRequest;
import com.taskflow.android.data.remote.dto.ForgotPasswordRequest;
import com.taskflow.android.data.remote.dto.LoginRequest;
import com.taskflow.android.data.remote.dto.RefreshTokenRequest;
import com.taskflow.android.data.remote.dto.RegisterRequest;
import com.taskflow.android.data.remote.dto.TaskPageResponse;
import com.taskflow.android.data.remote.dto.TaskRequest;
import com.taskflow.android.data.remote.dto.TaskResponse;
import com.taskflow.android.data.remote.dto.UpdateUserRequest;
import com.taskflow.android.data.remote.dto.UserResponse;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.QueryMap;

public interface ApiService {

    // ==================== Auth ====================

    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    @POST("auth/refresh")
    Call<AuthResponse> refreshToken(@Body RefreshTokenRequest request);

    @POST("auth/forgot-password")
    Call<Void> forgotPassword(@Body ForgotPasswordRequest request);

    // ==================== Users ====================

    @GET("users/me")
    Call<UserResponse> getCurrentUser();

    @PUT("users/me")
    Call<UserResponse> updateUser(@Body UpdateUserRequest request);

    @DELETE("users/me")
    Call<Void> deleteUser();

    @PUT("users/me/password")
    Call<Void> changePassword(@Body ChangePasswordRequest request);

    // ==================== Tasks ====================

    @GET("tasks")
    Call<TaskPageResponse> getTasks(@QueryMap Map<String, String> params);

    @GET("tasks/{id}")
    Call<TaskResponse> getTask(@Path("id") long id);

    @POST("tasks")
    Call<TaskResponse> createTask(@Body TaskRequest request);

    @PUT("tasks/{id}")
    Call<TaskResponse> updateTask(@Path("id") long id, @Body TaskRequest request);

    @DELETE("tasks/{id}")
    Call<Void> deleteTask(@Path("id") long id);

    @PATCH("tasks/{id}/complete")
    Call<TaskResponse> completeTask(@Path("id") long id);

    @PATCH("tasks/{id}/status")
    Call<TaskResponse> updateTaskStatus(@Path("id") long id, @Body Map<String, String> statusMap);

    // ==================== Categories ====================

    @GET("categories")
    Call<List<CategoryResponse>> getCategories();

    @POST("categories")
    Call<CategoryResponse> createCategory(@Body CategoryRequest request);

    @PUT("categories/{id}")
    Call<CategoryResponse> updateCategory(@Path("id") long id, @Body CategoryRequest request);

    @DELETE("categories/{id}")
    Call<Void> deleteCategory(@Path("id") long id);
}
