package com.woe.inventory_service.service;

import com.woe.inventory_service.model.*;
import com.woe.inventory_service.repository.InboundDeliveryItemRepository;
import com.woe.inventory_service.repository.InboundDeliveryRepository;
import com.woe.inventory_service.repository.UserRepository;
import com.woe.inventory_service.repository.WarehouseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InboundService {

    private final InboundDeliveryRepository deliveryRepository;
    private final InboundDeliveryItemRepository deliveryItemRepository;
    private final WarehouseRepository warehouseRepository;
    private final UserRepository userRepository;
    private final BinService binService;

    public InboundService(InboundDeliveryRepository deliveryRepository,
                          InboundDeliveryItemRepository deliveryItemRepository,
                          WarehouseRepository warehouseRepository,
                          UserRepository userRepository,
                          BinService binService) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryItemRepository = deliveryItemRepository;
        this.warehouseRepository = warehouseRepository;
        this.userRepository = userRepository;
        this.binService = binService;
    }

    // SUPPLIER raises a delivery
    @PreAuthorize("hasAuthority('SUPPLIER')")
    public InboundDelivery createDelivery(Long supplierId,
                                          Long warehouseId,
                                          List<InboundDeliveryItem> items) {

        User supplier = userRepository.findById((long) Math.toIntExact(supplierId))
                .orElseThrow(() -> new RuntimeException("Supplier not found"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        InboundDelivery delivery = new InboundDelivery();
        delivery.setSupplier(supplier);
        delivery.setWarehouse(warehouse);
        delivery.setStatus(DeliveryStatus.PENDING);
        deliveryRepository.save(delivery);

        for (InboundDeliveryItem item : items) {
            item.setInboundDelivery(delivery);
            deliveryItemRepository.save(item);
        }

        return delivery;
    }

    // ADMIN receives delivery and updates stock
    @PreAuthorize("hasAuthority('ADMIN')")
    public String receiveDelivery(Long deliveryId, Long binId) {
        InboundDelivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));

        if (delivery.getStatus() != DeliveryStatus.PENDING) {
            return "Delivery already processed";
        }

        List<InboundDeliveryItem> items = deliveryItemRepository
                .findByInboundDeliveryId(deliveryId);

        for (InboundDeliveryItem item : items) {
            binService.addProductToBin(
                    binId,
                    item.getProduct().getId(),
                    item.getQuantity()
            );
        }

        delivery.setStatus(DeliveryStatus.RECEIVED);
        delivery.setReceivedAt(LocalDateTime.now());
        deliveryRepository.save(delivery);

        return "Delivery received and stock updated successfully";
    }

    // Get deliveries by supplier
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPPLIER')")
    public List<InboundDelivery> getDeliveriesBySupplier(Long supplierId) {
        return deliveryRepository.findBySupplierId(supplierId);
    }
}