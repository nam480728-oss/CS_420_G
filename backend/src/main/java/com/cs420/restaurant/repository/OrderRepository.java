package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.Order;
import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.repository.projection.OpenOrderSummaryRow;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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

    /** Chi tiết order, nạp sẵn bàn + các dòng món trong 1 query. */
    @EntityGraph(attributePaths = {"table", "items"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findDetailById(@Param("id") Integer id);

    /** Danh sách order theo trạng thái, cũ nhất lên đầu, nạp sẵn bàn + món (không N+1). */
    @EntityGraph(attributePaths = {"table", "items"})
    @Query("select o from Order o where o.status = :status order by o.createdAt asc, o.id asc")
    List<Order> findDetailByStatus(@Param("status") OrderStatus status);

    /** Mọi order, cũ nhất lên đầu, nạp sẵn bàn + món. */
    @EntityGraph(attributePaths = {"table", "items"})
    @Query("select o from Order o order by o.createdAt asc, o.id asc")
    List<Order> findAllDetail();

    /**
     * Đọc order và KHÓA DÒNG tới hết transaction, để thêm món / thanh toán cùng lúc
     * không ghi đè total của nhau và không thêm món vào order vừa thanh toán.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Integer id);
}
