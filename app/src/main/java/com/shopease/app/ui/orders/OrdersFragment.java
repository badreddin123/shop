package com.shopease.app.ui.orders;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.OrderViewModel;

public class OrdersFragment extends Fragment {

    private OrderViewModel orderViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private RecyclerView ordersRecycler;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState;
    private TextView emptyText;
    private OrderAdapter orderAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_orders, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        observeViewModel();

        String userId = authRepository.getUserId();
        if (userId != null) {
            orderViewModel.setCurrentUserId(userId);
            orderViewModel.loadOrders();
        }
    }

    private void initViews(View view) {
        ordersRecycler = view.findViewById(R.id.ordersRecycler);
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        emptyState = view.findViewById(R.id.emptyState);
        emptyText = view.findViewById(R.id.emptyText);
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter(order -> {
            Bundle args = new Bundle();
            args.putString("orderId", order.getId());
            navController.navigate(R.id.action_ordersFragment_to_orderDetailFragment, args);
        });
        ordersRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        ordersRecycler.setAdapter(orderAdapter);
    }

    private void observeViewModel() {
        orderViewModel.getOrdersResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                ordersRecycler.setVisibility(View.GONE);
                emptyState.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                    ordersRecycler.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);
                    orderAdapter.submitList(resource.data);
                } else {
                    ordersRecycler.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                    if (resource.status == Resource.Status.ERROR) {
                        emptyText.setText("Could not load orders. Please try again.");
                    }
                }
            }
        });
    }
}
