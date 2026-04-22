package com.somnath.ritadeliveryapp.models.auth;

import com.google.gson.annotations.SerializedName;
import com.somnath.ritadeliveryapp.models.delivery.DeliveryPerson;

/**
 * Represents the response body from the login or registration endpoints.
 * It holds the authentication token and the user's profile data.
 */
public class LoginResponse {

    @SerializedName("token")
    private String authToken;
    @SerializedName("user")
    private DeliveryPerson user;

    private boolean success = true; // Default to true, rely on HTTP code

    // Getters
    public String getAuthToken() {
        return authToken;
    }

    public DeliveryPerson getUser() {
        return user;
    }

    public boolean isSuccess() {
        return success;
    }

    // Setters
    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public void setUser(DeliveryPerson user) {
        this.user = user;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}