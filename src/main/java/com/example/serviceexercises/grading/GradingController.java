package com.example.serviceexercises.grading;

import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grades")
public class GradingController {
    private final GradingService svc;

    public GradingController(GradingService svc) {
        this.svc = svc;
    }

    @PostMapping("/calculate")
    public ResponseEntity<ApiResponse<GradingService.GradingResult>> calculate(@RequestBody GradingService.GradingRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(svc.calculateGrade(req)));
    }
}