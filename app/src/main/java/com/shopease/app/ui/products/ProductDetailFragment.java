package com.shopease.app.ui.products;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.shopease.app.R;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.repository.AuthRepository;
import com.shopease.app.utils.Resource;
import com.shopease.app.viewmodel.CartViewModel;
import com.shopease.app.viewmodel.ProductViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProductDetailFragment extends Fragment {

    private ProductViewModel productViewModel;
    private CartViewModel cartViewModel;
    private NavController navController;
    private AuthRepository authRepository;

    private ImageView productImage;
    private TextView titleText, priceText, descriptionText, categoryText, ratingText, ratingCountText;
    private MaterialButton addToCartButton, buyNowButton;
    private FloatingActionButton favoriteButton;
    private LinearProgressIndicator progressIndicator;
    private NestedScrollView contentScroll;
    private RecyclerView relatedProductsRecycler;
    private ProductListAdapter relatedAdapter;

    private int productId;
    private Product currentProduct;
    private boolean isFavorite = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            productId = getArguments().getInt("productId");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_product_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        cartViewModel = new ViewModelProvider(requireActivity()).get(CartViewModel.class);
        navController = Navigation.findNavController(view);
        authRepository = AuthRepository.getInstance(requireContext());

        initViews(view);
        setupClickListeners();
        observeViewModel();

        productViewModel.loadProductDetail(productId);
    }

    private void initViews(View view) {
        productImage = view.findViewById(R.id.productImage);
        titleText = view.findViewById(R.id.titleText);
        priceText = view.findViewById(R.id.priceText);
        descriptionText = view.findViewById(R.id.descriptionText);
        categoryText = view.findViewById(R.id.categoryText);
        ratingText = view.findViewById(R.id.ratingText);
        ratingCountText = view.findViewById(R.id.ratingCountText);
        addToCartButton = view.findViewById(R.id.addToCartButton);
        buyNowButton = view.findViewById(R.id.buyNowButton);
        favoriteButton = view.findViewById(R.id.favoriteButton);
        progressIndicator = view.findViewById(R.id.progressIndicator);
        contentScroll = view.findViewById(R.id.contentScroll);
        relatedProductsRecycler = view.findViewById(R.id.relatedProductsRecycler);
        relatedAdapter = new ProductListAdapter(product -> {
            productId = product.getId();
            progressIndicator.setVisibility(View.VISIBLE);
            contentScroll.setVisibility(View.GONE);
            productViewModel.loadProductDetail(product.getId());
        });
        relatedProductsRecycler.setLayoutManager(new GridLayoutManager(getContext(), 2));
        relatedProductsRecycler.setAdapter(relatedAdapter);
        relatedProductsRecycler.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        addToCartButton.setOnClickListener(v -> {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
                return;
            }
            if (currentProduct != null) {
                CartItem item = new CartItem(
                        currentProduct.getId(),
                        currentProduct.getTitle(),
                        currentProduct.getPrice(),
                        currentProduct.getImage(),
                        1,
                        authRepository.getUserId()
                );
                cartViewModel.addToCart(item);
            }
        });

        buyNowButton.setOnClickListener(v -> {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
                return;
            }
            if (currentProduct != null) {
                CartItem item = new CartItem(
                        currentProduct.getId(),
                        currentProduct.getTitle(),
                        currentProduct.getPrice(),
                        currentProduct.getImage(),
                        1,
                        authRepository.getUserId()
                );
                cartViewModel.addToCart(item);
                navController.navigate(R.id.action_productDetailFragment_to_cartFragment);
            }
        });

        favoriteButton.setOnClickListener(v -> {
            if (!authRepository.isLoggedIn()) {
                navController.navigate(R.id.loginFragment);
                return;
            }
            productViewModel.toggleFavorite(productId);
        });
    }

    private void observeViewModel() {
        productViewModel.getProductDetail().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                progressIndicator.setVisibility(View.VISIBLE);
                contentScroll.setVisibility(View.GONE);
            } else {
                progressIndicator.setVisibility(View.GONE);
                contentScroll.setVisibility(View.VISIBLE);

                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    currentProduct = resource.data;
                    bindProduct(currentProduct);
                    if (currentProduct.getCategory() != null) {
                        productViewModel.loadProductsByCategory(currentProduct.getCategory(), currentProduct.getCategory());
                    }
                } else if (resource.status == Resource.Status.ERROR) {
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
                }
            }
        });

        cartViewModel.getAddToCartResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS) {
                Toast.makeText(getContext(), resource.message != null ? resource.message : "Added to cart!", Toast.LENGTH_SHORT).show();
            } else if (resource.status == Resource.Status.ERROR) {
                Toast.makeText(getContext(), resource.message, Toast.LENGTH_LONG).show();
            }
        });

        productViewModel.getToggleFavoriteResult().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                isFavorite = resource.data;
                updateFavoriteIcon();
            }
        });

        productViewModel.getCategoryProducts().observe(getViewLifecycleOwner(), resource -> {
            if (resource.status == Resource.Status.LOADING) {
                relatedProductsRecycler.setVisibility(View.GONE);
                return;
            }
            if (resource.status == Resource.Status.SUCCESS && resource.data != null && currentProduct != null) {
                String currentCategory = currentProduct.getCategory();
                if (!resource.data.isEmpty() && !resource.data.get(0).getCategory().equals(currentCategory)) {
                    return;
                }
                List<Product> related = new ArrayList<>();
                for (Product p : resource.data) {
                    if (p.getId() != productId) {
                        related.add(p);
                    }
                }
                relatedAdapter.submitList(related);
                relatedProductsRecycler.setVisibility(related.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void bindProduct(Product product) {
        titleText.setText(product.getTitle());
        priceText.setText(product.getFormattedPrice());
        descriptionText.setText(product.getDescription());
        categoryText.setText(product.getCategory());

        if (product.getRating() != null) {
            ratingText.setText(String.format("%.1f", product.getRating().getRate()));
            ratingCountText.setText("(" + product.getRating().getCount() + " reviews)");
        }

        Glide.with(requireContext())
                .load(product.getImage())
                .transform(new CenterCrop())
                .placeholder(com.shopease.app.R.drawable.ic_cart_badge)
                .into(productImage);

        isFavorite = product.isFavorite();
        updateFavoriteIcon();
    }

    private void updateFavoriteIcon() {
        favoriteButton.setImageResource(
                isFavorite ? R.drawable.ic_heart : R.drawable.ic_heart
        );
        if (isFavorite) {
            favoriteButton.setColorFilter(getResources().getColor(R.color.heart_red, null));
        } else {
            favoriteButton.setColorFilter(getResources().getColor(R.color.grey_400, null));
        }
    }
}
