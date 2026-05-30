package com.shopease.app.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity(tableName = "orders")
public class Order {
    @PrimaryKey
    @NonNull
    private String id;
    private String userId;
    private List<CartItem> items;
    private double subtotal;
    private double deliveryFee;
    private double total;
    private String status;
    private String shippingAddress;
    private String paymentMethod;
    private Date createdAt;
    private Date updatedAt;

    public Order() {
        this.id = UUID.randomUUID().toString();
        this.items = new ArrayList<>();
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.status = "Pending";
    }

    @Ignore
    public Order(String userId, List<CartItem> items, double subtotal, double deliveryFee, String shippingAddress, String paymentMethod) {
        this();
        this.userId = userId;
        this.items = items;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.total = subtotal + deliveryFee;
        this.shippingAddress = shippingAddress;
        this.paymentMethod = paymentMethod;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items != null ? items : new ArrayList<>(); }
    public void setItems(List<CartItem> items) { this.items = items != null ? items : new ArrayList<>(); }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status != null ? status : "Pending"; }
    public void setStatus(String status) { this.status = status; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public int getItemCount() {
        int count = 0;
        List<CartItem> itemList = getItems();
        for (CartItem item : itemList) {
            count += item.getQuantity();
        }
        return count;
    }

    public String getFormattedSubtotal() { return String.format("$%.2f", subtotal); }
    public String getFormattedDeliveryFee() { return String.format("$%.2f", deliveryFee); }
    public String getFormattedTotal() { return String.format("$%.2f", total); }

    public static String formatId(String id) {
        if (id == null || id.length() < 8) return id;
        return id.substring(0, 8).toUpperCase();
    }

    public enum Status {
        PENDING("Pending"),
        CONFIRMED("Confirmed"),
        SHIPPED("Shipped"),
        DELIVERED("Delivered"),
        CANCELLED("Cancelled");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
