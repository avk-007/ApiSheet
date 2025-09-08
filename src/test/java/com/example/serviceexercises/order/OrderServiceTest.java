package com.example.serviceexercises.order;

import com.example.serviceexercises.order.dto.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class OrderServiceTest {
    private CheckoutProductRepository productRepo;
    private OrderProductRepository orderRepo;
    private DiscountService discountService;
    private OrderService service;

    @BeforeEach
    void setup() {
        productRepo = Mockito.mock(CheckoutProductRepository.class);
        orderRepo = Mockito.mock(OrderProductRepository.class);
        discountService = Mockito.mock(DiscountService.class);
        service = new OrderService(productRepo, orderRepo, discountService);
    }

    @Test
    void placeOrderSuccess() {
        Product p = new Product();
        p.setId(1L);
        p.setName("Item");
        p.setPrice(BigDecimal.valueOf(100));
        p.setStock(10);
        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        when(discountService.applyDiscount(1L, BigDecimal.valueOf(100))).thenReturn(BigDecimal.valueOf(90));
        OrderRequest req = new OrderRequest();
        req.setUserId(1L);
        req.setProductId(1L);
        req.setQuantity(1);
        var resp = service.placeOrder(req);
        assertEquals(BigDecimal.valueOf(90), resp.getFinalPrice());
        verify(productRepo).save(any(Product.class));
        verify(orderRepo).save(any(OrderEntity.class));
    }

    @Test
    void insufficientStock() {
        Product p = new Product();
        p.setId(1L);
        p.setStock(0);
        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        OrderRequest req = new OrderRequest();
        req.setUserId(1L);
        req.setProductId(1L);
        req.setQuantity(1);
        assertThrows(RuntimeException.class, () -> service.placeOrder(req));
    }
}
