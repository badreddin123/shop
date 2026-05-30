package com.shopease.app.ui.cart;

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
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.button.MaterialButton;
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.CartViewModel;

import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {

    private CartViewModel cartViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private RecyclerView cartRecycler;
    private View emptyCart, cartContent;
    private ShimmerFrameLayout shimmerContainer;
    private TextView subtotalText, deliveryText, totalText, cartCountText;
    private MaterialButton checkoutButton, startShoppingButton;
    private CartAdapter cartAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        if (authRepository.isLoggedIn()) {
            cartViewModel.setCurrentUserId(authRepository.getUserId());
            cartViewModel.loadCartItems();
            cartViewModel.loadCartTotal();
        }
    }

    private void initViews(View view) {
        cartRecycler = view.findViewById(R.id.cartRecycler);
        emptyCart = view.findViewById(R.id.emptyCart);
        cartContent = view.findViewById(R.id.cartContent);
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        subtotalText = view.findViewById(R.id.subtotalText);
        deliveryText = view.findViewById(R.id.deliveryText);
        totalText = view.findViewById(R.id.totalText);
        cartCountText = view.findViewById(R.id.cartCountText);
        checkoutButton = view.findViewById(R.id.checkoutButton);
        startShoppingButton = view.findViewById(R.id.startShoppingButton);
    }

    private void setupRecyclerView() {
        cartAdapter = new CartAdapter(
                (item, quantity) -> cartViewModel.updateQuantity(item.getProductId(), quantity),
                item -> cartViewModel.removeFromCart(item.getProductId())
        );
        cartRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        cartRecycler.setAdapter(cartAdapter);
    }

    private void setupClickListeners() {
        checkoutButton.setOnClickListener(v -> {
            List<CartItem> items = cartAdapter.getCurrentItems();
            if (items == null || items.isEmpty()) return;
            navController.navigate(R.id.action_cartFragment_to_checkoutFragment);
        });

        startShoppingButton.setOnClickListener(v ->
                navController.navigate(R.id.homeFragment));
    }

    private void observeViewModel() {
        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                cartContent.setVisibility(View.GONE);
                emptyCart.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                    cartContent.setVisibility(View.VISIBLE);
                    emptyCart.setVisibility(View.GONE);
                    cartAdapter.submitList(resource.data);
                    updateCartInfo(resource.data);
                } else {
                    cartContent.setVisibility(View.GONE);
                    emptyCart.setVisibility(View.VISIBLE);
                }
            }
        });

        cartViewModel.getCartTotal().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                updateTotalDisplay(resource.data);
            }
        });

        cartViewModel.getUpdateQuantityResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS) {
                cartViewModel.loadCartItems();
                cartViewModel.loadCartTotal();
            }
        });

        cartViewModel.getRemoveResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS) {
                Toast.makeText(getContext(), "Item removed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCartInfo(List<CartItem> items) {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        cartCountText.setText(String.format(Locale.getDefault(), "%d item(s)", count));
    }

    private void updateTotalDisplay(double subtotal) {
        subtotalText.setText(String.format("$%.2f", subtotal));
        double deliveryFee = subtotal >= Constants.FREE_DELIVERY_THRESHOLD ? 0 : Constants.STANDARD_DELIVERY_FEE;
        deliveryText.setText(deliveryFee == 0 ? "FREE" : String.format("$%.2f", deliveryFee));
        totalText.setText(String.format("$%.2f", subtotal + deliveryFee));
    }
}
