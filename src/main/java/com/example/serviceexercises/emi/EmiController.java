package com.example.serviceexercises.emi;

import com.example.serviceexercises.common.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/emi")
public class EmiController {

    private final EmiService emiService;

    public EmiController(EmiService emiService) {
        this.emiService = emiService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<ApiResponse<EmiService.EmiResult>> calculate(
            @RequestParam BigDecimal principal,
            @RequestParam double annualRatePercent,
            @RequestParam int tenureMonths) {

        if (principal.compareTo(BigDecimal.ZERO) <= 0 || annualRatePercent <= 0 || tenureMonths <= 0) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid parameters"));
        }

        EmiService.EmiResult result = emiService.calculate(principal, annualRatePercent, tenureMonths);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
