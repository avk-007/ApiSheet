package com.example.serviceexercises.order;

import com.example.serviceexercises.common.BusinessException;
import com.example.serviceexercises.common.ResourceNotFoundException;
import com.example.serviceexercises.order.dto.OrderRequest;
import com.example.serviceexercises.order.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * OrderService:
 *  - Validates stock availability for a product
 *  - Calculates total price (including discount logic)
 *  - Deducts stock if order succeeds
 *  - Persists order entity
 *  - Returns OrderResponse DTO
 */
@Service
public class OrderService {

    // Repository for fetching product details from checkout module
    private final CheckoutProductRepository productRepo;

    // Repository for persisting order entities
    private final OrderProductRepository orderRepo;

    // Service responsible for applying discounts to the order total
    private final DiscountService discountService;

    // Constructor injection (preferred)
    public OrderService(CheckoutProductRepository productRepo,
                        OrderProductRepository orderRepo,
                        DiscountService discountService) {
        this.productRepo = productRepo;
        this.orderRepo = orderRepo;
        this.discountService = discountService;
    }

    /**
     * Place an order by validating stock, calculating price,
     * applying discount, deducting stock, persisting entity.
     *
     * @param req DTO containing userId, productId, quantity
     * @return OrderResponse DTO with orderId and final price
     *
     * Business Rules:
     *  1. Product must exist in DB.
     *  2. Requested quantity must not exceed stock.
     *  3. Total price = product price × quantity.
     *  4. Apply user-specific discount.
     *  5. Deduct stock and persist changes atomically.
     */
    @Transactional
    public OrderResponse placeOrder(OrderRequest req) {

        // 1. Find product or throw exception if not found
        Product p = productRepo.findById(req.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        // 2. Validate stock availability
        if (p.getStock() < req.getQuantity()) {
            throw new BusinessException("Insufficient stock");
        }

        // 3. Calculate total cost before discount
        BigDecimal total = p.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()));

        // 4. Apply discount for this user (could be loyalty points, coupons, etc.)
        BigDecimal finalPrice = discountService.applyDiscount(req.getUserId(), total);

        // 5. Deduct stock from product and save updated product
        p.setStock(p.getStock() - req.getQuantity());
        productRepo.save(p);

        // 6. Create and persist order entity
        OrderEntity order = new OrderEntity();
        order.setProductId(p.getId());
        order.setUserId(req.getUserId());
        order.setQuantity(req.getQuantity());
        order.setTotalPrice(finalPrice);
        orderRepo.save(order);

        // 7. Return lightweight response with order ID and final billed price
        return new OrderResponse(order.getId(), finalPrice);
    }
}
