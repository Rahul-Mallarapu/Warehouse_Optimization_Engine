package com.woe.inventory_service.repository;

import com.woe.inventory_service.model.Bin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BinRepository extends JpaRepository<Bin, Long> {
    List<Bin> findByWarehouseId(Long warehouseId);
    List<Bin> findByWarehouseIdAndZone(Long warehouseId, String zone);
}