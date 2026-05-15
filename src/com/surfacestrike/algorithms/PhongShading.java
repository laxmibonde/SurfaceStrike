package com.surfacestrike.algorithms;


public class PhongShading {
    // Light position in world space
    private double lightX = 0, lightY = 20, lightZ = 0;

    // Phong coefficients
    private final double Ka = 0.3;   // Ambient
    private final double Kd = 0.6;   // Diffuse
    private final double Ks = 0.4;   // Specular
    private final int    n  = 32;    // Shininess

    // Viewer position (approximated)
    private final double viewX = 0, viewY = 10, viewZ = 20;

    /**
     * Compute Phong-shaded RGB for a surface point
     * @param px, py, pz  - surface point
     * @param nx, ny, nz  - surface normal
     * @param baseColor   - 0xRRGGBB
     * @return int[]{r, g, b}
     */
    public int[] compute(double px, double py, double pz,
                         double nx, double ny, double nz,
                         int baseColor) {
        double r = ((baseColor >> 16) & 0xFF) / 255.0;
        double g = ((baseColor >> 8) & 0xFF) / 255.0;
        double b = (baseColor & 0xFF) / 255.0;

        // Normalize normal
        double nLen = Math.sqrt(nx*nx + ny*ny + nz*nz);
        if (nLen < 0.001) nLen = 1;
        nx /= nLen; ny /= nLen; nz /= nLen;

        // Light vector L
        double lx = lightX - px, ly = lightY - py, lz = lightZ - pz;
        double lLen = Math.sqrt(lx*lx + ly*ly + lz*lz);
        if (lLen > 0) { lx /= lLen; ly /= lLen; lz /= lLen; }

        // Dot product N·L
        double NdotL = Math.max(0, nx*lx + ny*ly + nz*lz);

        // Reflection vector R = 2(N·L)N - L
        double rx = 2*NdotL*nx - lx;
        double ry = 2*NdotL*ny - ly;
        double rz = 2*NdotL*nz - lz;

        // View vector V
        double vx = viewX - px, vy = viewY - py, vz = viewZ - pz;
        double vLen = Math.sqrt(vx*vx + vy*vy + vz*vz);
        if (vLen > 0) { vx /= vLen; vy /= vLen; vz /= vLen; }

        // Dot product R·V
        double RdotV = Math.max(0, rx*vx + ry*vy + rz*vz);
        double specular = Math.pow(RdotV, n);

        // Final Phong formula per channel
        int fr = clamp((Ka*r + Kd*NdotL*r + Ks*specular) * 255);
        int fg = clamp((Ka*g + Kd*NdotL*g + Ks*specular) * 255);
        int fb = clamp((Ka*b + Kd*NdotL*b + Ks*specular) * 255);

        return new int[]{fr, fg, fb};
    }

    /**
     * Gouraud shading - compute at vertices then interpolate
     */
    public int[] gouraud(double[] vertex1, double[] normal1,
                          double[] vertex2, double[] normal2,
                          double[] vertex3, double[] normal3,
                          double u, double v, int baseColor) {
        int[] c1 = compute(vertex1[0], vertex1[1], vertex1[2], normal1[0], normal1[1], normal1[2], baseColor);
        int[] c2 = compute(vertex2[0], vertex2[1], vertex2[2], normal2[0], normal2[1], normal2[2], baseColor);
        int[] c3 = compute(vertex3[0], vertex3[1], vertex3[2], normal3[0], normal3[1], normal3[2], baseColor);
        double w = 1 - u - v;
        return new int[]{
            (int)(c1[0]*w + c2[0]*u + c3[0]*v),
            (int)(c1[1]*w + c2[1]*u + c3[1]*v),
            (int)(c1[2]*w + c2[2]*u + c3[2]*v)
        };
    }

    public void setLightPosition(double x, double y, double z) {
        this.lightX = x; this.lightY = y; this.lightZ = z;
    }

    private int clamp(double v) {
        return (int) Math.max(0, Math.min(255, v));
    }
}
