package com.surfacestrike.algorithms;

import java.util.*;


public class BresenhamAlgorithm {

    
    public List<int[]> line2D(int x0, int y0, int x1, int y1) {
        List<int[]> points = new ArrayList<>();
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            points.add(new int[]{x0, y0});
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx)  { err += dx; y0 += sy; }
        }
        return points;
    }

    
    public List<int[]> line3D(int x0, int y0, int z0, int x1, int y1, int z1) {
        List<int[]> points = new ArrayList<>();
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int dz = Math.abs(z1 - z0), sz = z0 < z1 ? 1 : -1;
        int dm = Math.max(Math.max(dx, dy), dz), i = dm;
        x1 = y1 = z1 = dm / 2;

        for (; i-- > 0; ) {
            points.add(new int[]{x0, y0, z0});
            x1 -= dx; if (x1 < 0) { x1 += dm; x0 += sx; }
            y1 -= dy; if (y1 < 0) { y1 += dm; y0 += sy; }
            z1 -= dz; if (z1 < 0) { z1 += dm; z0 += sz; }
        }
        return points;
    }

    
    public List<int[]> circle(int cx, int cy, int r) {
        List<int[]> points = new ArrayList<>();
        int x = 0, y = r;
        int d = 3 - 2 * r;

        while (x <= y) {
            addSymmetricPoints(points, cx, cy, x, y);
            if (d < 0) {
                d += 4 * x + 6;
            } else {
                d += 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
        return points;
    }

    private void addSymmetricPoints(List<int[]> pts, int cx, int cy, int x, int y) {
        int[][] sym = {
            {cx+x, cy+y}, {cx-x, cy+y}, {cx+x, cy-y}, {cx-x, cy-y},
            {cx+y, cy+x}, {cx-y, cy+x}, {cx+y, cy-x}, {cx-y, cy-x}
        };
        for (int[] p : sym) pts.add(p);
    }

   
    public boolean rayHitsBox(double ox, double oy, double oz,
                               double dirX, double dirZ,
                               double bx, double bz, double bw, double bd) {
        // Step along ray using Bresenham increments
        double len = Math.sqrt(dirX*dirX + dirZ*dirZ);
        if (len < 0.001) return false;
        double ndx = dirX / len;
        double ndz = dirZ / len;

        for (int step = 0; step < 100; step++) {
            double cx = ox + ndx * step * 0.3;
            double cz = oz + ndz * step * 0.3;
            if (cx >= bx && cx <= bx + bw && cz >= bz && cz <= bz + bd) return true;
            if (step > 50 && Math.abs(cx - bx) > 20) break;
        }
        return false;
    }
}
