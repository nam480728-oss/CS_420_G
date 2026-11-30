package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiningTableRepository extends JpaRepository<DiningTable, Integer> {
}
