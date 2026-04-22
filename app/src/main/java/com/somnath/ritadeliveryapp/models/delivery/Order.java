package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;
import java.util.List;

/**
 * Represents the data model for an Order assigned to a delivery person.
 * This mirrors the OrderDto from the backend.
 */
public class Order {

    @SerializedName("id")
    private Long id;

    @SerializedName("customerName")
    private String customerName;

    @SerializedName("deliveryAddress")
    private String deliveryAddress;

    @SerializedName("totalAmount")
    private BigDecimal totalAmount;

    @SerializedName("status")
    private String status; // e.g., "ACCEPTED", "OUT_FOR_DELIVERY", "DELIVERED"

    @SerializedName("paymentMethod")
    private String paymentMethod; // e.g., "COD", "Online"

    @SerializedName("paymentStatus")
    private String paymentStatus; // e.g., "PENDING", "PAID"

    @SerializedName("orderItems")
    private List<OrderItem> orderItems;

    @SerializedName("latitude")
    private Double latitude;

    @SerializedName("longitude")
    private Double longitude;
    @SerializedName("orderType")
    private String orderType;

    @SerializedName("customerPhone")
    private String customerPhone;
    public String getCustomerPhone() { // <-- ADD THIS GETTER
        return customerPhone;
    }
    public String getOrderType() {
        return orderType;
    }
    // Getters
    public Long getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}