package com.shopease.app.data.remote;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.shopease.app.data.model.User;
import com.shopease.app.utils.Resource;

import java.util.concurrent.Executors;

public class FirebaseAuthManager {
    private static FirebaseAuthManager instance;
    private final FirebaseAuth auth;
    private final FirebaseDatabaseManager dbManager;

    private FirebaseAuthManager() {
        this.auth = FirebaseAuth.getInstance();
        this.dbManager = FirebaseDatabaseManager.getInstance();
    }

    public static synchronized FirebaseAuthManager getInstance() {
        if (instance == null) {
            instance = new FirebaseAuthManager();
        }
        return instance;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public String getUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getUserEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public String getUserName() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getDisplayName() : null;
    }

    public void login(String email, String password, AuthCallback callback) {
        if (TextUtils.isEmpty(email)) {
            callback.onError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            callback.onError("Password is required");
            return;
        }
        if (password.length() < 6) {
            callback.onError("Password must be at least 6 characters");
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Task<AuthResult> task = auth.signInWithEmailAndPassword(email, password);
                AuthResult result = Tasks.await(task);
                if (task.isSuccessful() && result != null && result.getUser() != null) {
                    FirebaseUser user = result.getUser();
                    callback.onSuccess(new User(user.getUid(), user.getEmail(), user.getDisplayName()));
                } else {
                    String errorMsg = task.getException() != null ?
                            task.getException().getLocalizedMessage() : "Authentication failed";
                    callback.onError(errorMsg);
                }
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Connection error");
            }
        });
    }

    public void register(String email, String password, String fullName, AuthCallback callback) {
        if (TextUtils.isEmpty(email)) {
            callback.onError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            callback.onError("Password is required");
            return;
        }
        if (password.length() < 6) {
            callback.onError("Password must be at least 6 characters");
            return;
        }
        if (TextUtils.isEmpty(fullName)) {
            callback.onError("Full name is required");
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Task<AuthResult> task = auth.createUserWithEmailAndPassword(email, password);
                AuthResult result = Tasks.await(task);
                if (task.isSuccessful() && result != null && result.getUser() != null) {
                    FirebaseUser firebaseUser = result.getUser();

                    UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build();
                    Task<Void> profileTask = firebaseUser.updateProfile(profileUpdates);
                    Tasks.await(profileTask);

                    User user = new User(firebaseUser.getUid(), firebaseUser.getEmail(), fullName);
                    dbManager.saveUser(user, null);
                    callback.onSuccess(user);
                } else {
                    String errorMsg = task.getException() != null ?
                            task.getException().getLocalizedMessage() : "Registration failed";
                    callback.onError(errorMsg);
                }
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Connection error");
            }
        });
    }

    public void logout() {
        auth.signOut();
    }

    public void resetPassword(String email, AuthCallback callback) {
        if (TextUtils.isEmpty(email)) {
            callback.onError("Email is required");
            return;
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Task<Void> task = auth.sendPasswordResetEmail(email);
                Tasks.await(task);
                if (task.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    String errorMsg = task.getException() != null ?
                            task.getException().getLocalizedMessage() : "Failed to send reset email";
                    callback.onError(errorMsg);
                }
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage() != null ? e.getLocalizedMessage() : "Connection error");
            }
        });
    }

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String error);
    }
}
