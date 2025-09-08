package com.example.serviceexercises.loan;

import com.example.serviceexercises.common.ApiResponse;
import com.example.serviceexercises.loan.dto.LoanRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * LoanController
 */
@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Object>> apply(@Valid @RequestBody LoanRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(service.apply(req)));
    }
}
