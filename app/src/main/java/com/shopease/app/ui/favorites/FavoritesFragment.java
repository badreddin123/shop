package com.shopease.app.ui.favorites;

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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.shopease.app.R;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.ui.products.ProductListAdapter;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.ProductViewModel;

public class FavoritesFragment extends Fragment {

    private ProductViewModel productViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private RecyclerView favoritesRecycler;
    private ShimmerFrameLayout shimmerContainer;
    private View emptyState, contentContainer;
    private ProductListAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupRecyclerView();
        observeViewModel();

        String userId = authRepository.getUserId();
        if (userId != null) {
            productViewModel.setCurrentUserId(userId);
            productViewModel.loadFavoriteProducts();
        }
    }

    private void initViews(View view) {
        favoritesRecycler = view.findViewById(R.id.favoritesRecycler);
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        emptyState = view.findViewById(R.id.emptyState);
        contentContainer = view.findViewById(R.id.contentContainer);
    }

    private void setupRecyclerView() {
        adapter = new ProductListAdapter(product -> {
            Bundle args = new Bundle();
            args.putInt("productId", product.getId());
            navController.navigate(R.id.action_favoritesFragment_to_productDetailFragment, args);
        });
        favoritesRecycler.setLayoutManager(new GridLayoutManager(getContext(), 2));
        favoritesRecycler.setAdapter(adapter);
    }

    private void observeViewModel() {
        productViewModel.getFavoriteProducts().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                contentContainer.setVisibility(View.GONE);
                emptyState.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                    contentContainer.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);
                    adapter.submitList(resource.data);
                } else {
                    contentContainer.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}
