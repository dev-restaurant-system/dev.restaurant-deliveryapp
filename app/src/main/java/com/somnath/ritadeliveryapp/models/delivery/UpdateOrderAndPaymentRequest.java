package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;

/**
 * Represents the request body for completing a delivery, which may include
 * updating both the order status and the payment status simultaneously.
 * The fields are nullable, allowing for partial updates.
 */
public class UpdateOrderAndPaymentRequest {

    @SerializedName("orderStatus")
    private String orderStatus;

    @SerializedName("paymentStatus")
    private String paymentStatus;

    /**
     * Default constructor.
     */
    public UpdateOrderAndPaymentRequest() {
    }

    /**
     * Constructor to create a request with specific status values.
     *
     * @param orderStatus The new status of the order (e.g., "DELIVERED").
     * @param paymentStatus The new status of the payment (e.g., "PAID").
     */
    public UpdateOrderAndPaymentRequest(String orderStatus, String paymentStatus) {
        this.orderStatus = orderStatus;
        this.paymentStatus = paymentStatus;
    }

    // --- Getters and Setters ---
    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
