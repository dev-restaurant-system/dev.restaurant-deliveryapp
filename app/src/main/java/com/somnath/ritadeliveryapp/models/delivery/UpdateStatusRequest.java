package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;

public class UpdateStatusRequest {
    @SerializedName("status")
    private final String status;

    public UpdateStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}