package com.woe.order_service.service;

import com.woe.order_service.feign.InventoryServiceClient;
import com.woe.order_service.model.*;
import com.woe.order_service.repository.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final PickOrderRepository pickOrderRepository;
    private final PickOrderItemRepository pickOrderItemRepository;
    private final UserRepository userRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryServiceClient inventoryServiceClient;

    public OrderService(PickOrderRepository pickOrderRepository,
                        PickOrderItemRepository pickOrderItemRepository,
                        UserRepository userRepository,
                        WarehouseRepository warehouseRepository,
                        InventoryServiceClient inventoryServiceClient) {
        this.pickOrderRepository = pickOrderRepository;
        this.pickOrderItemRepository = pickOrderItemRepository;
        this.userRepository = userRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryServiceClient = inventoryServiceClient;
    }

    @PreAuthorize("hasAuthority('USER')")
    public PickOrder createOrder(Long userId, Long warehouseId,
                                 List<PickOrderItem> items) {
        User user = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        PickOrder order = new PickOrder();
        order.setUser(user);
        order.setWarehouse(warehouse);
        order.setOrderRef("ORD-" + System.currentTimeMillis());
        order.setStatus(OrderStatus.PENDING);
        pickOrderRepository.save(order);

        for (PickOrderItem item : items) {
            item.setPickOrder(order);
            pickOrderItemRepository.save(item);
        }

        return order;
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    public String assignOrder(Long orderId, Long staffId) {
        PickOrder order = pickOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        User staff = userRepository.findById(Math.toIntExact(staffId))
                .orElseThrow(() -> new RuntimeException("Staff not found"));

        order.setStaff(staff);
        order.setStatus(OrderStatus.ASSIGNED);
        order.setAssignedAt(LocalDateTime.now());
        pickOrderRepository.save(order);

        return "Order " + order.getOrderRef() + " assigned to " + staff.getUserName();
    }

    @PreAuthorize("hasAuthority('STAFF')")
    public String startPicking(Long orderId) {
        PickOrder order = pickOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.IN_PROGRESS);
        pickOrderRepository.save(order);

        // Call inventory-service via Feign — Dijkstra runs there
        try {
            String pickPath = inventoryServiceClient
                    .getOptimalPickPath(order.getWarehouse().getId());
            return "Order " + order.getOrderRef() +
                    " — Picking Started\n\n" + pickPath;
        } catch (Exception e) {
            return "Order " + order.getOrderRef() +
                    " — Picking Started\n\n" +
                    "Pick path unavailable: " + e.getMessage();
        }
    }

    @PreAuthorize("hasAuthority('STAFF')")
    public String completeOrder(Long orderId) {
        PickOrder order = pickOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        pickOrderRepository.save(order);

        return "Order " + order.getOrderRef() + " completed successfully";
    }

    @PreAuthorize("hasAuthority('USER')")
    public List<PickOrder> getOrdersByUser(Long userId) {
        return pickOrderRepository.findByUserId(userId);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    public List<PickOrder> getOrdersByStaff(Long staffId) {
        return pickOrderRepository.findByStaffId(staffId);
    }

    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    public PickOrder getOrderWithDetails(Long orderId) {
        return pickOrderRepository.findOrderWithDetails(orderId);
    }
}