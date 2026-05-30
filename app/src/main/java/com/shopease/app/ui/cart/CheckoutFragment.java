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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.CartViewModel;
import com.shopease.app.viewmodel.OrderViewModel;

import java.util.List;

public class CheckoutFragment extends Fragment {

    private CartViewModel cartViewModel;
    private OrderViewModel orderViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private TextInputEditText addressInput, nameInput, phoneInput;
    private TextView subtotalText, deliveryText, totalText;
    private MaterialButton placeOrderButton;
    private View loadingOverlay;
    private RecyclerView checkoutItemsRecycler;
    private CheckoutItemAdapter checkoutItemAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_checkout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupClickListeners();
        observeViewModel();

        cartViewModel.loadCartTotal();
        cartViewModel.loadCartItems();

        String userId = authRepository.getUserId();
        if (userId != null) {
            cartViewModel.setCurrentUserId(userId);
            orderViewModel.setCurrentUserId(userId);
        }
    }

    private void initViews(View view) {
        addressInput = view.findViewById(R.id.addressInput);
        nameInput = view.findViewById(R.id.nameInput);
        phoneInput = view.findViewById(R.id.phoneInput);
        subtotalText = view.findViewById(R.id.subtotalText);
        deliveryText = view.findViewById(R.id.deliveryText);
        totalText = view.findViewById(R.id.totalText);
        placeOrderButton = view.findViewById(R.id.placeOrderButton);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        checkoutItemsRecycler = view.findViewById(R.id.checkoutItemsRecycler);

        checkoutItemAdapter = new CheckoutItemAdapter();
        checkoutItemsRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        checkoutItemsRecycler.setAdapter(checkoutItemAdapter);

        if (authRepository.isLoggedIn()) {
            nameInput.setText(authRepository.getUserName());
        }
    }

    private void setupClickListeners() {
        placeOrderButton.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {
        String address = addressInput.getText() != null ? addressInput.getText().toString().trim() : "";
        String name = nameInput.getText() != null ? nameInput.getText().toString().trim() : "";
        String phone = phoneInput.getText() != null ? phoneInput.getText().toString().trim() : "";

        if (name.isEmpty()) {
            nameInput.setError("Name is required");
            return;
        }
        if (phone.isEmpty()) {
            phoneInput.setError("Phone is required");
            return;
        }
        if (address.isEmpty()) {
            addressInput.setError("Address is required");
            return;
        }

        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                List<CartItem> items = resource.data;
                double subtotal = 0;
                for (CartItem item : items) {
                    subtotal += item.getTotalPrice();
                }
                double deliveryFee = subtotal >= Constants.FREE_DELIVERY_THRESHOLD ? 0 : Constants.STANDARD_DELIVERY_FEE;

                Order order = new Order(
                        authRepository.getUserId(),
                        items,
                        subtotal,
                        deliveryFee,
                        address,
                        "Cash on Delivery"
                );

                orderViewModel.createOrder(order);
            }
        });
    }

    private void observeViewModel() {
        cartViewModel.getCartItems().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                checkoutItemAdapter.submitList(resource.data);
            }
        });

        cartViewModel.getCartTotal().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                double subtotal = resource.data;
                subtotalText.setText(String.format("$%.2f", subtotal));
                double deliveryFee = subtotal >= Constants.FREE_DELIVERY_THRESHOLD ? 0 : Constants.STANDARD_DELIVERY_FEE;
                deliveryText.setText(deliveryFee == 0 ? "FREE" : String.format("$%.2f", deliveryFee));
                totalText.setText(String.format("$%.2f", subtotal + deliveryFee));
            }
        });

        orderViewModel.getCreateOrderResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                loadingOverlay.setVisibility(View.VISIBLE);
                placeOrderButton.setEnabled(false);
            } else {
                loadingOverlay.setVisibility(View.GONE);
                placeOrderButton.setEnabled(true);

                if (resource.status == Resource.Status.SUCCESS) {
                    cartViewModel.clearCart();
                    navController.navigate(R.id.action_checkoutFragment_to_orderSuccessFragment);
                } else if (resource.status == Resource.Status.ERROR) {
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
