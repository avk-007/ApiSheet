package com.example.serviceexercises.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class OrderRequest {
    @NotNull
    private Long userId;
    @NotNull
    private Long productId;
    @Min(1)
    private int quantity;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long u) {
        this.userId = u;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long p) {
        this.productId = p;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int q) {
        this.quantity = q;
    }
}
