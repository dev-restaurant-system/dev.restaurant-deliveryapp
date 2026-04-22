package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;

/**
 * Represents the data model for a Delivery Person.
 * This class mirrors the DeliveryPerson DTO from the backend.
 */
public class DeliveryPerson {

    @SerializedName("id")
    private Long id;

    @SerializedName("name")
    private String name;
    @SerializedName("phone")
    private String phone;

    @SerializedName("status")
    private String status;

    @SerializedName("role")
    private String role;

    @SerializedName("available")
    private boolean isAvailable;
    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
