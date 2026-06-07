package com.woe.inventory_service.controller;

import com.woe.inventory_service.model.InboundDelivery;
import com.woe.inventory_service.model.InboundDeliveryItem;
import com.woe.inventory_service.service.InboundService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inbound")
public class InboundController {

    private final InboundService inboundService;

    public InboundController(InboundService inboundService) {
        this.inboundService = inboundService;
    }

    @PostMapping("/create/{supplierId}/{warehouseId}")
    public ResponseEntity<InboundDelivery> createDelivery(
            @PathVariable Long supplierId,
            @PathVariable Long warehouseId,
            @RequestBody List<InboundDeliveryItem> items) {
        return ResponseEntity.ok(
                inboundService.createDelivery(supplierId, warehouseId, items));
    }

    @PutMapping("/receive/{deliveryId}")
    public ResponseEntity<String> receiveDelivery(
            @PathVariable Long deliveryId,
            @RequestParam Long binId) {
        return ResponseEntity.ok(
                inboundService.receiveDelivery(deliveryId, binId));
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<InboundDelivery>> getDeliveriesBySupplier(
            @PathVariable Long supplierId) {
        return ResponseEntity.ok(
                inboundService.getDeliveriesBySupplier(supplierId));
    }
}