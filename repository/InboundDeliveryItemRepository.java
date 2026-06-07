package com.woe.inventory_service.repository;

import com.woe.inventory_service.model.InboundDeliveryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InboundDeliveryItemRepository extends JpaRepository<InboundDeliveryItem, Long> {
    List<InboundDeliveryItem> findByInboundDeliveryId(Long deliveryId);
}