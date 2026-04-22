package com.somnath.ritadeliveryapp.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.repositories.OrderRepository;
public class OrderDetailsViewModel extends AndroidViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Order> orderDetails = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();
    public OrderDetailsViewModel(@NonNull Application application) {
        super(application);
        orderRepository = new OrderRepository(application);
    }

    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Order> getOrderDetails() { return orderDetails; }
    public LiveData<Boolean> getUpdateSuccess() { return updateSuccess; }

    public void fetchOrderDetails(Long orderId) {
        orderRepository.getOrderDetails(orderId, orderDetails, error, loading);
    }
    public void updateOrderStatus(Long orderId, String newOrderStatus, String newPaymentStatus) {
        updateSuccess.setValue(false); // Reset before new attempt
        orderRepository.updateOrderStatus(orderId, newOrderStatus, newPaymentStatus, updateSuccess, error, loading);
    }
}