package com.woe.inventory_service.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BfsPathfinder {

    private static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};

    /**
     * BFS - finds shortest path between two points on the grid.
     * Returns list of [row, col] coordinates from start to end.
     * Returns empty list if no path exists.
     */
    public List<int[]> findShortestPath(int[][] grid, int[] start, int[] end) {
        int rows = grid.length;
        int cols = grid[0].length;

        boolean[][] visited = new boolean[rows][cols];
        int[][][] prev = new int[rows][cols][2];

        for (int[][] row : prev)
            for (int[] cell : row)
                Arrays.fill(cell, -1);

        Queue<int[]> queue = new LinkedList<>();
        queue.offer(start);
        visited[start[0]][start[1]] = true;

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int r = curr[0], c = curr[1];

            if (r == end[0] && c == end[1]) {
                return reconstructPath(prev, start, end);
            }

            for (int[] dir : DIRECTIONS) {
                int nr = r + dir[0];
                int nc = c + dir[1];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (visited[nr][nc]) continue;
                if (grid[nr][nc] == -1) continue; // BLOCKED

                visited[nr][nc] = true;
                prev[nr][nc] = new int[]{r, c};
                queue.offer(new int[]{nr, nc});
            }
        }

        return Collections.emptyList(); // no path found
    }

    /**
     * BFS - finds the nearest BIN from a given start point.
     * Returns [row, col] of nearest bin, or null if none found.
     */
    public int[] findNearestBin(int[][] grid, int[] start) {
        int rows = grid.length;
        int cols = grid[0].length;

        boolean[][] visited = new boolean[rows][cols];
        Queue<int[]> queue = new LinkedList<>();

        queue.offer(start);
        visited[start[0]][start[1]] = true;

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int r = curr[0], c = curr[1];

            if (grid[r][c] == 2) { // BIN found
                return new int[]{r, c};
            }

            for (int[] dir : DIRECTIONS) {
                int nr = r + dir[0];
                int nc = c + dir[1];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (visited[nr][nc]) continue;
                if (grid[nr][nc] == -1) continue; // BLOCKED

                visited[nr][nc] = true;
                queue.offer(new int[]{nr, nc});
            }
        }

        return null; // no bin found
    }

    // Reconstruct path from prev array
    private List<int[]> reconstructPath(int[][][] prev, int[] start, int[] end) {
        List<int[]> path = new ArrayList<>();
        int[] curr = end;

        while (curr[0] != -1 && curr[1] != -1) {
            path.add(0, curr);
            int[] p = prev[curr[0]][curr[1]];
            if (Arrays.equals(curr, start)) break;
            curr = p;
        }

        return path;
    }
}