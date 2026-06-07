package com.woe.inventory_service.service;

import com.woe.inventory_service.dto.OptimalPickPath;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PickPathOptimizer {

    private final DijkstraPathfinder dijkstra;

    public PickPathOptimizer(DijkstraPathfinder dijkstra) {
        this.dijkstra = dijkstra;
    }

    /**
     * Nearest Neighbor heuristic — decides optimal bin visit order.
     * Dijkstra finds shortest path for each leg of the journey.
     *
     * Journey: dispatch → bin1 → bin2 → bin3 → dispatch
     */
    public OptimalPickPath optimize(int[][] grid, int[] dispatch, List<int[]> binLocations) {

        List<int[]> unvisited = new ArrayList<>(binLocations);
        List<int[]> visitOrder = new ArrayList<>();
        List<List<int[]>> allLegs = new ArrayList<>();
        int totalDistance = 0;

        int[] current = dispatch;

        // Step 1 — Visit all bins using Nearest Neighbor
        while (!unvisited.isEmpty()) {
            int[] nearest = null;
            int minDist = Integer.MAX_VALUE;
            List<int[]> bestLeg = null;

            for (int[] bin : unvisited) {
                List<int[]> leg = dijkstra.findShortestPath(grid, current, bin);
                if (!leg.isEmpty() && leg.size() - 1 < minDist) {
                    minDist = leg.size() - 1;
                    nearest = bin;
                    bestLeg = leg;
                }
            }

            if (nearest == null) break; // remaining bins unreachable

            visitOrder.add(nearest);
            allLegs.add(bestLeg);
            totalDistance += minDist;
            unvisited.remove(nearest);
            current = nearest;
        }

        // Step 2 — Return to dispatch
        List<int[]> returnLeg = dijkstra.findShortestPath(grid, current, dispatch);
        if (!returnLeg.isEmpty()) {
            allLegs.add(returnLeg);
            totalDistance += returnLeg.size() - 1;
        }

        return new OptimalPickPath(visitOrder, allLegs, totalDistance);
    }
}