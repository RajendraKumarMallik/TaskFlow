package com.taskflow.android.data.remote;

import android.util.Log;

import com.taskflow.android.BuildConfig;
import com.taskflow.android.data.local.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String TAG = "RetrofitClient";
    private static volatile RetrofitClient instance;
    private final ApiService apiService;
    private final Retrofit retrofit;

    private RetrofitClient(SessionManager sessionManager) {
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(message -> {
            if (BuildConfig.LOG_ENABLED) {
                Log.d(TAG, message);
            }
        });
        loggingInterceptor.setLevel(
                BuildConfig.LOG_ENABLED
                        ? HttpLoggingInterceptor.Level.BODY
                        : HttpLoggingInterceptor.Level.NONE
        );

        AuthInterceptor authInterceptor = new AuthInterceptor(sessionManager);
        TokenAuthenticator tokenAuthenticator = new TokenAuthenticator(sessionManager);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .authenticator(tokenAuthenticator)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static RetrofitClient getInstance(SessionManager sessionManager) {
        if (instance == null) {
            synchronized (RetrofitClient.class) {
                if (instance == null) {
                    instance = new RetrofitClient(sessionManager);
                }
            }
        }
        return instance;
    }

    public ApiService getApiService() {
        return apiService;
    }

    public Retrofit getRetrofit() {
        return retrofit;
    }

    public static void resetInstance() {
        synchronized (RetrofitClient.class) {
            instance = null;
        }
    }
}
