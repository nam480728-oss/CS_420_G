package com.cs420.restaurant.repository;

import com.cs420.restaurant.domain.entity.DiningTable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DiningTableRepository extends JpaRepository<DiningTable, Integer> {

    List<DiningTable> findAllByOrderByCodeAsc();

    /**
     * Đọc bàn và KHÓA DÒNG (SELECT ... FOR UPDATE) tới hết transaction.
     * 2 nhân viên mở cùng 1 bàn cùng lúc: người sau phải chờ, rồi thấy bàn đã OCCUPIED → 409.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from DiningTable t where t.id = :id")
    Optional<DiningTable> findByIdForUpdate(@Param("id") Integer id);
}
