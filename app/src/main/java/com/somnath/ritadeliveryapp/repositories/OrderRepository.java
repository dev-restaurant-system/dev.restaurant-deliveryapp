package com.somnath.ritadeliveryapp.repositories;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.MutableLiveData;
import com.somnath.ritadeliveryapp.api.ApiService;
import com.somnath.ritadeliveryapp.api.RetrofitClient;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.models.delivery.UpdateOrderAndPaymentRequest;
import com.somnath.ritadeliveryapp.models.delivery.UpdateStatusRequest;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderRepository {
    private static final String TAG = "OrderRepository";
    private final ApiService apiService;

    public OrderRepository(Application application) {
        apiService = RetrofitClient.getClient(application).create(ApiService.class);
    }

    public void getAssignedOrders(MutableLiveData<List<Order>> ordersLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.setValue(true);
        apiService.getAssignedOrders().enqueue(new Callback<List<Order>>() {
            @Override
            public void onResponse(Call<List<Order>> call, Response<List<Order>> response) {
                if (response.isSuccessful()) {
                    ordersLiveData.setValue(response.body());
                } else {
                    errorLiveData.setValue("Failed to fetch assigned orders.");
                }
                loadingLiveData.setValue(false);
            }

            @Override
            public void onFailure(Call<List<Order>> call, Throwable t) {
                Log.e(TAG, "Fetch assigned orders failed", t);
                errorLiveData.setValue("Network Error: " + t.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }

    public void getOrderDetails(Long orderId, MutableLiveData<Order> orderLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.setValue(true);
        apiService.getOrderDetails(orderId).enqueue(new Callback<Order>() {
            @Override
            public void onResponse(Call<Order> call, Response<Order> response) {
                if (response.isSuccessful()) {
                    orderLiveData.setValue(response.body());
                } else {
                    errorLiveData.setValue("Failed to fetch order details.");
                }
                loadingLiveData.setValue(false);
            }
            @Override
            public void onFailure(Call<Order> call, Throwable t) {
                Log.e(TAG, "Fetch order details failed", t);
                errorLiveData.setValue("Network Error: " + t.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }

    public void updateOrderStatus(Long orderId, String orderStatus, String paymentStatus, MutableLiveData<Boolean> successLiveData, MutableLiveData<String> errorLiveData, MutableLiveData<Boolean> loadingLiveData) {
        loadingLiveData.setValue(true);

        // Create the request object with both statuses
        UpdateOrderAndPaymentRequest request = new UpdateOrderAndPaymentRequest(orderStatus, paymentStatus);

        apiService.updateOrderAndPaymentStatus(orderId, request).enqueue(new Callback<Order>() {
            @Override
            public void onResponse(Call<Order> call, Response<Order> response) {
                if (response.isSuccessful()) {
                    successLiveData.setValue(true);
                } else {
                    errorLiveData.setValue("Failed to update status.");
                    successLiveData.setValue(false);
                }
                loadingLiveData.setValue(false);
            }
            @Override
            public void onFailure(Call<Order> call, Throwable t) {
                Log.e(TAG, "Update status failed", t);
                errorLiveData.setValue("Network Error: " + t.getMessage());
                loadingLiveData.setValue(false);
            }
        });
    }
}