package com.example.serviceexercises.order.dto;

import java.math.BigDecimal;

public class OrderResponse {
    private Long orderId;
    private BigDecimal finalPrice;

    public OrderResponse() {
    }

    public OrderResponse(Long o, BigDecimal p) {
        this.orderId = o;
        this.finalPrice = p;
    }

    public Long getOrderId() {
        return orderId;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }
}
