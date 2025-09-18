package com.lacm.foodexpress_api.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.lacm.foodexpress_api.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> { }
