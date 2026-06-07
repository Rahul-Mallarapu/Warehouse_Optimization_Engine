package com.woe.inventory_service.service;

import com.woe.inventory_service.model.Warehouse;
import com.woe.inventory_service.repository.WarehouseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public Warehouse createWarehouse(Warehouse warehouse) {
        return warehouseRepository.save(warehouse);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF', 'SUPPLIER', 'USER')")
    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF', 'SUPPLIER', 'USER')")
    public Warehouse getWarehouseById(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));
    }
}