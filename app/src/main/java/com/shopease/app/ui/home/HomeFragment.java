package com.shopease.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ActionTypes;
import com.denzcoskun.imageslider.constants.AnimationTypes;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.card.MaterialCardView;
import com.shopease.app.R;
import com.shopease.app.data.model.Category;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.CartViewModel;
import com.shopease.app.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private ImageSlider imageSlider;
    private ShimmerFrameLayout shimmerContainer;
    private View contentContainer;
    private RecyclerView categoryRecycler, productRecycler;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;
    private View searchBar;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupRecyclerViews();
        setupImageSlider();
        setupClickListeners();
        observeViewModel();
        animateViews(view);

        String userId = authRepository.getUserId();
        if (userId != null) {
            productViewModel.setCurrentUserId(userId);
            cartViewModel.setCurrentUserId(userId);
            cartViewModel.loadCartCount();
        }

        productViewModel.loadAllProducts();
    }

    private void initViews(View view) {
        imageSlider = view.findViewById(R.id.imageSlider);
        shimmerContainer = view.findViewById(R.id.shimmerContainer);
        contentContainer = view.findViewById(R.id.contentContainer);
        categoryRecycler = view.findViewById(R.id.categoryRecycler);
        productRecycler = view.findViewById(R.id.productRecycler);
        searchBar = view.findViewById(R.id.searchBar);
    }

    private void setupRecyclerViews() {
        categoryAdapter = new CategoryAdapter(category -> {
            Bundle args = new Bundle();
            args.putString("categoryId", category.getId());
            args.putString("categoryName", category.getName());
            navController.navigate(R.id.action_homeFragment_to_productListFragment, args);
        });
        categoryRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        categoryRecycler.setAdapter(categoryAdapter);
        categoryAdapter.submitList(Category.getDefaultCategories());

        productAdapter = new ProductAdapter(product -> {
            Bundle args = new Bundle();
            args.putInt("productId", product.getId());
            navController.navigate(R.id.action_homeFragment_to_productDetailFragment, args);
        });
        productRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        productRecycler.setAdapter(productAdapter);
    }

    private void setupImageSlider() {
        List<SlideModel> slides = new ArrayList<>();
        slides.add(new SlideModel("https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=1200", "Summer Sale - Up to 50% Off!", ScaleTypes.CENTER_CROP));
        slides.add(new SlideModel("https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=1200", "New Collection Arrived", ScaleTypes.CENTER_CROP));
        slides.add(new SlideModel("https://images.unsplash.com/photo-1483985988355-763728e1935b?w=1200", "Free Shipping on Orders $50+", ScaleTypes.CENTER_CROP));

        imageSlider.setImageList(slides);
        imageSlider.setSlideAnimation(AnimationTypes.ZOOM_OUT);
        imageSlider.startSliding(4000);
    }

    private void setupClickListeners() {
        searchBar.setOnClickListener(v ->
                navController.navigate(R.id.action_homeFragment_to_searchFragment));

        requireView().findViewById(R.id.viewAllProducts).setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putString("categoryId", "all");
            args.putString("categoryName", "All Products");
            navController.navigate(R.id.action_homeFragment_to_productListFragment, args);
        });
    }

    private void observeViewModel() {
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                shimmerContainer.setVisibility(View.VISIBLE);
                shimmerContainer.startShimmer();
                contentContainer.setVisibility(View.GONE);
            } else {
                shimmerContainer.stopShimmer();
                shimmerContainer.setVisibility(View.GONE);
                contentContainer.setVisibility(View.VISIBLE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    productAdapter.submitList(resource.data);
                }
            }
        });

        cartViewModel.getCartCount().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                if (getActivity() instanceof com.shopease.app.ui.MainActivity) {
                    ((com.shopease.app.ui.MainActivity) getActivity()).updateCartBadge(resource.data);
                }
            }
        });
    }

    private void animateViews(View view) {
        View[] views = {
                view.findViewById(R.id.searchBar),
                view.findViewById(R.id.categorySection),
                view.findViewById(R.id.productsSection)
        };

        for (int i = 0; i < views.length; i++) {
            if (views[i] != null) {
                views[i].setAlpha(0f);
                views[i].setTranslationY(30f);
                views[i].animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setStartDelay(300 + (i * 150L))
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .start();
            }
        }
    }
}
