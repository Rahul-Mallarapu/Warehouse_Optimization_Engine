package com.woe.inventory_service.controller;

import com.woe.inventory_service.model.GridCell;
import com.woe.inventory_service.service.BfsPathfinder;
import com.woe.inventory_service.service.GridService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grid")
public class GridController {

    private final GridService gridService;
    private final BfsPathfinder bfsPathfinder;

    public GridController(GridService gridService, BfsPathfinder bfsPathfinder) {
        this.gridService = gridService;
        this.bfsPathfinder = bfsPathfinder;
    }

    // Save grid for a warehouse
    @PostMapping("/{warehouseId}/save")
    public ResponseEntity<String> saveGrid(
            @PathVariable Long warehouseId,
            @RequestBody List<GridCell> cells) {
        return ResponseEntity.ok(gridService.saveGrid(warehouseId, cells));
    }

    // Print grid (visual debug)
    @GetMapping("/{warehouseId}/print")
    public ResponseEntity<String> printGrid(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(gridService.printGrid(warehouseId));
    }

    // Find nearest bin from dispatch using BFS
    @GetMapping("/{warehouseId}/nearest-bin")
    public ResponseEntity<?> findNearestBin(@PathVariable Long warehouseId) {
        int[][] grid = gridService.loadGrid(warehouseId);
        int[] dispatch = gridService.getDispatchPoint(warehouseId);
        int[] nearestBin = bfsPathfinder.findNearestBin(grid, dispatch);

        if (nearestBin == null) {
            return ResponseEntity.ok("No bin found");
        }

        return ResponseEntity.ok(
                "Nearest bin from dispatch: [" + nearestBin[0] + ", " + nearestBin[1] + "]"
        );
    }

    // Find shortest path between two points using BFS
    @GetMapping("/{warehouseId}/path")
    public ResponseEntity<?> findPath(
            @PathVariable Long warehouseId,
            @RequestParam int startRow,
            @RequestParam int startCol,
            @RequestParam int endRow,
            @RequestParam int endCol) {

        int[][] grid = gridService.loadGrid(warehouseId);
        List<int[]> path = bfsPathfinder.findShortestPath(
                grid,
                new int[]{startRow, startCol},
                new int[]{endRow, endCol}
        );

        if (path.isEmpty()) {
            return ResponseEntity.ok("No path found between the two points");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Path found (").append(path.size() - 1).append(" steps):\n");
        for (int[] step : path) {
            sb.append("[").append(step[0]).append(", ").append(step[1]).append("] ");
        }

        return ResponseEntity.ok(sb.toString());
    }

    // Load grid as int[][] — called by order-service via Feign
    @GetMapping("/{warehouseId}/load")
    public ResponseEntity<int[][]> loadGrid(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(gridService.loadGrid(warehouseId));
    }

    // Get dispatch point — called by order-service via Feign
    @GetMapping("/{warehouseId}/dispatch")
    public ResponseEntity<int[]> getDispatchPoint(@PathVariable Long warehouseId) {
        return ResponseEntity.ok(gridService.getDispatchPoint(warehouseId));
    }
}