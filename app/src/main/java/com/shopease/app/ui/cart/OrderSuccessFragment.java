package com.shopease.app.ui.cart;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;

public class OrderSuccessFragment extends Fragment {

    private NavController navController;
    private LottieAnimationView lottieView;
    private MaterialButton continueShoppingButton, viewOrderButton;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_success, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        navController = Navigation.findNavController(view);

        lottieView = view.findViewById(R.id.lottieSuccess);
        continueShoppingButton = view.findViewById(R.id.continueShoppingButton);
        viewOrderButton = view.findViewById(R.id.viewOrderButton);

        lottieView.playAnimation();

        continueShoppingButton.setOnClickListener(v ->
                navController.navigate(R.id.action_orderSuccessFragment_to_homeFragment));

        viewOrderButton.setOnClickListener(v ->
                navController.navigate(R.id.action_orderSuccessFragment_to_ordersFragment));
    }
}
