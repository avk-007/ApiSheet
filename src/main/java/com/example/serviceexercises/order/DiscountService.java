package com.example.serviceexercises.order;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Simple discount: 10% for premium users detected by userId oddness (demo).
 */
@Service
public class DiscountService {
    public BigDecimal applyDiscount(Long userId, BigDecimal amount) {
        if (userId % 2 == 1) return amount.multiply(BigDecimal.valueOf(0.9));
        return amount;
    }
}
