package com.surfacestrike.algorithms;

import java.util.*;


public class FloodFill {

    /**
     * Generate explosion pattern using BFS flood fill
     * Returns affected cell coordinates
     */
    public int[][] generateExplosion(int cx, int cz, int radius) {
        Set<String> visited = new HashSet<>();
        Queue<int[]> queue = new LinkedList<>();
        List<int[]> result = new ArrayList<>();

        queue.offer(new int[]{cx, cz, 0});
        visited.add(cx + "," + cz);

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int x = curr[0], z = curr[1], dist = curr[2];

            result.add(new int[]{x, z, dist});

            if (dist >= radius) continue;

            int[][] neighbors = {{x+1,z}, {x-1,z}, {x,z+1}, {x,z-1},
                                 {x+1,z+1}, {x-1,z-1}, {x+1,z-1}, {x-1,z+1}};
            for (int[] n : neighbors) {
                String key = n[0] + "," + n[1];
                if (!visited.contains(key)) {
                    visited.add(key);
                    queue.offer(new int[]{n[0], n[1], dist+1});
                }
            }
        }
        return result.toArray(new int[0][]);
    }

    /**
     * Scanline flood fill on a 2D grid
     * Returns list of filled pixel coords
     */
    public List<int[]> scanlineFill(boolean[][] grid, int startX, int startY, int maxW, int maxH) {
        List<int[]> filled = new ArrayList<>();
        if (startX < 0 || startX >= maxW || startY < 0 || startY >= maxH) return filled;
        if (grid[startY][startX]) return filled;

        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{startX, startY});

        while (!stack.isEmpty()) {
            int[] p = stack.pop();
            int x = p[0], y = p[1];
            if (x < 0 || x >= maxW || y < 0 || y >= maxH || grid[y][x]) continue;
            grid[y][x] = true;
            filled.add(new int[]{x, y});
            stack.push(new int[]{x+1, y});
            stack.push(new int[]{x-1, y});
            stack.push(new int[]{x, y+1});
            stack.push(new int[]{x, y-1});
        }
        return filled;
    }

    /**
     * Boundary fill variant - fills until hitting boundary color
     */
    public List<int[]> boundaryFill(int startX, int startZ, int radius, double[] obstacles) {
        List<int[]> filled = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Queue<int[]> queue = new LinkedList<>();
        queue.offer(new int[]{startX, startZ});

        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            int x = p[0], z = p[1];
            String key = x + "," + z;
            if (visited.contains(key)) continue;

            double dist = Math.sqrt((x-startX)*(x-startX) + (z-startZ)*(z-startZ));
            if (dist > radius) continue;
            visited.add(key);
            filled.add(new int[]{x, z});

            queue.offer(new int[]{x+1, z});
            queue.offer(new int[]{x-1, z});
            queue.offer(new int[]{x, z+1});
            queue.offer(new int[]{x, z-1});
        }
        return filled;
    }
}
