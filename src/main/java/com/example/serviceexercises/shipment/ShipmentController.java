package com.example.serviceexercises.shipment;

import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipments")
public class ShipmentController {
    private final ShipmentService svc;

    public ShipmentController(ShipmentService svc) {
        this.svc = svc;
    }

    @GetMapping("/{trackingId}")
    public ResponseEntity<ApiResponse<Object>> track(@PathVariable String trackingId) {
        return ResponseEntity.ok(ApiResponse.ok(svc.track(trackingId)));
    }
}