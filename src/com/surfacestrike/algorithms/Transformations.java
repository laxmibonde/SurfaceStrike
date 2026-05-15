package com.surfacestrike.algorithms;


public class Transformations {

   
    public double[] applyMovement(double px, double py, double pz,
                                   double localDx, double localDz, double rotY) {
        // Rotate movement direction by player yaw
        double cosY = Math.cos(rotY);
        double sinY = Math.sin(rotY);

        double worldDx = localDx * cosY + localDz * sinY;
        double worldDz = -localDx * sinY + localDz * cosY;

        return new double[]{px + worldDx, py, pz + worldDz};
    }

   
    public double[] translate(double x, double y, double z, double tx, double ty, double tz) {
        return new double[]{x + tx, y + ty, z + tz};
    }

    
    public double[] rotateY(double x, double y, double z, double theta) {
        double c = Math.cos(theta), s = Math.sin(theta);
        return new double[]{x*c + z*s, y, -x*s + z*c};
    }

   
    public double[] rotateX(double x, double y, double z, double theta) {
        double c = Math.cos(theta), s = Math.sin(theta);
        return new double[]{x, y*c - z*s, y*s + z*c};
    }

    
    public double[] rotateZ(double x, double y, double z, double theta) {
        double c = Math.cos(theta), s = Math.sin(theta);
        return new double[]{x*c - y*s, x*s + y*c, z};
    }

  
    public double[] scale(double x, double y, double z, double sx, double sy, double sz) {
        return new double[]{x*sx, y*sy, z*sz};
    }

    
    public double[] transform4x4(double[] m, double x, double y, double z) {
        double w = m[12]*x + m[13]*y + m[14]*z + m[15];
        if (Math.abs(w) < 0.0001) w = 1;
        return new double[]{
            (m[0]*x + m[1]*y + m[2]*z + m[3]) / w,
            (m[4]*x + m[5]*y + m[6]*z + m[7]) / w,
            (m[8]*x + m[9]*y + m[10]*z + m[11]) / w
        };
    }

   
    public double[] buildViewMatrix(double camX, double camY, double camZ, double yaw) {
        double c = Math.cos(-yaw), s = Math.sin(-yaw);
        // Column-major view matrix
        return new double[]{
            c,  0, -s, 0,
            0,  1,  0, 0,
            s,  0,  c, 0,
            -(c*camX + s*camZ), -camY, -(-s*camX + c*camZ), 1
        };
    }

   
    public double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

   
    public double lerpAngle(double a, double b, double t) {
        double diff = b - a;
        while (diff > Math.PI) diff -= 2 * Math.PI;
        while (diff < -Math.PI) diff += 2 * Math.PI;
        return a + diff * t;
    }
}
