package com.woe.inventory_service.service;

import com.woe.inventory_service.model.Bin;
import com.woe.inventory_service.model.BinProduct;
import com.woe.inventory_service.model.Product;
import com.woe.inventory_service.model.Warehouse;
import com.woe.inventory_service.repository.BinProductRepository;
import com.woe.inventory_service.repository.BinRepository;
import com.woe.inventory_service.repository.ProductRepository;
import com.woe.inventory_service.repository.WarehouseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BinService {

    private final BinRepository binRepository;
    private final BinProductRepository binProductRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public BinService(BinRepository binRepository,
                      BinProductRepository binProductRepository,
                      ProductRepository productRepository,
                      WarehouseRepository warehouseRepository) {
        this.binRepository = binRepository;
        this.binProductRepository = binProductRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    // Create a bin
    @PreAuthorize("hasAuthority('ADMIN')")
    public Bin createBin(Long warehouseId, Bin bin) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));
        bin.setWarehouse(warehouse);
        return binRepository.save(bin);
    }

    // Get all bins in warehouse
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    public List<Bin> getBinsByWarehouse(Long warehouseId) {
        return binRepository.findByWarehouseId(warehouseId);
    }

    // Add product to bin
    @PreAuthorize("hasAuthority('ADMIN')")
    public String addProductToBin(Long binId, Long productId, Integer quantity) {

        Bin bin = binRepository.findById(binId)
                .orElseThrow(() -> new RuntimeException("Bin not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check max 3 different products per bin
        int distinctProducts = binProductRepository.countByBinId(binId);
        Optional<BinProduct> existing = binProductRepository
                .findByBinIdAndProductId(binId, productId);

        if (existing.isEmpty() && distinctProducts >= 3) {
            return "Bin already has 3 different products. Use another bin.";
        }

        // Check capacity
        int newOccupancy = bin.getOccupancy() + quantity;
        if (newOccupancy > bin.getCapacity()) {
            return "Bin capacity exceeded. Available space: "
                    + (bin.getCapacity() - bin.getOccupancy()) + " units";
        }

        // Upsert logic
        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + quantity);
            binProductRepository.save(existing.get());
        } else {
            BinProduct bp = new BinProduct();
            bp.setBin(bin);
            bp.setProduct(product);
            bp.setQuantity(quantity);
            binProductRepository.save(bp);
        }

        // Update occupancy
        bin.setOccupancy(newOccupancy);
        binRepository.save(bin);

        return "Product added to bin successfully";
    }

    // Get products in a bin
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    public List<BinProduct> getProductsInBin(Long binId) {
        return binProductRepository.findByBinId(binId);
    }
}