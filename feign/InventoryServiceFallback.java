package com.woe.order_service.feign;

import org.springframework.stereotype.Component;

@Component
public class InventoryServiceFallback implements InventoryServiceClient {

    @Override
    public int[][] loadGrid(Long warehouseId) {
        throw new RuntimeException(
                "Inventory service is unavailable. Cannot load grid.");
    }

    @Override
    public int[] getDispatchPoint(Long warehouseId) {
        throw new RuntimeException(
                "Inventory service is unavailable. Cannot get dispatch point.");
    }

    @Override
    public String getOptimalPickPath(Long warehouseId) {
        return "Inventory service is currently unavailable. " +
                "Pick path optimization cannot be performed. " +
                "Please try again later.";
    }
}