package com.woe.order_service.controller;

import com.woe.order_service.model.PickOrder;
import com.woe.order_service.model.PickOrderItem;
import com.woe.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create/{userId}/{warehouseId}")
    public ResponseEntity<PickOrder> createOrder(
            @PathVariable Long userId,
            @PathVariable Long warehouseId,
            @RequestBody List<PickOrderItem> items) {
        return ResponseEntity.ok(orderService.createOrder(userId, warehouseId, items));
    }

    @PutMapping("/assign/{orderId}/{staffId}")
    public ResponseEntity<String> assignOrder(@PathVariable Long orderId,
                                              @PathVariable Long staffId) {
        return ResponseEntity.ok(orderService.assignOrder(orderId, staffId));
    }

    @PutMapping("/start/{orderId}")
    public ResponseEntity<String> startPicking(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.startPicking(orderId));
    }

    @PutMapping("/complete/{orderId}")
    public ResponseEntity<String> completeOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.completeOrder(orderId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PickOrder>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<PickOrder>> getOrdersByStaff(@PathVariable Long staffId) {
        return ResponseEntity.ok(orderService.getOrdersByStaff(staffId));
    }

    @GetMapping("/details/{orderId}")
    public ResponseEntity<PickOrder> getOrderDetails(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderWithDetails(orderId));
    }
}