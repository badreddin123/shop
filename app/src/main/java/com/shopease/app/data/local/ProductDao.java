package com.shopease.app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.shopease.app.data.model.Product;

import java.util.List;

@Dao
public interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id ASC")
    List<Product> getAllProducts();

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    Product getProductById(int productId);

    @Query("SELECT * FROM products WHERE category = :category ORDER BY id ASC")
    List<Product> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    List<Product> searchProducts(String query);

    @Query("SELECT * FROM products WHERE isFavorite = 1")
    List<Product> getFavoriteProducts();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Product> products);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    @Update
    void update(Product product);

    @Query("UPDATE products SET isFavorite = :isFavorite WHERE id = :productId")
    void setFavorite(int productId, boolean isFavorite);

    @Query("DELETE FROM products")
    void deleteAll();

    @Query("DELETE FROM products WHERE id = :productId")
    void deleteById(int productId);

    @Query("SELECT COUNT(*) FROM products")
    int getCount();
}
