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

public class RegisterFragment extends Fragment {

    private AuthViewModel authViewModel;
    private NavController navController;
    private TextInputEditText nameInput, emailInput, passwordInput, confirmPasswordInput;
    private MaterialButton registerButton;
    private MaterialTextView loginLink;
    private View loadingOverlay;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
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
        nameInput = view.findViewById(R.id.nameInput);
        emailInput = view.findViewById(R.id.emailInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        confirmPasswordInput = view.findViewById(R.id.confirmPasswordInput);
        registerButton = view.findViewById(R.id.registerButton);
        loginLink = view.findViewById(R.id.loginLink);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
    }

    private void setupClickListeners() {
        registerButton.setOnClickListener(v -> attemptRegister());
        loginLink.setOnClickListener(v -> navController.popBackStack());
    }

    private void attemptRegister() {
        String name = nameInput.getText() != null ? nameInput.getText().toString().trim() : "";
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString().trim() : "";
        String confirmPassword = confirmPasswordInput.getText() != null ? confirmPasswordInput.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Full name is required");
            nameInput.requestFocus();
            return;
        }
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
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        authViewModel.register(email, password, name);
    }

    private void observeViewModel() {
        authViewModel.getRegisterResult().observe(getViewLifecycleOwner(), resource -> {
            if (!isAdded() || getContext() == null) return;

            if (resource.status == Resource.Status.LOADING) {
                loadingOverlay.setVisibility(View.VISIBLE);
                registerButton.setEnabled(false);
            } else {
                loadingOverlay.setVisibility(View.GONE);
                registerButton.setEnabled(true);

                if (resource.status == Resource.Status.SUCCESS) {
                    Toast.makeText(getContext(), "Account created! Welcome!", Toast.LENGTH_SHORT).show();
                    NavController nc = Navigation.findNavController(requireView());
                    nc.navigate(R.id.action_registerFragment_to_homeFragment);
                } else if (resource.status == Resource.Status.ERROR) {
                    String msg = resource.message != null ? resource.message : "Registration failed";
                    Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void animateViews(View view) {
        View[] views = {
                view.findViewById(R.id.registerTitle),
                view.findViewById(R.id.nameLayout),
                view.findViewById(R.id.emailLayout),
                view.findViewById(R.id.passwordLayout),
                view.findViewById(R.id.confirmPasswordLayout),
                view.findViewById(R.id.registerButton),
                view.findViewById(R.id.loginLink)
        };

        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                views[i].setAlpha(0f);
                views[i].setTranslationY(40f);
                views[i].animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setStartDelay(200 + (i * 80L))
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start();
            }
        }
    }
}
