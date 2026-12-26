package com.taskflow.android.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.taskflow.android.data.remote.dto.AuthResponse;
import com.taskflow.android.data.repository.AuthRepository;
import com.taskflow.android.utils.Resource;

public class LoginViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    private MutableLiveData<Resource<AuthResponse>> loginResult;

    public LoginViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }

    public LiveData<Resource<AuthResponse>> login(String email, String password) {
        loginResult = (MutableLiveData<Resource<AuthResponse>>) authRepository.login(email, password);
        return loginResult;
    }

    public LiveData<Resource<AuthResponse>> getLoginResult() {
        if (loginResult == null) {
            loginResult = new MutableLiveData<>();
        }
        return loginResult;
    }
}
