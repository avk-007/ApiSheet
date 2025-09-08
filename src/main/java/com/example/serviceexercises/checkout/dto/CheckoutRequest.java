package com.example.serviceexercises.checkout.dto;

import java.util.List;

public class CheckoutRequest {
    private List<CartItem> items;
    private String couponCode;

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }
}