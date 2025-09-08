package com.example.serviceexercises.fixeddeposit;

import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * REST Controller for Fixed Deposit (FD) operations.
 *
 * Responsibilities:
 * - Expose HTTP endpoints for FD maturity calculation.
 * - Delegate business rules (currently implemented inline).
 * - Wrap responses using ApiResponse for consistency.
 */
@RestController
@RequestMapping("/api/fd") // All endpoints under /api/fd
public class FixedDepositController {

    /**
     * POST endpoint to calculate FD maturity.
     *
     * Business rules:
     *  - Interest rate depends on FD duration:
     *      < 1 year   → 5%
     *      1–3 years  → 6%
     *      > 3 years  → 7%
     *  - Early withdrawal incurs 1% penalty on principal.
     *
     * @param req JSON request body containing principal, startDate, endDate, earlyWithdrawal
     * @return ApiResponse containing maturity amount and applied interest rate
     */
    @PostMapping("/maturity")
    public ResponseEntity<ApiResponse<MaturityResult>> calculate(@RequestBody MaturityRequest req) {

        // Extract dates from request
        LocalDate start = req.startDate;
        LocalDate end = req.endDate;

        // Calculate duration in years between start and end date
        long years = ChronoUnit.YEARS.between(start, end);

        // Apply slab-wise interest rate based on duration
        double rate = years < 1 ? 0.05 : (years <= 3 ? 0.06 : 0.07);

        // Principal amount from request
        BigDecimal principal = req.principal;

        // Compound interest calculation: P * (1 + r)^years
        BigDecimal maturity = principal.multiply(BigDecimal.valueOf(Math.pow(1 + rate, years)));

        // Apply penalty if early withdrawal is chosen
        if (req.earlyWithdrawal) {
            BigDecimal penalty = principal.multiply(BigDecimal.valueOf(0.01)); // 1% penalty
            maturity = maturity.subtract(penalty);
        }

        // Construct response DTO with maturity amount (rounded) and rate applied
        MaturityResult res = new MaturityResult(
                maturity.setScale(2, java.math.RoundingMode.HALF_UP),
                rate
        );

        // Wrap result inside ApiResponse and return HTTP 200 OK
        return ResponseEntity.ok(ApiResponse.ok(res));
    }

    /**
     * Request DTO for FD maturity calculation.
     * Fields are populated from JSON request body.
     */
    public static class MaturityRequest {
        public BigDecimal principal;     // Principal invested
        public LocalDate startDate;      // Start date of FD
        public LocalDate endDate;        // End/maturity date of FD
        public boolean earlyWithdrawal;  // Whether FD is withdrawn before maturity
    }

    /**
     * Response DTO for FD maturity calculation.
     */
    public static class MaturityResult {
        public BigDecimal maturityAmount; // Final amount receivable at maturity
        public double rateApplied;        // Interest rate applied for calculation

        public MaturityResult(BigDecimal m, double r) {
            this.maturityAmount = m;
            this.rateApplied = r;
        }
    }
}
