package com.somnath.ritadeliveryapp.api;

import com.somnath.ritadeliveryapp.models.auth.LoginRequest;
import com.somnath.ritadeliveryapp.models.auth.LoginResponse;
import com.somnath.ritadeliveryapp.models.auth.RegisterRequest;
import com.somnath.ritadeliveryapp.models.delivery.AvailabilityUpdateRequest;
import com.somnath.ritadeliveryapp.models.delivery.DeliveryPerson;
import com.somnath.ritadeliveryapp.models.delivery.Order;
import com.somnath.ritadeliveryapp.models.delivery.UpdateOrderAndPaymentRequest;
import com.somnath.ritadeliveryapp.models.delivery.UpdateStatusRequest;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @POST("api/public/delivery-person/register")
    Call<LoginResponse> register(@Body RegisterRequest registerRequest);

    @POST("api/public/delivery-person/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);
    @GET("api/delivery/profile")
    Call<DeliveryPerson> getProfile();

    @GET("api/delivery/orders/assigned")
    Call<List<Order>> getAssignedOrders();

    @GET("api/delivery/orders/{id}")
    Call<Order> getOrderDetails(@Path("id") Long orderId);


    @PUT("api/delivery/profile/availability")
    Call<DeliveryPerson> updateAvailability(@Body AvailabilityUpdateRequest request);

    @PUT("api/delivery/orders/{id}/complete-delivery")
    Call<Order> updateOrderAndPaymentStatus(@Path("id") Long orderId, @Body UpdateOrderAndPaymentRequest request);

    @PUT("api/delivery/orders/{id}/status")
    Call<Order> updateOrderStatus(@Path("id") Long orderId, @Body UpdateStatusRequest statusRequest);
}