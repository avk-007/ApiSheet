package com.example.serviceexercises.checkout;

import com.example.serviceexercises.checkout.dto.CheckoutRequest;
import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    private final CheckoutService service;

    public CheckoutController(CheckoutService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> checkout(@RequestBody CheckoutRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(service.checkout(req)));
    }
}