package com.somnath.ritadeliveryapp.viewmodels;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations; // Import Transformations
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.repositories.OrderRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardViewModel extends AndroidViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> updateSuccess = new MutableLiveData<>();
    private final MutableLiveData<List<Order>> allAssignedOrders = new MutableLiveData<>();
    public final LiveData<List<Order>> assignedOrders;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        orderRepository = new OrderRepository(application);

        assignedOrders = Transformations.map(allAssignedOrders, orders -> {
            if (orders == null) {
                return new ArrayList<>(); // Return an empty list if data is null
            }
            return orders.stream()
                    .filter(order -> !"DELIVERED".equalsIgnoreCase(order.getStatus()))
                    .collect(Collectors.toList());
        });
    }
    public LiveData<Boolean> getLoading() { return loading; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getUpdateSuccess() { return updateSuccess; }
    public LiveData<List<Order>> getAssignedOrders() {
        return assignedOrders;
    }
    public void fetchAssignedOrders() {
        orderRepository.getAssignedOrders(allAssignedOrders, error, loading);
    }
    // This method is unchanged
    public void updateOrderStatusToDelivered(Long orderId) {
        orderRepository.updateOrderStatus(orderId, "DELIVERED", null, updateSuccess, error, loading);
    }
}
