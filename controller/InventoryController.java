package com.woe.inventory_service.controller;

import com.woe.inventory_service.model.Bin;
import com.woe.inventory_service.model.BinProduct;
import com.woe.inventory_service.repository.BinProductRepository;
import com.woe.inventory_service.service.BinService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final BinService binService;
    private final BinProductRepository binProductRepository;

    public InventoryController(BinService binService,
                               BinProductRepository binProductRepository) {
        this.binService = binService;
        this.binProductRepository = binProductRepository;
    }

    @PostMapping("/bin/create/{warehouseId}")
    public ResponseEntity<Bin> createBin(@PathVariable Long warehouseId,
                                         @RequestBody Bin bin) {
        return ResponseEntity.ok(binService.createBin(warehouseId, bin));
    }

    @GetMapping("/bin/warehouse/{warehouseId}")
    public ResponseEntity<List<Bin>> getBinsByWarehouse(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(binService.getBinsByWarehouse(warehouseId));
    }

    @PostMapping("/bin/{binId}/add-product/{productId}")
    public ResponseEntity<String> addProductToBin(@PathVariable Long binId,
                                                  @PathVariable Long productId,
                                                  @RequestParam Integer quantity) {
        return ResponseEntity.ok(binService.addProductToBin(binId, productId, quantity));
    }

    @GetMapping("/bin/{binId}/products")
    public ResponseEntity<List<BinProduct>> getProductsInBin(@PathVariable Long binId) {
        return ResponseEntity.ok(binService.getProductsInBin(binId));
    }

    @GetMapping("/report/{warehouseId}")
    public ResponseEntity<List<BinProduct>> getInventoryReport(
            @PathVariable Long warehouseId) {
        return ResponseEntity.ok(
                binProductRepository.findInventoryByWarehouse(warehouseId));
    }
}