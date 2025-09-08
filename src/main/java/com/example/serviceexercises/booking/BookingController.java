package com.example.serviceexercises.booking;

import com.example.serviceexercises.booking.dto.BookingRequest;
import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> book(@RequestBody BookingRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(service.createBooking(req)));
    }
}