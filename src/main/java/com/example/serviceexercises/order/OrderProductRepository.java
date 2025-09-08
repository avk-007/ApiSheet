package com.example.serviceexercises.order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderProductRepository extends JpaRepository<OrderEntity, Long> {
}
