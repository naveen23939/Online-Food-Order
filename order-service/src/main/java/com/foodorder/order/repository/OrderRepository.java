package com.foodorder.order.repository;

import com.foodorder.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerUserId(Long customerUserId);
}
