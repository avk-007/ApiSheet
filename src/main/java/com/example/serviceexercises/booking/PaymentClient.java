package com.example.serviceexercises.booking;

import org.springframework.stereotype.Component;

@Component
public class PaymentClient {
    public boolean charge(Long bookingId) {
        return bookingId % 2 == 0;
    }
}