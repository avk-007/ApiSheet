package com.example.serviceexercises.booking.dto;

public class BookingRequest {
    private Long flightId;
    private Long userId;

    public Long getFlightId() {
        return flightId;
    }

    public void setFlightId(Long f) {
        this.flightId = f;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long u) {
        this.userId = u;
    }
}