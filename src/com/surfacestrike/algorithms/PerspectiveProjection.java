package com.surfacestrike.algorithms;


public class PerspectiveProjection {
    private final int screenW, screenH;
    private final double fov, near, far;
    private final double f; // focal length
    private final double aspect;

    // Projection matrix elements
    private final double m00, m11, m22, m23;

    public PerspectiveProjection(int w, int h, double fovDeg, double near, double far) {
        this.screenW = w; this.screenH = h;
        this.fov = Math.toRadians(fovDeg);
        this.near = near; this.far = far;
        this.f = 1.0 / Math.tan(fov / 2.0);
        this.aspect = (double) w / h;

        // Precompute matrix values
        this.m00 = f / aspect;
        this.m11 = f;
        this.m22 = (far + near) / (near - far);
        this.m23 = (2 * far * near) / (near - far);
    }

    /**
     * Project a 3D world point to 2D screen coordinates
     * cameraX, cameraY, cameraZ = camera position
     * Returns [screenX, screenY, depth] or null if behind camera
     */
    public double[] project(double wx, double wy, double wz,
                            double camX, double camY, double camZ) {
        // Translate to camera space
        double cx = wx - camX;
        double cy = wy - camY;
        double cz = wz - camZ;

        if (cz >= 0) return null; // Behind camera

        // Apply projection matrix
        double clipX = m00 * cx;
        double clipY = m11 * cy;
        double clipZ = m22 * cz + m23;
        double clipW = -cz; // w = -z in view space

        // Perspective divide
        double ndcX = clipX / clipW;
        double ndcY = clipY / clipW;
        double depth = clipZ / clipW;

        // Viewport transform
        double screenX = (ndcX + 1) * 0.5 * screenW;
        double screenY = (1 - ndcY) * 0.5 * screenH;

        return new double[]{screenX, screenY, depth, clipW};
    }

    /**
     * Project with camera rotation (yaw)
     */
    public double[] projectWithRotation(double wx, double wy, double wz,
                                         double camX, double camY, double camZ,
                                         double yaw) {
        // Translate
        double tx = wx - camX;
        double ty = wy - camY;
        double tz = wz - camZ;

        // Rotate around Y axis (yaw)
        double cosY = Math.cos(-yaw);
        double sinY = Math.sin(-yaw);
        double rx = tx * cosY - tz * sinY;
        double rz = tx * sinY + tz * cosY;

        if (rz >= -0.1) return null; // Behind camera

        double clipX = m00 * rx;
        double clipY = m11 * ty;
        double clipW = -rz;

        double ndcX = clipX / clipW;
        double ndcY = clipY / clipW;
        double depth = rz;

        double screenX = (ndcX + 1) * 0.5 * screenW;
        double screenY = (1 - ndcY) * 0.5 * screenH;

        return new double[]{screenX, screenY, Math.abs(depth), clipW};
    }

    /**
     * Unproject screen coords back to world ray
     */
    public double[] unproject(double sx, double sy) {
        double ndcX = (sx / screenW) * 2 - 1;
        double ndcY = 1 - (sy / screenH) * 2;
        double rayX = ndcX * aspect / f;
        double rayY = ndcY / f;
        double rayZ = -1;
        double len = Math.sqrt(rayX*rayX + rayY*rayY + 1);
        return new double[]{rayX/len, rayY/len, rayZ/len};
    }

    public double getFov() { return fov; }
    public double getNear() { return near; }
    public double getFar() { return far; }
}
