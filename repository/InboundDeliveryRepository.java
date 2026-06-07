package com.woe.inventory_service.repository;

import com.woe.inventory_service.model.InboundDelivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboundDeliveryRepository extends JpaRepository<InboundDelivery, Long> {
    List<InboundDelivery> findBySupplierId(Long supplierId);
    List<InboundDelivery> findByWarehouseId(Long warehouseId);
}