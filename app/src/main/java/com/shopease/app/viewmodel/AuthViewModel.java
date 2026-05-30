package com.shopease.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.model.User;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Resource;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;
    private final MutableLiveData<Resource<User>> loginResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<User>> registerResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> logoutResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> resetPasswordResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<User>> profileResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> updateProfileResult = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.authRepository = AuthRepository.getInstance(application);
    }

    public LiveData<Resource<User>> getLoginResult() { return loginResult; }
    public LiveData<Resource<User>> getRegisterResult() { return registerResult; }
    public LiveData<Resource<Void>> getLogoutResult() { return logoutResult; }
    public LiveData<Resource<Void>> getResetPasswordResult() { return resetPasswordResult; }
    public LiveData<Resource<User>> getProfileResult() { return profileResult; }
    public LiveData<Resource<Void>> getUpdateProfileResult() { return updateProfileResult; }

    public void login(String email, String password) {
        loginResult.setValue(Resource.loading());
        LiveData<Resource<User>> result = authRepository.login(email, password);
        result.observeForever(loginResult::setValue);
    }

    public void register(String email, String password, String fullName) {
        registerResult.setValue(Resource.loading());
        LiveData<Resource<User>> result = authRepository.register(email, password, fullName);
        result.observeForever(registerResult::setValue);
    }

    public void logout() {
        LiveData<Resource<Void>> result = authRepository.logout();
        result.observeForever(logoutResult::setValue);
    }

    public void resetPassword(String email) {
        resetPasswordResult.setValue(Resource.loading());
        LiveData<Resource<Void>> result = authRepository.resetPassword(email);
        result.observeForever(resetPasswordResult::setValue);
    }

    public void loadProfile() {
        LiveData<Resource<User>> result = authRepository.getProfile();
        result.observeForever(profileResult::setValue);
    }

    public void updateProfile(String fullName, String phone, String address) {
        updateProfileResult.setValue(Resource.loading());
        LiveData<Resource<Void>> result = authRepository.updateProfile(fullName, phone, address);
        result.observeForever(updateProfileResult::setValue);
    }

    public boolean isLoggedIn() {
        return authRepository.isLoggedIn();
    }

    public String getUserId() {
        return authRepository.getUserId();
    }
}
