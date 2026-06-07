package com.woe.order_service.feign;

import com.woe.order_service.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service",
        fallback = InventoryServiceFallback.class,
        configuration = FeignClientConfig.class)
public interface InventoryServiceClient {

    @GetMapping("/api/grid/{warehouseId}/load")
    int[][] loadGrid(@PathVariable Long warehouseId);

    @GetMapping("/api/grid/{warehouseId}/dispatch")
    int[] getDispatchPoint(@PathVariable Long warehouseId);

    @GetMapping("/api/pathfinding/{warehouseId}/optimal-pick-path")
    String getOptimalPickPath(@PathVariable Long warehouseId);
}