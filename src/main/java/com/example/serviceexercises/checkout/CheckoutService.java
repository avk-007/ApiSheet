package com.example.serviceexercises.checkout;

import com.example.serviceexercises.checkout.dto.CartItem;
import com.example.serviceexercises.checkout.dto.CheckoutRequest;
import com.example.serviceexercises.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service layer for handling Cart Checkout operations.
 * <p>
 * Responsibilities:
 * - Validate stock availability for all cart items.
 * - Calculate subtotal, tax, and apply discount.
 * - Deduct stock for purchased products.
 * - Return a CheckoutResult summary.
 */
@Service
public class CheckoutService {

    // Repository for fetching/updating Product entities
    private final ProductRepository productRepository;

    // Service to handle coupon/discount logic
    private final CouponService couponService;

    // Constructor injection (preferred for testability & immutability)
    public CheckoutService(ProductRepository productRepository,
                           CouponService couponService) {
        this.productRepository = productRepository;
        this.couponService = couponService;
    }

    /**
     * Executes checkout process for a given cart request.
     *
     * @param req CheckoutRequest containing items and optional coupon.
     * @return CheckoutResult summary (subtotal, tax, discount, final amount).
     * <p>
     * Business Flow:
     * 1. Validate all products exist and have enough stock.
     * 2. Calculate subtotal (price * qty) for each product.
     * 3. Calculate tax per category (strategy pattern in TaxCalculator).
     * 4. Deduct purchased quantity from product stock.
     * 5. Apply coupon discount if provided.
     * 6. Return final aggregated result.
     * <p>
     * Transactional Notes:
     * - @Transactional ensures:
     * → Stock update + checkout calculations are atomic.
     * → If an exception occurs (e.g., stock issue), entire transaction rolls back.
     */
    @Transactional
    public CheckoutResult checkout(CheckoutRequest req) {

        // Initialize accumulators for calculations
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;

        // Step 1: Validation phase → Ensure all products exist & have enough stock
        for (CartItem item : req.getItems()) {
            Product p = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new BusinessException("Product not found"));
            if (p.getStock() < item.getQuantity()) {
                throw new BusinessException("Out of stock: " + p.getName());
            }
        }

        // Step 2: Calculation & stock deduction phase
        for (CartItem item : req.getItems()) {
            // Fetch product again (safe now since validation passed)
            Product p = productRepository.findById(item.getProductId()).get();

            // Calculate item total = price * quantity
            BigDecimal itemTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            // Calculate tax based on product category (delegated to TaxCalculator)
            BigDecimal tax = TaxCalculator.taxForCategory(p.getCategory(), itemTotal);

            // Accumulate totals
            subtotal = subtotal.add(itemTotal);
            totalTax = totalTax.add(tax);

            // Deduct stock
            p.setStock(p.getStock() - item.getQuantity());
            productRepository.save(p);
        }

        // Step 3: Apply coupon discount
        BigDecimal discount = couponService.applyCoupon(req.getCouponCode(), subtotal);

        // Step 4: Calculate final amount = subtotal + tax - discount
        BigDecimal finalAmount = subtotal.add(totalTax).subtract(discount);

        // Return immutable result object
        return new CheckoutResult(subtotal, totalTax, discount, finalAmount);
    }

    /**
     * DTO-like inner class to return checkout results to clients.
     * Contains subtotal, tax, discount, and final amount.
     */
    public static class CheckoutResult {
        private final BigDecimal subtotal;
        private final BigDecimal tax;
        private final BigDecimal discount;
        private final BigDecimal finalAmount;

        // Constructor initializes all fields
        public CheckoutResult(BigDecimal subtotal,
                              BigDecimal tax,
                              BigDecimal discount,
                              BigDecimal finalAmount) {
            this.subtotal = subtotal;
            this.tax = tax;
            this.discount = discount;
            this.finalAmount = finalAmount;
        }

        // Getters only (immutable object)
        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public BigDecimal getTax() {
            return tax;
        }

        public BigDecimal getDiscount() {
            return discount;
        }

        public BigDecimal getFinalAmount() {
            return finalAmount;
        }
    }
}
