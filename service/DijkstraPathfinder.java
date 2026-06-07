package com.woe.inventory_service.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DijkstraPathfinder {

    private static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};

    /**
     * Dijkstra - finds shortest weighted path between two points.
     * Returns list of [row, col] coordinates from start to end.
     * Returns empty list if no path exists.
     */
    public List<int[]> findShortestPath(int[][] grid, int[] start, int[] end) {
        int rows = grid.length;
        int cols = grid[0].length;

        int[][] dist = new int[rows][cols];
        int[][][] prev = new int[rows][cols][2];

        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
        for (int[][] row : prev)
            for (int[] cell : row)
                Arrays.fill(cell, -1);

        // Priority queue: [distance, row, col]
        PriorityQueue<int[]> pq = new PriorityQueue<>(
                Comparator.comparingInt(a -> a[0])
        );

        dist[start[0]][start[1]] = 0;
        pq.offer(new int[]{0, start[0], start[1]});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0], r = curr[1], c = curr[2];

            if (d > dist[r][c]) continue; // stale entry, skip

            if (r == end[0] && c == end[1]) break; // reached destination

            for (int[] dir : DIRECTIONS) {
                int nr = r + dir[0];
                int nc = c + dir[1];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
                if (grid[nr][nc] == -1) continue; // BLOCKED

                int newDist = dist[r][c] + 1;
                if (newDist < dist[nr][nc]) {
                    dist[nr][nc] = newDist;
                    prev[nr][nc] = new int[]{r, c};
                    pq.offer(new int[]{newDist, nr, nc});
                }
            }
        }

        if (dist[end[0]][end[1]] == Integer.MAX_VALUE) {
            return Collections.emptyList(); // no path found
        }

        return reconstructPath(prev, start, end);
    }

    /**
     * Returns just the distance between two points.
     * Returns -1 if no path exists.
     */
    public int getDistance(int[][] grid, int[] start, int[] end) {
        List<int[]> path = findShortestPath(grid, start, end);
        return path.isEmpty() ? -1 : path.size() - 1;
    }

    private List<int[]> reconstructPath(int[][][] prev, int[] start, int[] end) {
        List<int[]> path = new ArrayList<>();
        int[] curr = end;

        while (!(curr[0] == start[0] && curr[1] == start[1])) {
            path.add(0, curr);
            int[] p = prev[curr[0]][curr[1]];
            if (p[0] == -1) break;
            curr = p;
        }

        path.add(0, start);
        return path;
    }
}