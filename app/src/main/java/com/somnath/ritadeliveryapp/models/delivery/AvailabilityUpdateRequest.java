package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;

public class AvailabilityUpdateRequest {

    @SerializedName("available")
    private final boolean isAvailable;

    public AvailabilityUpdateRequest(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    // This getter is for internal app use and does not affect the JSON output.
    public boolean isAvailable() {
        return isAvailable;
    }
}
