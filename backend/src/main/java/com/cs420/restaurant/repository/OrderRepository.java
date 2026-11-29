package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Integer> {
}
