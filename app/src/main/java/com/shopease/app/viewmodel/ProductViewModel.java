package com.shopease.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.model.Product;
import com.shopease.app.data.repository.ProductRepository;
import com.shopease.app.utils.Resource;

import java.util.List;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository productRepository;
    private final MutableLiveData<Resource<List<Product>>> allProducts = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Product>>> categoryProducts = new MutableLiveData<>();
    private final MutableLiveData<Resource<Product>> productDetail = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Product>>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Product>>> favoriteProducts = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> toggleFavoriteResult = new MutableLiveData<>();

    private String currentUserId;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        this.productRepository = ProductRepository.getInstance(application);
    }

    public LiveData<Resource<List<Product>>> getAllProducts() { return allProducts; }
    public LiveData<Resource<List<Product>>> getCategoryProducts() { return categoryProducts; }
    public LiveData<Resource<Product>> getProductDetail() { return productDetail; }
    public LiveData<Resource<List<Product>>> getSearchResults() { return searchResults; }
    public LiveData<Resource<List<Product>>> getFavoriteProducts() { return favoriteProducts; }
    public LiveData<Resource<Boolean>> getToggleFavoriteResult() { return toggleFavoriteResult; }

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    public void loadAllProducts() {
        allProducts.setValue(Resource.loading());
        LiveData<Resource<List<Product>>> result = productRepository.getAllProducts();
        result.observeForever(allProducts::setValue);
    }

    public void loadProductsByCategory(String category, String categoryName) {
        categoryProducts.setValue(Resource.loading());
        LiveData<Resource<List<Product>>> result = productRepository.getProductsByCategory(category);
        result.observeForever(categoryProducts::setValue);
    }

    public void loadProductDetail(int productId) {
        productDetail.setValue(Resource.loading());
        LiveData<Resource<Product>> result = productRepository.getProductById(productId);
        result.observeForever(productDetail::setValue);
    }

    public void searchProducts(String query) {
        searchResults.setValue(Resource.loading());
        LiveData<Resource<List<Product>>> result = productRepository.searchProducts(query);
        result.observeForever(searchResults::setValue);
    }

    public void loadFavoriteProducts() {
        if (currentUserId == null) {
            favoriteProducts.setValue(Resource.error("User not logged in"));
            return;
        }
        favoriteProducts.setValue(Resource.loading());
        LiveData<Resource<List<Product>>> result = productRepository.getFavoriteProducts(currentUserId);
        result.observeForever(favoriteProducts::setValue);
    }

    public void toggleFavorite(int productId) {
        if (currentUserId == null) return;
        toggleFavoriteResult.setValue(Resource.loading());
        LiveData<Resource<Boolean>> result = productRepository.toggleFavorite(currentUserId, productId);
        result.observeForever(toggleFavoriteResult::setValue);
    }
}
