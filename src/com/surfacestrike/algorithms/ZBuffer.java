package com.surfacestrike.algorithms;


public class ZBuffer {
    private final int width, height;
    private final double[] buffer;
    private static final double FAR = Double.MAX_VALUE;

    public ZBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.buffer = new double[width * height];
        clear();
    }

    public void clear() {
        java.util.Arrays.fill(buffer, FAR);
    }

    /**
     * Test and set depth at pixel (x, y)
     * @return true if new depth is closer (should render)
     */
    public boolean testAndSet(int x, int y, double depth) {
        if (x < 0 || x >= width || y < 0 || y >= height) return false;
        int idx = y * width + x;
        if (depth < buffer[idx]) {
            buffer[idx] = depth;
            return true;
        }
        return false;
    }

    /**
     * Test only (don't write)
     */
    public boolean test(int x, int y, double depth) {
        if (x < 0 || x >= width || y < 0 || y >= height) return false;
        return depth < buffer[y * width + x];
    }

    /**
     * Get depth at pixel
     */
    public double getDepth(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return FAR;
        return buffer[y * width + x];
    }

    /**
     * Z-buffer sorting for objects
     * Returns indices sorted by depth (far to near for painters, near to far for Z-buffer)
     */
    public int[] sortByDepth(double[] depths, boolean nearFirst) {
        Integer[] idx = new Integer[depths.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        java.util.Arrays.sort(idx, (a, b) -> {
            double diff = nearFirst ? depths[a] - depths[b] : depths[b] - depths[a];
            return diff < 0 ? -1 : diff > 0 ? 1 : 0;
        });
        int[] result = new int[idx.length];
        for (int i = 0; i < idx.length; i++) result[i] = idx[i];
        return result;
    }

    /**
     * Back-face culling: check if triangle normal faces camera
     * Returns true if face should be rendered
     */
    public boolean backFaceCull(double[] v0, double[] v1, double[] v2, double[] viewDir) {
        // Edge vectors
        double ex1 = v1[0] - v0[0], ey1 = v1[1] - v0[1], ez1 = v1[2] - v0[2];
        double ex2 = v2[0] - v0[0], ey2 = v2[1] - v0[1], ez2 = v2[2] - v0[2];

        // Cross product = face normal
        double nx = ey1*ez2 - ez1*ey2;
        double ny = ez1*ex2 - ex1*ez2;
        double nz = ex1*ey2 - ey1*ex2;

        // Dot with view direction
        double dot = nx*viewDir[0] + ny*viewDir[1] + nz*viewDir[2];
        return dot < 0; // Render if normal points toward camera
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
