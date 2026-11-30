package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.repository.projection.OpenOrderSummaryRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    /**
     * Tóm tắt mọi order theo trạng thái trong 1 query (tổng quantity tính bằng SUM).
     * Dùng cho GET /tables để gắn currentOrder vào từng bàn mà không bị N+1.
     */
    @Query("""
            select new com.cs420.restaurant.repository.projection.OpenOrderSummaryRow(
                o.table.id, o.id, o.orderCode, coalesce(sum(i.quantity), 0L), o.total, o.createdAt)
            from Order o left join o.items i
            where o.status = :status
            group by o.id, o.table.id, o.orderCode, o.total, o.createdAt
            """)
    List<OpenOrderSummaryRow> summarizeByStatus(@Param("status") OrderStatus status);
}
