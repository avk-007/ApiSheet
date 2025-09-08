package com.example.serviceexercises.order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CheckoutProductRepository extends JpaRepository<Product, Long> {
}
