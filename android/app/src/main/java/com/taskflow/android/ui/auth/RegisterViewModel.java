package com.taskflow.android.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.taskflow.android.data.remote.dto.AuthResponse;
import com.taskflow.android.data.repository.AuthRepository;
import com.taskflow.android.utils.Resource;

public class RegisterViewModel extends AndroidViewModel {

    private final AuthRepository authRepository;
    private MutableLiveData<Resource<AuthResponse>> registerResult;

    public RegisterViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }

    public LiveData<Resource<AuthResponse>> register(String name, String email, String password) {
        registerResult = (MutableLiveData<Resource<AuthResponse>>)
                authRepository.register(name, email, password);
        return registerResult;
    }

    public LiveData<Resource<AuthResponse>> getRegisterResult() {
        if (registerResult == null) {
            registerResult = new MutableLiveData<>();
        }
        return registerResult;
    }
}
