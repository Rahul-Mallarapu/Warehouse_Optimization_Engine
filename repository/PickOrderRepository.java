package com.woe.order_service.repository;

import com.woe.order_service.model.OrderStatus;
import com.woe.order_service.model.PickOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PickOrderRepository extends JpaRepository<PickOrder, Long> {
    List<PickOrder> findByUserId(Long userId);
    List<PickOrder> findByStaffId(Long staffId);
    List<PickOrder> findByStatus(OrderStatus status);

    // JOIN query — full order details
    @Query("SELECT po FROM PickOrder po " +
            "JOIN FETCH po.user u " +
            "JOIN FETCH po.warehouse w " +
            "WHERE po.id = :id")
    PickOrder findOrderWithDetails(@Param("id") Long id);

    // JOIN query — staff performance
    @Query("SELECT po FROM PickOrder po " +
            "JOIN FETCH po.staff s " +
            "WHERE s.id = :staffId AND po.status = :status")
    List<PickOrder> findByStaffIdAndStatus(
            @Param("staffId") Long staffId,
            @Param("status") OrderStatus status);
}