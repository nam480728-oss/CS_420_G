package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {
}
