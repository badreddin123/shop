package com.shopease.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.local.AppDatabase;
import com.shopease.app.data.local.OrderDao;
import com.shopease.app.data.model.Order;
import com.shopease.app.data.remote.FirebaseDatabaseManager;
import com.shopease.app.utils.NetworkUtils;
import com.shopease.app.utils.Resource;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OrderRepository {
    private static OrderRepository instance;
    private final FirebaseDatabaseManager dbManager;
    private final OrderDao orderDao;
    private final ExecutorService executor;
    private final Context context;

    private OrderRepository(Context context) {
        this.context = context.getApplicationContext();
        this.dbManager = FirebaseDatabaseManager.getInstance();
        this.orderDao = AppDatabase.getInstance(context).orderDao();
        this.executor = Executors.newSingleThreadExecutor();
    }

    public static synchronized OrderRepository getInstance(Context context) {
        if (instance == null) {
            instance = new OrderRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<Resource<String>> createOrder(Order order) {
        MutableLiveData<Resource<String>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        executor.execute(() -> orderDao.insert(order));

        dbManager.saveOrder(order, new FirebaseDatabaseManager.DatabaseCallback<String>() {
            @Override
            public void onSuccess(String orderId) {
                result.postValue(Resource.success(orderId, "Order placed successfully!"));
            }

            @Override
            public void onError(String error) {
                result.postValue(Resource.error(error));
            }
        });

        return result;
    }

    public LiveData<Resource<List<Order>>> getOrders(String userId) {
        MutableLiveData<Resource<List<Order>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        if (!NetworkUtils.isNetworkAvailable(context)) {
            executor.execute(() -> {
                List<Order> cached = orderDao.getOrders(userId);
                if (cached != null && !cached.isEmpty()) {
                    result.postValue(Resource.success(cached));
                } else {
                    result.postValue(Resource.error("No internet connection"));
                }
            });
            return result;
        }

        dbManager.getOrders(userId, new FirebaseDatabaseManager.DatabaseCallback<List<Order>>() {
            @Override
            public void onSuccess(List<Order> orders) {
                executor.execute(() -> {
                    orderDao.deleteAll();
                    orderDao.insertAll(orders);
                });
                result.postValue(Resource.success(orders));
            }

            @Override
            public void onError(String error) {
                executor.execute(() -> {
                    List<Order> cached = orderDao.getOrders(userId);
                    if (cached != null && !cached.isEmpty()) {
                        result.postValue(Resource.success(cached));
                    } else {
                        result.postValue(Resource.error(error));
                    }
                });
            }
        });

        return result;
    }

    public LiveData<Resource<Order>> getOrder(String orderId) {
        MutableLiveData<Resource<Order>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());

        if (!NetworkUtils.isNetworkAvailable(context)) {
            executor.execute(() -> {
                Order cached = orderDao.getOrder(orderId);
                if (cached != null) {
                    result.postValue(Resource.success(cached));
                } else {
                    result.postValue(Resource.error("No internet connection"));
                }
            });
            return result;
        }

        dbManager.getOrder(orderId, new FirebaseDatabaseManager.DatabaseCallback<Order>() {
            @Override
            public void onSuccess(Order order) {
                executor.execute(() -> orderDao.insert(order));
                result.postValue(Resource.success(order));
            }

            @Override
            public void onError(String error) {
                executor.execute(() -> {
                    Order cached = orderDao.getOrder(orderId);
                    if (cached != null) {
                        result.postValue(Resource.success(cached));
                    } else {
                        result.postValue(Resource.error(error));
                    }
                });
            }
        });

        return result;
    }
}
