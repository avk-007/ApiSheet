package com.example.serviceexercises.order;

import com.example.serviceexercises.common.ApiResponse;
import com.example.serviceexercises.order.dto.OrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * OrderController endpoints.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Object>> placeOrder(@Valid @RequestBody OrderRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(service.placeOrder(req)));
    }
}
