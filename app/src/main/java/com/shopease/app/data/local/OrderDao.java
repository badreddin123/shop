package com.shopease.app.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.shopease.app.data.model.Order;

import java.util.List;

@Dao
public interface OrderDao {

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    List<Order> getOrders(String userId);

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    Order getOrder(String orderId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Order> orders);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Order order);

    @Query("DELETE FROM orders WHERE id = :orderId")
    void deleteById(String orderId);

    @Query("DELETE FROM orders")
    void deleteAll();
}
