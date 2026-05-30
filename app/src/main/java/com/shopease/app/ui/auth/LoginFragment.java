package com.shopease.app.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;
import com.shopease.app.R;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {

    private AuthViewModel authViewModel;
    private NavController navController;
    private TextInputEditText emailInput, passwordInput;
    private MaterialButton loginButton;
    private MaterialTextView registerLink, forgotPasswordLink;
    private View loadingOverlay;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        navController = Navigation.findNavController(view);

        initViews(view);
        setupClickListeners();
        observeViewModel();
        animateViews(view);
    }

    private void initViews(View view) {
        emailInput = view.findViewById(R.id.emailInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        loginButton = view.findViewById(R.id.loginButton);
        registerLink = view.findViewById(R.id.registerLink);
        forgotPasswordLink = view.findViewById(R.id.forgotPasswordLink);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> attemptLogin());

        registerLink.setOnClickListener(v ->
                navController.navigate(R.id.action_loginFragment_to_registerFragment));

        forgotPasswordLink.setOnClickListener(v -> {
            String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(getContext(), "Enter your email first", Toast.LENGTH_SHORT).show();
                emailInput.requestFocus();
                return;
            }
            authViewModel.resetPassword(email);
        });
    }

    private void attemptLogin() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            emailInput.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Minimum 6 characters");
            passwordInput.requestFocus();
            return;
        }

        authViewModel.login(email, password);
    }

    private void observeViewModel() {
        authViewModel.getLoginResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                loadingOverlay.setVisibility(View.VISIBLE);
                loginButton.setEnabled(false);
            } else {
                loadingOverlay.setVisibility(View.GONE);
                loginButton.setEnabled(true);

                if (resource.status == Resource.Status.SUCCESS) {
                    Toast.makeText(getContext(), "Welcome back!", Toast.LENGTH_SHORT).show();
                    navController.navigate(R.id.action_loginFragment_to_homeFragment);
                } else if (resource.status == Resource.Status.ERROR) {
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
                }
            }
        });

        authViewModel.getResetPasswordResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS) {
                Toast.makeText(getContext(), "Reset link sent to your email", Toast.LENGTH_LONG).show();
            } else if (resource.status == Resource.Status.ERROR) {
                Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void animateViews(View view) {
        View[] views = {
                view.findViewById(R.id.loginTitle),
                view.findViewById(R.id.emailLayout),
                view.findViewById(R.id.passwordLayout),
                view.findViewById(R.id.loginButton),
                view.findViewById(R.id.registerLink),
                view.findViewById(R.id.forgotPasswordLink)
        };

        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                views[i].setAlpha(0f);
                views[i].setTranslationY(40f);
                views[i].animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setStartDelay(200 + (i * 100L))
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start();
            }
        }
    }
}
