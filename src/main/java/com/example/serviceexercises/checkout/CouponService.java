package com.example.serviceexercises.checkout;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CouponService {
    public BigDecimal applyCoupon(String code, BigDecimal subtotal) {
        if (code == null || code.isEmpty()) return BigDecimal.ZERO;
        if ("SAVE10".equalsIgnoreCase(code)) return subtotal.multiply(BigDecimal.valueOf(0.10));
        return BigDecimal.ZERO;
    }
}