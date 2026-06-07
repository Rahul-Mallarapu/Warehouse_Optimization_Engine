package com.woe.inventory_service.repository;

import com.woe.inventory_service.model.GridCell;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GridCellRepository extends JpaRepository<GridCell, Long> {
    List<GridCell> findByWarehouseId(Long warehouseId);
    Optional<GridCell> findByWarehouseIdAndRowIndexAndColIndex(Long warehouseId, int row, int col);
}