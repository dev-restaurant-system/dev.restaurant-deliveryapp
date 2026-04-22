package com.somnath.ritadeliveryapp.models.auth;

import com.google.gson.annotations.SerializedName;

/**
 * Represents the request body for the delivery person login endpoint.
 */
public class LoginRequest {
    @SerializedName("username")
    private final String username; // The backend expects the phone number as the username

    @SerializedName("password")
    private final String password;

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}