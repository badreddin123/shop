package com.shopease.app.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import android.content.Intent;

import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.AuthViewModel;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFragment extends Fragment {

    private AuthViewModel authViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private CircleImageView profileImage;
    private TextView userNameText, userEmailText;
    private TextInputEditText fullNameInput, phoneInput, addressInput;
    private MaterialButton saveButton, signOutButton;
    private View ordersCard, favoritesCard, aboutCard, shareCard;
    private View loadingOverlay;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupClickListeners();
        observeViewModel();

        authViewModel.loadProfile();

        if (authRepository.isLoggedIn()) {
            userEmailText.setText(authRepository.getUserEmail());
            String name = authRepository.getUserName();
            if (name != null) {
                userNameText.setText(name);
                fullNameInput.setText(name);
            }
        }
    }

    private void initViews(View view) {
        profileImage = view.findViewById(R.id.profileImage);
        userNameText = view.findViewById(R.id.userNameText);
        userEmailText = view.findViewById(R.id.userEmailText);
        fullNameInput = view.findViewById(R.id.fullNameInput);
        phoneInput = view.findViewById(R.id.phoneInput);
        addressInput = view.findViewById(R.id.addressInput);
        saveButton = view.findViewById(R.id.saveButton);
        signOutButton = view.findViewById(R.id.signOutButton);
        ordersCard = view.findViewById(R.id.ordersCard);
        favoritesCard = view.findViewById(R.id.favoritesCard);
        aboutCard = view.findViewById(R.id.aboutCard);
        shareCard = view.findViewById(R.id.shareCard);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
    }

    private void setupClickListeners() {
        saveButton.setOnClickListener(v -> {
            String name = fullNameInput.getText() != null ? fullNameInput.getText().toString().trim() : "";
            String phone = phoneInput.getText() != null ? phoneInput.getText().toString().trim() : "";
            String address = addressInput.getText() != null ? addressInput.getText().toString().trim() : "";
            authViewModel.updateProfile(name, phone, address);
        });

        signOutButton.setOnClickListener(v -> {
            authViewModel.logout();
            navController.navigate(R.id.action_profileFragment_to_loginFragment);
        });

        ordersCard.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_ordersFragment));

        favoritesCard.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_favoritesFragment));

        aboutCard.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_aboutFragment));

        shareCard.setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out ShopEase - the best shopping app!");
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void observeViewModel() {
        authViewModel.getProfileResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                userNameText.setText(resource.data.getFullName());
                userEmailText.setText(resource.data.getEmail());
                fullNameInput.setText(resource.data.getFullName());
                phoneInput.setText(resource.data.getPhone());
                addressInput.setText(resource.data.getAddress());

                if (resource.data.getPhotoUrl() != null) {
                    Glide.with(this)
                            .load(resource.data.getPhotoUrl())
                            .into(profileImage);
                }
            }
        });

        authViewModel.getUpdateProfileResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                loadingOverlay.setVisibility(View.VISIBLE);
            } else {
                loadingOverlay.setVisibility(View.GONE);
                if (resource.status == Resource.Status.SUCCESS) {
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();
                } else if (resource.status == Resource.Status.ERROR) {
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
