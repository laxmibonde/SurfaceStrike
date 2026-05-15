package com.surfacestrike.algorithms;

/**
 * COHEN-SUTHERLAND LINE CLIPPING
 * CG Syllabus: Clipping
 *
 * Used for: Clipping bullets/rays to arena bounds
 * Also implements: Viewport clipping for rendering
 */
public class ClippingAlgorithm {
    private final double xMin, yMin, xMax, yMax;

    // Region codes
    private static final int INSIDE = 0;
    private static final int LEFT   = 1;
    private static final int RIGHT  = 2;
    private static final int BOTTOM = 4;
    private static final int TOP    = 8;

    public ClippingAlgorithm(double xMin, double yMin, double xMax, double yMax) {
        this.xMin = xMin; this.yMin = yMin;
        this.xMax = xMax; this.yMax = yMax;
    }

    private int computeCode(double x, double y) {
        int code = INSIDE;
        if (x < xMin) code |= LEFT;
        else if (x > xMax) code |= RIGHT;
        if (y < yMin) code |= BOTTOM;
        else if (y > yMax) code |= TOP;
        return code;
    }

    /**
     * Cohen-Sutherland line clipping
     * @return true if line (partially) inside viewport
     * Modified x0,y0,x1,y1 clipped to viewport
     */
    public boolean clipLine(double x0, double y0, double x1, double y1) {
        int code0 = computeCode(x0, y0);
        int code1 = computeCode(x1, y1);

        while (true) {
            if ((code0 | code1) == 0) return true;      // Both inside
            if ((code0 & code1) != 0) return false;     // Both outside same region

            int codeOut = code0 != INSIDE ? code0 : code1;
            double x, y;

            if ((codeOut & TOP) != 0) {
                x = x0 + (x1 - x0) * (yMax - y0) / (y1 - y0);
                y = yMax;
            } else if ((codeOut & BOTTOM) != 0) {
                x = x0 + (x1 - x0) * (yMin - y0) / (y1 - y0);
                y = yMin;
            } else if ((codeOut & RIGHT) != 0) {
                y = y0 + (y1 - y0) * (xMax - x0) / (x1 - x0);
                x = xMax;
            } else {
                y = y0 + (y1 - y0) * (xMin - x0) / (x1 - x0);
                x = xMin;
            }

            if (codeOut == code0) {
                x0 = x; y0 = y;
                code0 = computeCode(x0, y0);
            } else {
                x1 = x; y1 = y;
                code1 = computeCode(x1, y1);
            }
        }
    }

    /**
     * Sutherland-Hodgman polygon clipping
     */
    public double[][] clipPolygon(double[][] polygon) {
        double[][] result = polygon;
        double[][] edges = {
            {xMin, yMin, xMin, yMax},  // Left
            {xMin, yMax, xMax, yMax},  // Top
            {xMax, yMax, xMax, yMin},  // Right
            {xMax, yMin, xMin, yMin}   // Bottom
        };

        for (double[] edge : edges) {
            result = clipPolygonByEdge(result, edge);
            if (result.length == 0) return result;
        }
        return result;
    }

    private double[][] clipPolygonByEdge(double[][] poly, double[] edge) {
        if (poly.length == 0) return poly;
        java.util.List<double[]> output = new java.util.ArrayList<>();

        for (int i = 0; i < poly.length; i++) {
            double[] curr = poly[i];
            double[] prev = poly[(i - 1 + poly.length) % poly.length];

            boolean currInside = isInside(curr, edge);
            boolean prevInside = isInside(prev, edge);

            if (currInside) {
                if (!prevInside) output.add(intersect(prev, curr, edge));
                output.add(curr);
            } else if (prevInside) {
                output.add(intersect(prev, curr, edge));
            }
        }
        return output.toArray(new double[0][]);
    }

    private boolean isInside(double[] p, double[] edge) {
        return (edge[2] - edge[0]) * (p[1] - edge[1]) - (edge[3] - edge[1]) * (p[0] - edge[0]) >= 0;
    }

    private double[] intersect(double[] a, double[] b, double[] edge) {
        double dx = b[0]-a[0], dy = b[1]-a[1];
        double ex = edge[2]-edge[0], ey = edge[3]-edge[1];
        double t = ((edge[0]-a[0])*ey - (edge[1]-a[1])*ex) / (dx*ey - dy*ex);
        return new double[]{a[0]+t*dx, a[1]+t*dy};
    }

    /**
     * Check if point (x,y) is inside the clip rectangle
     */
    public boolean isPointInside(double x, double y) {
        return x >= xMin && x <= xMax && y >= yMin && y <= yMax;
    }
}
