package com.shopease.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.shopease.app.data.model.Order;
import com.shopease.app.data.repository.OrderRepository;
import com.shopease.app.utils.Resource;

import java.util.List;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<Resource<String>> createOrderResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Order>>> ordersResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<Order>> orderDetailResult = new MutableLiveData<>();

    private String currentUserId;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        this.orderRepository = OrderRepository.getInstance(application);
    }

    public LiveData<Resource<String>> getCreateOrderResult() { return createOrderResult; }
    public LiveData<Resource<List<Order>>> getOrdersResult() { return ordersResult; }
    public LiveData<Resource<Order>> getOrderDetailResult() { return orderDetailResult; }

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    public void createOrder(Order order) {
        if (currentUserId == null) return;
        order.setUserId(currentUserId);
        createOrderResult.setValue(Resource.loading());
        LiveData<Resource<String>> result = orderRepository.createOrder(order);
        result.observeForever(createOrderResult::setValue);
    }

    public void loadOrders() {
        if (currentUserId == null) return;
        ordersResult.setValue(Resource.loading());
        LiveData<Resource<List<Order>>> result = orderRepository.getOrders(currentUserId);
        result.observeForever(ordersResult::setValue);
    }

    public void loadOrderDetail(String orderId) {
        orderDetailResult.setValue(Resource.loading());
        LiveData<Resource<Order>> result = orderRepository.getOrder(orderId);
        result.observeForever(orderDetailResult::setValue);
    }
}
