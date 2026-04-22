package com.somnath.ritadeliveryapp.models.auth;

import com.google.gson.annotations.SerializedName;

/**
 * Represents the request body for the delivery person registration endpoint.
 */
public class RegisterRequest {

    @SerializedName("name")
    private final String name;

    @SerializedName("phone")
    private final String phone;

    @SerializedName("password")
    private final String password;

    public RegisterRequest(String name, String phone, String password) {
        this.name = name;
        this.phone = phone;
        this.password = password;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getPassword() {
        return password;
    }
}