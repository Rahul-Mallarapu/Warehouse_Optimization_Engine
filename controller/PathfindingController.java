package com.woe.inventory_service.controller;

import com.woe.inventory_service.dto.OptimalPickPath;
import com.woe.inventory_service.repository.GridCellRepository;
import com.woe.inventory_service.service.DijkstraPathfinder;
import com.woe.inventory_service.service.GridService;
import com.woe.inventory_service.service.PickPathOptimizer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pathfinding")
public class PathfindingController {

    private final GridService gridService;
    private final DijkstraPathfinder dijkstra;
    private final PickPathOptimizer optimizer;
    private final GridCellRepository gridCellRepository;

    public PathfindingController(GridService gridService,
                                 DijkstraPathfinder dijkstra,
                                 PickPathOptimizer optimizer,
                                 GridCellRepository gridCellRepository) {
        this.gridService = gridService;
        this.dijkstra = dijkstra;
        this.optimizer = optimizer;
        this.gridCellRepository = gridCellRepository;
    }

    /**
     * Dijkstra — shortest path between two points
     */
    @GetMapping("/{warehouseId}/shortest-path")
    public ResponseEntity<String> shortestPath(
            @PathVariable Long warehouseId,
            @RequestParam int startRow,
            @RequestParam int startCol,
            @RequestParam int endRow,
            @RequestParam int endCol) {

        int[][] grid = gridService.loadGrid(warehouseId);
        List<int[]> path = dijkstra.findShortestPath(
                grid,
                new int[]{startRow, startCol},
                new int[]{endRow, endCol}
        );

        if (path.isEmpty()) {
            return ResponseEntity.ok("No path found");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Shortest path (").append(path.size() - 1).append(" steps):\n");
        for (int[] step : path) {
            sb.append("[").append(step[0]).append(",").append(step[1]).append("] ");
        }
        return ResponseEntity.ok(sb.toString());
    }

    /**
     * Dijkstra — optimal pick path visiting all bins in a warehouse
     */
    @GetMapping("/{warehouseId}/optimal-pick-path")
    public ResponseEntity<String> optimalPickPath(@PathVariable Long warehouseId) {

        int[][] grid = gridService.loadGrid(warehouseId);
        int[] dispatch = gridService.getDispatchPoint(warehouseId);
        List<int[]> binLocations = gridService.getAllBinLocations(warehouseId);

        if (binLocations.isEmpty()) {
            return ResponseEntity.ok("No bins found in this warehouse");
        }

        OptimalPickPath result = optimizer.optimize(grid, dispatch, binLocations);

        StringBuilder sb = new StringBuilder();
        sb.append("Optimal Pick Path\n");
        sb.append("─────────────────────────────────\n");
        sb.append("Total Distance : ").append(result.getTotalDistance()).append(" steps\n");
        sb.append("Bins to visit  : ").append(result.getBinVisitOrder().size()).append("\n\n");

        sb.append("Visit Order:\n");
        int step = 1;
        for (int[] bin : result.getBinVisitOrder()) {
            sb.append(step++).append(". Bin at [")
                    .append(bin[0]).append(",").append(bin[1]).append("]\n");
        }

        sb.append("\nFull Path:\n");
        for (int i = 0; i < result.getAllLegs().size(); i++) {
            List<int[]> leg = result.getAllLegs().get(i);
            if (i < result.getBinVisitOrder().size()) {
                sb.append("Leg ").append(i + 1).append(" → Bin [")
                        .append(result.getBinVisitOrder().get(i)[0]).append(",")
                        .append(result.getBinVisitOrder().get(i)[1]).append("]:\n");
            } else {
                sb.append("Return to Dispatch:\n");
            }
            for (int[] coord : leg) {
                sb.append("[").append(coord[0]).append(",")
                        .append(coord[1]).append("] ");
            }
            sb.append("\n\n");
        }

        return ResponseEntity.ok(sb.toString());
    }
}