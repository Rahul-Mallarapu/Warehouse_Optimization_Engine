package com.woe.inventory_service.service;

import com.woe.inventory_service.model.CellType;
import com.woe.inventory_service.model.GridCell;
import com.woe.inventory_service.model.Warehouse;
import com.woe.inventory_service.repository.GridCellRepository;
import com.woe.inventory_service.repository.WarehouseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GridService {

    private final GridCellRepository gridCellRepository;
    private final WarehouseRepository warehouseRepository;

    public GridService(GridCellRepository gridCellRepository,
                       WarehouseRepository warehouseRepository) {
        this.gridCellRepository = gridCellRepository;
        this.warehouseRepository = warehouseRepository;
    }

    // Save grid cells for a warehouse
    @PreAuthorize("hasAuthority('ADMIN')")
    public String saveGrid(Long warehouseId, List<GridCell> cells) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));
        cells.forEach(cell -> cell.setWarehouse(warehouse));
        gridCellRepository.saveAll(cells);
        return "Grid saved successfully with " + cells.size() + " cells";
    }

    // Load grid as int[][] matrix
    // DISPATCH=0, AISLE=1, BIN=2, BLOCKED=-1
    public int[][] loadGrid(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new RuntimeException("Warehouse not found"));

        int rows = warehouse.getRows();
        int cols = warehouse.getCols();
        int[][] grid = new int[rows][cols];

        List<GridCell> cells = gridCellRepository.findByWarehouseId(warehouseId);
        for (GridCell cell : cells) {
            int value = switch (cell.getCellType()) {
                case DISPATCH -> 0;
                case AISLE    -> 1;
                case BIN      -> 2;
                case BLOCKED  -> -1;
            };
            grid[cell.getRowIndex()][cell.getColIndex()] = value;
        }
        return grid;
    }

    // Get dispatch point [row, col]
    public int[] getDispatchPoint(Long warehouseId) {
        return gridCellRepository.findByWarehouseId(warehouseId)
                .stream()
                .filter(c -> c.getCellType() == CellType.DISPATCH)
                .findFirst()
                .map(c -> new int[]{c.getRowIndex(), c.getColIndex()})
                .orElseThrow(() -> new RuntimeException("No dispatch point found"));
    }

    // Get all bin locations as list of [row, col]
    public List<int[]> getAllBinLocations(Long warehouseId) {
        return gridCellRepository.findByWarehouseId(warehouseId)
                .stream()
                .filter(c -> c.getCellType() == CellType.BIN)
                .map(c -> new int[]{c.getRowIndex(), c.getColIndex()})
                .toList();
    }

    // Print grid to console (for debugging)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'STAFF')")
    public String printGrid(Long warehouseId) {
        int[][] grid = loadGrid(warehouseId);
        StringBuilder sb = new StringBuilder();
        sb.append("\nWarehouse Grid (ID: ").append(warehouseId).append(")\n");
        sb.append("Legend: D=Dispatch, A=Aisle, B=Bin, X=Blocked\n\n");
        for (int[] row : grid) {
            for (int cell : row) {
                String symbol = switch (cell) {
                    case 0  -> " D ";
                    case 1  -> " A ";
                    case 2  -> " B ";
                    case -1 -> " X ";
                    default -> " ? ";
                };
                sb.append(symbol);
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}