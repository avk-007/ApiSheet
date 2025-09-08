package com.example.serviceexercises.emi;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * EmiService encapsulates the business logic for EMI calculation.
 * Formula: EMI = [P * r * (1+r)^n] / [(1+r)^n - 1]
 * Where:
 *  P = Principal loan amount
 *  r = Monthly interest rate (annual rate / 12 / 100)
 *  n = Tenure in months
 */
@Service
public class EmiService {

    /**
     * Calculates the EMI, total interest, and total payable amount.
     *
     * @param principal         The principal loan amount
     * @param annualRatePercent Annual interest rate (in percentage, e.g. 12.0 means 12%)
     * @param tenureMonths      Loan tenure in months
     * @return EmiResult containing monthly EMI, total interest, and total payable
     */
    public EmiResult calculate(BigDecimal principal, double annualRatePercent, int tenureMonths) {
        // Convert annual interest rate (%) to monthly rate (decimal)
        double r = annualRatePercent / 12.0 / 100.0;
        int n = tenureMonths;

        // (1 + r)^n
        double pow = Math.pow(1 + r, n);

        // EMI formula: [P * r * (1+r)^n] / [(1+r)^n - 1]
        double emiDouble = principal.doubleValue() * r * pow / (pow - 1);

        // Round to 2 decimal places (currency format)
        BigDecimal emi = BigDecimal.valueOf(emiDouble).setScale(2, RoundingMode.HALF_UP);

        // Total payable = EMI × number of months
        BigDecimal total = emi.multiply(BigDecimal.valueOf(n));

        // Interest = Total payable - Principal
        BigDecimal interest = total.subtract(principal);

        // Wrap results in EmiResult DTO
        return new EmiResult(emi, interest, total);
    }

    /**
     * DTO-like inner class representing the EMI calculation result.
     */
    public static class EmiResult {
        private final BigDecimal monthlyEmi;     // Fixed monthly installment
        private final BigDecimal totalInterest;  // Total interest paid over loan tenure
        private final BigDecimal totalPayable;   // Total amount payable (principal + interest)

        public EmiResult(BigDecimal m, BigDecimal i, BigDecimal t) {
            this.monthlyEmi = m;
            this.totalInterest = i;
            this.totalPayable = t;
        }

        public BigDecimal getMonthlyEmi() {
            return monthlyEmi;
        }

        public BigDecimal getTotalInterest() {
            return totalInterest;
        }

        public BigDecimal getTotalPayable() {
            return totalPayable;
        }
    }
}
