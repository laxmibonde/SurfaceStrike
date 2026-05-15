package com.surfacestrike.algorithms;

import java.util.*;


public class MidpointCircle {

    /**
     * Returns all integer points on circle circumference
     */
    public List<int[]> circumference(int cx, int cz, int r) {
        List<int[]> pts = new ArrayList<>();
        int x = r, z = 0;
        int P = 1 - r;

        pts.add(new int[]{cx + r, cz});
        pts.add(new int[]{cx - r, cz});
        pts.add(new int[]{cx, cz + r});
        pts.add(new int[]{cx, cz - r});

        while (x > z) {
            z++;
            if (P <= 0) {
                P += 2 * z + 1;
            } else {
                x--;
                P += 2 * z - 2 * x + 1;
            }
            if (x < z) break;
            addOctants(pts, cx, cz, x, z);
        }
        return pts;
    }

    /**
     * Returns all points inside circle (filled)
     * Uses scanline fill per row
     */
    public List<int[]> filled(int cx, int cz, int r) {
        List<int[]> pts = new ArrayList<>();
        for (int z = -r; z <= r; z++) {
            int halfW = (int) Math.round(Math.sqrt(r * r - z * z));
            for (int x = -halfW; x <= halfW; x++) {
                pts.add(new int[]{cx + x, cz + z});
            }
        }
        return pts;
    }

    /**
     * Generate circular arena layout - returns block positions
     */
    public List<int[]> generateCircularArena(int cx, int cz, int r, int spacing) {
        List<int[]> blocks = new ArrayList<>();
        List<int[]> circPts = circumference(cx, cz, r);

        // Only take every nth point for sparse placement
        for (int i = 0; i < circPts.size(); i += spacing) {
            blocks.add(circPts.get(i));
        }
        return blocks;
    }

    private void addOctants(List<int[]> pts, int cx, int cz, int x, int z) {
        pts.add(new int[]{cx + x, cz + z});
        pts.add(new int[]{cx - x, cz + z});
        pts.add(new int[]{cx + x, cz - z});
        pts.add(new int[]{cx - x, cz - z});
        pts.add(new int[]{cx + z, cz + x});
        pts.add(new int[]{cx - z, cz + x});
        pts.add(new int[]{cx + z, cz - x});
        pts.add(new int[]{cx - z, cz - x});
    }
}
