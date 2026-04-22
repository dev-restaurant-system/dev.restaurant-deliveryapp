package com.somnath.ritadeliveryapp.models.delivery;

import com.google.gson.annotations.SerializedName;
import java.math.BigDecimal;

public class OrderItem {
    @SerializedName("menuItemName")
    private String menuItemName;
    @SerializedName("quantity")
    private int quantity;
    @SerializedName("priceAtOrder")
    private BigDecimal priceAtOrder;

    // Getters
    public String getMenuItemName() { return menuItemName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPriceAtOrder() { return priceAtOrder; }
}