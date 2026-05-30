package com.shopease.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.local.AppDatabase;
import com.shopease.app.data.local.CartItemDao;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.utils.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CartRepository {
    private static CartRepository instance;
    private final CartItemDao cartItemDao;
    private final ExecutorService executor;

    private CartRepository(Context context) {
        this.cartItemDao = AppDatabase.getInstance(context).cartItemDao();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized CartRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CartRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<Resource<List<CartItem>>> getCartItems(String userId) {
        MutableLiveData<Resource<List<CartItem>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        executor.execute(() -> {
            List<CartItem> items = cartItemDao.getCartItems(userId);
            result.postValue(Resource.success(items));
        });

        return result;
    }

    public LiveData<Resource<Integer>> getCartCount(String userId) {
        MutableLiveData<Resource<Integer>> result = new MutableLiveData<>();
        executor.execute(() -> {
            int count = cartItemDao.getCartCount(userId);
            result.postValue(Resource.success(count));
        });
        return result;
    }

    public LiveData<Resource<Double>> getCartTotal(String userId) {
        MutableLiveData<Resource<Double>> result = new MutableLiveData<>();
        executor.execute(() -> {
            Double total = cartItemDao.getCartTotal(userId);
            result.postValue(Resource.success(total != null ? total : 0.0));
        });
        return result;
    }

    public LiveData<Resource<Void>> addToCart(CartItem item) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        executor.execute(() -> {
            CartItem existing = cartItemDao.getCartItem(item.getProductId(), item.getUserId());
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + item.getQuantity());
                cartItemDao.update(existing);
            } else {
                cartItemDao.insert(item);
            }
            result.postValue(Resource.success(null, "Added to cart"));
        });

        return result;
    }

    public LiveData<Resource<Void>> updateQuantity(int productId, int quantity, String userId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        executor.execute(() -> {
            if (quantity <= 0) {
                cartItemDao.deleteByProductId(productId, userId);
            } else {
                cartItemDao.updateQuantity(productId, quantity, userId);
            }
            result.postValue(Resource.success(null));
        });
        return result;
    }

    public LiveData<Resource<Void>> removeFromCart(int productId, String userId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        executor.execute(() -> {
            cartItemDao.deleteByProductId(productId, userId);
            result.postValue(Resource.success(null, "Item removed from cart"));
        });
        return result;
    }

    public LiveData<Resource<Void>> clearCart(String userId) {
        MutableLiveData<Resource<Void>> result = new MutableLiveData<>();
        executor.execute(() -> {
            cartItemDao.clearCart(userId);
            result.postValue(Resource.success(null));
        });
        return result;
    }

    public LiveData<Resource<Boolean>> isInCart(int productId, String userId) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        executor.execute(() -> {
            int count = cartItemDao.exists(productId, userId);
            result.postValue(Resource.success(count > 0));
        });
        return result;
    }
}
