package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.DiningTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiningTableRepository extends JpaRepository<DiningTable, Integer> {

    List<DiningTable> findAllByOrderByCodeAsc();
}
