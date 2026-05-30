package com.shopease.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.model.User;
import com.shopease.app.data.remote.FirebaseAuthManager;
import com.shopease.app.data.remote.FirebaseDatabaseManager;
import com.shopease.app.utils.PreferencesManager;
import com.shopease.app.utils.Resource;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {
    private static AuthRepository instance;
    private final FirebaseAuthManager authManager;
    private final FirebaseDatabaseManager dbManager;
    private final PreferencesManager prefs;

    private AuthRepository(Context context) {
        this.authManager = FirebaseAuthManager.getInstance();
        this.dbManager = FirebaseDatabaseManager.getInstance();
        this.prefs = PreferencesManager.getInstance(context);
    }

    public static synchronized AuthRepository getInstance(Context context) {
        if (instance == null) {
            instance = new AuthRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<Resource<User>> login(String email, String password) {
        MutableLiveData<Resource<User>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        authManager.login(email, password, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                prefs.setLoggedIn(true);
                prefs.setUserId(user.getId());
                prefs.setUserEmail(user.getEmail());
                prefs.setUserName(user.getFullName());
                result.postValue(Resource.success(user));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<User>> register(String email, String password, String fullName) {
        MutableLiveData<Resource<User>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        authManager.register(email, password, fullName, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                prefs.setLoggedIn(true);
                prefs.setUserId(user.getId());
                prefs.setUserEmail(user.getEmail());
                prefs.setUserName(user.getFullName());
                result.postValue(Resource.success(user));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<Void>> logout() {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        authManager.logout();
        prefs.clear();
        result.postValue(Resource.success(null));
        return result;
    }

    public LiveData<Resource<Void>> resetPassword(String email) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        authManager.resetPassword(email, new FirebaseAuthManager.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                result.postValue(Resource.success(null, "Password reset email sent"));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<User>> getProfile() {
        MutableLiveData<Resource<User>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        String userId = authManager.getUserId();
        if (userId == null) {
            result.postValue(Resource.error("User not logged in"));
            return result;
        }

        dbManager.getUser(userId, new FirebaseDatabaseManager.DatabaseCallback<User>() {
            @Override
            public void onSuccess(User user) {
                result.postValue(Resource.success(user));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<Void>> updateProfile(String fullName, String phone, String address) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        String userId = authManager.getUserId();
        if (userId == null) {
            result.postValue(Resource.error("User not logged in"));
            return result;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("address", address);

        dbManager.updateUser(userId, updates, new FirebaseDatabaseManager.DatabaseCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                prefs.setUserName(fullName);
                result.postValue(Resource.success(null, "Profile updated successfully"));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public boolean isLoggedIn() {
        return authManager.isLoggedIn() || prefs.isLoggedIn();
    }

    public String getUserId() {
        String uid = authManager.getUserId();
        if (uid != null) return uid;
        return prefs.getUserId();
    }

    public String getUserEmail() {
        String email = authManager.getUserEmail();
        if (email != null) return email;
        return prefs.getUserEmail();
    }

    public String getUserName() {
        String name = authManager.getUserName();
        if (name != null) return name;
        return prefs.getUserName();
    }
}
