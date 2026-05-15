package com.surfacestrike.game;

public class Explosion {
    private final double x, y, z;
    private double life = 1.0;
    private final int[][] pattern;

    public Explosion(double x, double y, double z, int[][] pattern) {
        this.x = x; this.y = y; this.z = z;
        this.pattern = pattern;
    }

    public void update(double dt) { life -= dt * 2.0; }
    public boolean isDead() { return life <= 0; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getLife() { return life; }
    public int[][] getPattern() { return pattern; }
}
