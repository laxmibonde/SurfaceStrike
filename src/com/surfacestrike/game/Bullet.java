package com.surfacestrike.game;

public class Bullet {
    private double x, y, z;
    private double prevX, prevY, prevZ;
    private final double dirX, dirY, dirZ;
    private final String shooterId;
    private double lifetime = 3.0;
    private static final double SPEED = 25.0;

    public Bullet(double x, double y, double z, double rotY, double rotX, String shooterId) {
        this.x = x; this.y = y; this.z = z;
        this.prevX = x; this.prevY = y; this.prevZ = z;
        this.shooterId = shooterId;
        this.dirX = Math.sin(rotY) * Math.cos(rotX);
        this.dirY = Math.sin(rotX);
        this.dirZ = Math.cos(rotY) * Math.cos(rotX);
    }

    public void update(double dt) {
        prevX = x; prevY = y; prevZ = z;
        x += dirX * SPEED * dt;
        y += dirY * SPEED * dt;
        z += dirZ * SPEED * dt;
        lifetime -= dt;
    }

    public boolean isOutOfBounds() {
        return Math.abs(x) > 30 || Math.abs(z) > 30 || y < -5 || y > 20;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getPrevX() { return prevX; }
    public double getPrevY() { return prevY; }
    public double getPrevZ() { return prevZ; }
    public double getLifetime() { return lifetime; }
    public String getShooterId() { return shooterId; }
}
