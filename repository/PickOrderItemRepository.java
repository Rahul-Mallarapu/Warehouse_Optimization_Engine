package com.woe.order_service.repository;

import com.woe.order_service.model.PickOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PickOrderItemRepository extends JpaRepository<PickOrderItem, Long> {
    List<PickOrderItem> findByPickOrderId(Long pickOrderId);

    // JOIN query — items with bin and product details
    @Query("SELECT poi FROM PickOrderItem poi " +
            "JOIN FETCH poi.bin b " +
            "JOIN FETCH poi.product p " +
            "WHERE poi.pickOrder.id = :orderId")
    List<PickOrderItem> findItemsWithDetails(@Param("orderId") Long orderId);
}