package com.woe.inventory_service.dto;

import java.util.List;

public class OptimalPickPath {

    private List<int[]> binVisitOrder;
    private List<List<int[]>> allLegs;
    private int totalDistance;

    public OptimalPickPath(List<int[]> binVisitOrder,
                           List<List<int[]>> allLegs,
                           int totalDistance) {
        this.binVisitOrder = binVisitOrder;
        this.allLegs = allLegs;
        this.totalDistance = totalDistance;
    }

    public List<int[]> getBinVisitOrder() { return binVisitOrder; }
    public List<List<int[]>> getAllLegs() { return allLegs; }
    public int getTotalDistance() { return totalDistance; }
}
