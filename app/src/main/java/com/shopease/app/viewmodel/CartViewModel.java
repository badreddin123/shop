package com.shopease.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.repository.CartRepository;
import com.shopease.app.utils.Resource;

import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private final CartRepository cartRepository;
    private final MutableLiveData<Resource<List<CartItem>>> cartItems = new MutableLiveData<>();
    private final MutableLiveData<Resource<Integer>> cartCount = new MutableLiveData<>();
    private final MutableLiveData<Resource<Double>> cartTotal = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> addToCartResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> updateQuantityResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> removeResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> clearResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> inCartCheck = new MutableLiveData<>();

    private String currentUserId;

    public CartViewModel(@NonNull Application application) {
        super(application);
        this.cartRepository = CartRepository.getInstance(application);
    }

    public LiveData<Resource<List<CartItem>>> getCartItems() { return cartItems; }
    public LiveData<Resource<Integer>> getCartCount() { return cartCount; }
    public LiveData<Resource<Double>> getCartTotal() { return cartTotal; }
    public LiveData<Resource<Void>> getAddToCartResult() { return addToCartResult; }
    public LiveData<Resource<Void>> getUpdateQuantityResult() { return updateQuantityResult; }
    public LiveData<Resource<Void>> getRemoveResult() { return removeResult; }
    public LiveData<Resource<Void>> getClearResult() { return clearResult; }
    public LiveData<Resource<Boolean>> getInCartCheck() { return inCartCheck; }

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    public void loadCartItems() {
        if (currentUserId == null) return;
        cartItems.setValue(Resource.loading());
        LiveData<Resource<List<CartItem>>> result = cartRepository.getCartItems(currentUserId);
        result.observeForever(cartItems::setValue);
    }

    public void loadCartCount() {
        if (currentUserId == null) return;
        LiveData<Resource<Integer>> result = cartRepository.getCartCount(currentUserId);
        result.observeForever(cartCount::setValue);
    }

    public void loadCartTotal() {
        if (currentUserId == null) return;
        LiveData<Resource<Double>> result = cartRepository.getCartTotal(currentUserId);
        result.observeForever(cartTotal::setValue);
    }

    public void addToCart(CartItem item) {
        if (currentUserId == null) return;
        item.setUserId(currentUserId);
        addToCartResult.setValue(Resource.loading());
        LiveData<Resource<Void>> result = cartRepository.addToCart(item);
        result.observeForever(addToCartResult::setValue);
        loadCartCount();
    }

    public void updateQuantity(int productId, int quantity) {
        if (currentUserId == null) return;
        LiveData<Resource<Void>> result = cartRepository.updateQuantity(productId, quantity, currentUserId);
        result.observeForever(updateQuantityResult::setValue);
        loadCartTotal();
        loadCartCount();
    }

    public void removeFromCart(int productId) {
        if (currentUserId == null) return;
        LiveData<Resource<Void>> result = cartRepository.removeFromCart(productId, currentUserId);
        result.observeForever(removeResult::setValue);
        loadCartItems();
        loadCartCount();
    }

    public void clearCart() {
        if (currentUserId == null) return;
        LiveData<Resource<Void>> result = cartRepository.clearCart(currentUserId);
        result.observeForever(clearResult::setValue);
    }

    public void checkInCart(int productId) {
        if (currentUserId == null) return;
        LiveData<Resource<Boolean>> result = cartRepository.isInCart(productId, currentUserId);
        result.observeForever(inCartCheck::setValue);
    }
}
