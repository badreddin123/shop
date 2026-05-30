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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.shopease.app.R;
import com.shopease.app.data.model.Order;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.OrderViewModel;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class OrderDetailFragment extends Fragment {

    private OrderViewModel orderViewModel;
    private ShimmerFrameLayout shimmerContainer;
    private View contentContainer;
    private TextView orderIdText, dateText, statusText, subtotalText, deliveryText, totalText,
            addressText, paymentText, itemCountText;
    private RecyclerView itemsRecycler;
    private OrderDetailAdapter itemsAdapter;
    private String orderId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            orderId = getArguments().getString("orderId");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        orderViewModel = new ViewModelProvider(requireActivity()).get(OrderViewModel.class);

        initViews(view);
        setupRecyclerView();
        observeViewModel();

        if (orderId != null) {
            orderViewModel.loadOrderDetail(orderId);
        }
    }

    private void initViews(View view) {
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        contentContainer = view.findViewById(R.id.contentContainer);
        orderIdText = view.findViewById(R.id.orderIdText);
        dateText = view.findViewById(R.id.dateText);
        statusText = view.findViewById(R.id.statusText);
        subtotalText = view.findViewById(R.id.subtotalText);
        deliveryText = view.findViewById(R.id.deliveryText);
        totalText = view.findViewById(R.id.totalText);
        addressText = view.findViewById(R.id.addressText);
        paymentText = view.findViewById(R.id.paymentText);
        itemCountText = view.findViewById(R.id.itemCountText);
        itemsRecycler = view.findViewById(R.id.itemsRecycler);
    }

    private void setupRecyclerView() {
        itemsAdapter = new OrderDetailAdapter();
        itemsRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        itemsRecycler.setAdapter(itemsAdapter);
    }

    private void observeViewModel() {
        orderViewModel.getOrderDetailResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                contentContainer.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    contentContainer.setVisibility(View.VISIBLE);
                    bindOrder(resource.data);
                }
            }
        });
    }

    private void bindOrder(Order order) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault());

        orderIdText.setText(String.format("Order #%s", Order.formatId(order.getId())));
        dateText.setText(order.getCreatedAt() != null ? dateFormat.format(order.getCreatedAt()) : "");
        statusText.setText(order.getStatus());
        subtotalText.setText(order.getFormattedSubtotal());
        deliveryText.setText(order.getFormattedDeliveryFee());
        totalText.setText(order.getFormattedTotal());
        addressText.setText(order.getShippingAddress());
        paymentText.setText(order.getPaymentMethod());
        itemCountText.setText(String.format("%d item(s)", order.getItemCount()));

        itemsAdapter.submitList(order.getItems());
    }
}
