package com.example.serviceexercises.checkout;

import java.math.BigDecimal;

public class TaxCalculator {
    public static BigDecimal taxForCategory(String category, BigDecimal amount) {
        if ("Electronics".equalsIgnoreCase(category)) return amount.multiply(BigDecimal.valueOf(0.18));
        if ("Books".equalsIgnoreCase(category)) return amount.multiply(BigDecimal.valueOf(0.05));
        return amount.multiply(BigDecimal.valueOf(0.12));
    }
}