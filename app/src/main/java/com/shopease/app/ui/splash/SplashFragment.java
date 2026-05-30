package com.shopease.app.ui.splash;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.airbnb.lottie.LottieAnimationView;
import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;

public class SplashFragment extends Fragment {

    private LottieAnimationView lottieView;
    private AuthRepository authRepository;
    private boolean navigated = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authRepository = AuthRepository.getInstance(requireContext());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_splash, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        lottieView = view.findViewById(R.id.lottieSplash);

        lottieView.playAnimation();
        lottieView.addAnimatorListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                navigateToNext();
            }
        });

        animateViews(view);
    }

    private void animateViews(View view) {
        View logoContainer = view.findViewById(R.id.logoContainer);
        View tagline = view.findViewById(R.id.taglineText);

        logoContainer.setAlpha(0f);
        logoContainer.setTranslationY(50f);
        tagline.setAlpha(0f);
        tagline.setTranslationY(30f);

        logoContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(800)
                .setStartDelay(200)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        tagline.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(600)
                .setStartDelay(600)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
    }

    private void navigateToNext() {
        if (navigated) return;
        navigated = true;
        NavController navController = Navigation.findNavController(requireView());
        if (authRepository.isLoggedIn()) {
            navController.navigate(R.id.action_splashFragment_to_homeFragment);
        } else {
            navController.navigate(R.id.action_splashFragment_to_loginFragment);
        }
    }
}
