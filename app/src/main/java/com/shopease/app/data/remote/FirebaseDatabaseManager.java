package com.shopease.app.data.remote;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.shopease.app.data.model.CartItem;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.model.Product;
import com.shopease.app.data.model.User;
import com.shopease.app.utils.Constants;
import com.shopease.app.utils.Resource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FirebaseDatabaseManager {
    private static FirebaseDatabaseManager instance;
    private final FirebaseFirestore db;
    private final ExecutorService executor;

    private FirebaseDatabaseManager() {
        this.db = FirebaseFirestore.getInstance();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized FirebaseDatabaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseDatabaseManager();
        }
        return instance;
    }

    // ========== USER OPERATIONS ==========

    public void saveUser(User user, DatabaseCallback<Void> callback) {
        executor.execute(() -> {
            try {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("fullName", user.getFullName());
                userMap.put("email", user.getEmail());
                userMap.put("phone", user.getPhone());
                userMap.put("address", user.getAddress());
                userMap.put("photoUrl", user.getPhotoUrl());
                userMap.put("createdAt", user.getCreatedAt());

                Task<Void> task = db.collection(Constants.FIREBASE_USERS_COLLECTION)
                        .document(user.getId())
                        .set(userMap);
                Tasks.await(task);
                if (callback != null) {
                    if (task.isSuccessful()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(task.getException() != null ? task.getException().getLocalizedMessage() : "Failed to save user");
                    }
                }
            } catch (Exception e) {
                if (callback != null) callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void getUser(String userId, DatabaseCallback<User> callback) {
        executor.execute(() -> {
            try {
                Task<DocumentSnapshot> task = db.collection(Constants.FIREBASE_USERS_COLLECTION)
                        .document(userId)
                        .get();
                DocumentSnapshot doc = Tasks.await(task);
                if (task.isSuccessful() && doc.exists()) {
                    User user = new User();
                    user.setId(doc.getId());
                    user.setFullName(doc.getString("fullName"));
                    user.setEmail(doc.getString("email"));
                    user.setPhone(doc.getString("phone"));
                    user.setAddress(doc.getString("address"));
                    user.setPhotoUrl(doc.getString("photoUrl"));
                    if (doc.contains("createdAt")) {
                        user.setCreatedAt(doc.getLong("createdAt"));
                    }
                    callback.onSuccess(user);
                } else {
                    callback.onError("User not found");
                }
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void updateUser(String userId, Map<String, Object> updates, DatabaseCallback<Void> callback) {
        executor.execute(() -> {
            try {
                Task<Void> task = db.collection(Constants.FIREBASE_USERS_COLLECTION)
                        .document(userId)
                        .update(updates);
                Tasks.await(task);
                if (callback != null) {
                    if (task.isSuccessful()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError(task.getException() != null ? task.getException().getLocalizedMessage() : "Update failed");
                    }
                }
            } catch (Exception e) {
                if (callback != null) callback.onError(e.getLocalizedMessage());
            }
        });
    }

    // ========== ORDER OPERATIONS ==========

    public void saveOrder(Order order, DatabaseCallback<String> callback) {
        executor.execute(() -> {
            try {
                Map<String, Object> orderMap = new HashMap<>();
                orderMap.put("userId", order.getUserId());
                orderMap.put("items", order.getItems());
                orderMap.put("subtotal", order.getSubtotal());
                orderMap.put("deliveryFee", order.getDeliveryFee());
                orderMap.put("total", order.getTotal());
                orderMap.put("status", order.getStatus());
                orderMap.put("shippingAddress", order.getShippingAddress());
                orderMap.put("paymentMethod", order.getPaymentMethod());
                orderMap.put("createdAt", order.getCreatedAt());
                orderMap.put("updatedAt", order.getUpdatedAt());

                Task<DocumentReference> task = db.collection(Constants.FIREBASE_ORDERS_COLLECTION)
                        .add(orderMap);
                DocumentReference docRef = Tasks.await(task);
                if (task.isSuccessful() && docRef != null) {
                    if (callback != null) callback.onSuccess(docRef.getId());
                } else {
                    if (callback != null) callback.onError("Failed to create order");
                }
            } catch (Exception e) {
                if (callback != null) callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void getOrders(String userId, DatabaseCallback<List<Order>> callback) {
        executor.execute(() -> {
            try {
                Task<QuerySnapshot> task = db.collection(Constants.FIREBASE_ORDERS_COLLECTION)
                        .whereEqualTo("userId", userId)
                        .get();
                QuerySnapshot snapshots = Tasks.await(task);
                List<Order> orders = new ArrayList<>();
                if (task.isSuccessful() && snapshots != null) {
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Order order = doc.toObject(Order.class);
                        if (order != null) {
                            order.setId(doc.getId());
                            orders.add(order);
                        }
                    }
                    orders.sort((a, b) -> Long.compare(
                            b.getCreatedAt() != null ? b.getCreatedAt().getTime() : 0,
                            a.getCreatedAt() != null ? a.getCreatedAt().getTime() : 0
                    ));
                }
                callback.onSuccess(orders);
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void getOrder(String orderId, DatabaseCallback<Order> callback) {
        executor.execute(() -> {
            try {
                Task<DocumentSnapshot> task = db.collection(Constants.FIREBASE_ORDERS_COLLECTION)
                        .document(orderId)
                        .get();
                DocumentSnapshot doc = Tasks.await(task);
                if (task.isSuccessful() && doc.exists()) {
                    Order order = doc.toObject(Order.class);
                    if (order != null) {
                        order.setId(doc.getId());
                        callback.onSuccess(order);
                    } else {
                        callback.onError("Failed to parse order");
                    }
                } else {
                    callback.onError("Order not found");
                }
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void updateOrderStatus(String orderId, String status, DatabaseCallback<Void> callback) {
        executor.execute(() -> {
            try {
                Task<Void> task = db.collection(Constants.FIREBASE_ORDERS_COLLECTION)
                        .document(orderId)
                        .update("status", status, "updatedAt", new java.util.Date());
                Tasks.await(task);
                if (callback != null) {
                    if (task.isSuccessful()) {
                        callback.onSuccess(null);
                    } else {
                        callback.onError("Status update failed");
                    }
                }
            } catch (Exception e) {
                if (callback != null) callback.onError(e.getLocalizedMessage());
            }
        });
    }

    // ========== FAVORITES ==========

    public void toggleFavorite(String userId, int productId, DatabaseCallback<Boolean> callback) {
        executor.execute(() -> {
            try {
                DocumentReference docRef = db.collection(Constants.FIREBASE_FAVORITES_COLLECTION)
                        .document(userId + "_" + productId);
                Task<DocumentSnapshot> getTask = docRef.get();
                DocumentSnapshot doc = Tasks.await(getTask);
                if (doc.exists()) {
                    Task<Void> deleteTask = docRef.delete();
                    Tasks.await(deleteTask);
                    if (callback != null) callback.onSuccess(false);
                } else {
                    Map<String, Object> fav = new HashMap<>();
                    fav.put("userId", userId);
                    fav.put("productId", productId);
                    Task<Void> setTask = docRef.set(fav);
                    Tasks.await(setTask);
                    if (callback != null) callback.onSuccess(true);
                }
            } catch (Exception e) {
                if (callback != null) callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public void getFavoriteIds(String userId, DatabaseCallback<List<Integer>> callback) {
        executor.execute(() -> {
            try {
                Task<QuerySnapshot> task = db.collection(Constants.FIREBASE_FAVORITES_COLLECTION)
                        .whereEqualTo("userId", userId)
                        .get();
                QuerySnapshot snapshots = Tasks.await(task);
                List<Integer> ids = new ArrayList<>();
                if (task.isSuccessful() && snapshots != null) {
                    for (DocumentSnapshot doc : snapshots) {
                        Integer pid = doc.getLong("productId") != null ?
                                doc.getLong("productId").intValue() : null;
                        if (pid != null) ids.add(pid);
                    }
                }
                callback.onSuccess(ids);
            } catch (Exception e) {
                callback.onError(e.getLocalizedMessage());
            }
        });
    }

    public interface DatabaseCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
