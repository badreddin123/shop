package com.shopease.app.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.util.Objects;

@Entity(tableName = "cart_items")
public class CartItem {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int productId;
    private String title;
    private double price;
    private String image;
    private int quantity;
    private String userId;

    public CartItem() {}

    @Ignore
    public CartItem(int productId, String title, double price, String image, int quantity, String userId) {
        this.productId = productId;
        this.title = title;
        this.price = price;
        this.image = image;
        this.quantity = quantity;
        this.userId = userId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getTotalPrice() {
        return price * quantity;
    }

    public String getFormattedTotalPrice() {
        return String.format("$%.2f", getTotalPrice());
    }

    public String getFormattedPrice() {
        return String.format("$%.2f", price);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CartItem)) return false;
        CartItem cartItem = (CartItem) o;
        return productId == cartItem.productId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }
}
