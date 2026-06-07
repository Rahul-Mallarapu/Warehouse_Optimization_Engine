package com.woe.inventory_service.repository;

import com.woe.inventory_service.model.BinProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BinProductRepository extends JpaRepository<BinProduct, Long> {
    Optional<BinProduct> findByBinIdAndProductId(Long binId, Long productId);
    List<BinProduct> findByBinId(Long binId);
    List<BinProduct> findByProductId(Long productId);
    int countByBinId(Long binId);

    // JOIN query — inventory report
    @Query("SELECT bp FROM BinProduct bp " +
            "JOIN FETCH bp.bin b " +
            "JOIN FETCH bp.product p " +
            "WHERE b.warehouse.id = :warehouseId")
    List<BinProduct> findInventoryByWarehouse(@Param("warehouseId") Long warehouseId);
}