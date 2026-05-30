package com.shopease.app.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.shopease.app.data.model.CartItem;

import java.util.List;

@Dao
public interface CartItemDao {
    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    List<CartItem> getCartItems(String userId);

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND userId = :userId LIMIT 1")
    CartItem getCartItem(int productId, String userId);

    @Query("SELECT COUNT(*) FROM cart_items WHERE userId = :userId")
    int getCartCount(String userId);

    @Query("SELECT SUM(price * quantity) FROM cart_items WHERE userId = :userId")
    Double getCartTotal(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CartItem item);

    @Update
    void update(CartItem item);

    @Delete
    void delete(CartItem item);

    @Query("DELETE FROM cart_items WHERE productId = :productId AND userId = :userId")
    void deleteByProductId(int productId, String userId);

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    void clearCart(String userId);

    @Query("UPDATE cart_items SET quantity = :quantity WHERE productId = :productId AND userId = :userId")
    void updateQuantity(int productId, int quantity, String userId);

    @Query("SELECT COUNT(*) FROM cart_items WHERE userId = :userId AND productId = :productId")
    int exists(int productId, String userId);
}
