package com.shopease.app.ui.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.textview.MaterialTextView;
import com.shopease.app.R;
import com.shopease.app.data.model.Product;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProductListFragment extends Fragment {

    private ProductViewModel productViewModel;
    private NavController navController;
    private ShimmerFrameLayout shimmerContainer;
    private RecyclerView productRecycler;
    private MaterialTextView titleText, emptyText;
    private ProductListAdapter adapter;
    private String categoryId, categoryName;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryId = getArguments().getString("categoryId", "all");
            categoryName = getArguments().getString("categoryName", "All Products");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        navController = Navigation.findNavController(view);

        initViews(view);
        setupRecyclerView();
        observeViewModel();

        titleText.setText(categoryName);
        productViewModel.loadProductsByCategory(categoryId, categoryName);
    }

    private void initViews(View view) {
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        productRecycler = view.findViewById(R.id.productRecycler);
        titleText = view.findViewById(R.id.titleText);
        emptyText = view.findViewById(R.id.emptyText);
    }

    private void setupRecyclerView() {
        adapter = new ProductListAdapter(product -> {
            Bundle args = new Bundle();
            args.putInt("productId", product.getId());
            navController.navigate(R.id.action_productListFragment_to_productDetailFragment, args);
        });
        productRecycler.setLayoutManager(new GridLayoutManager(getContext(), 2));
        productRecycler.setAdapter(adapter);
    }

    private void observeViewModel() {
        productViewModel.getCategoryProducts().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                productRecycler.setVisibility(View.GONE);
                emptyText.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                    productRecycler.setVisibility(View.VISIBLE);
                    emptyText.setVisibility(View.GONE);
                    adapter.submitList(resource.data);
                } else {
                    productRecycler.setVisibility(View.GONE);
                    emptyText.setVisibility(View.VISIBLE);
                    if (resource.status == Resource.Status.ERROR) {
                        emptyText.setText(resource.message);
                    }
                }
            }
        });
    }
}
