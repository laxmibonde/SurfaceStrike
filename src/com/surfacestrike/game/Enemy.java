package com.surfacestrike.game;

public class Enemy {
    private final String id;
    private double x, y, z;
    private final double spawnX, spawnZ;
    private double rotY;
    private int health = 100;
    private final int baseColor;
    private double[] patrolTarget;
    private boolean alive = true;

    public Enemy(String id, double x, double y, double z, int color) {
        this.id = id;
        this.x = x; this.y = y; this.z = z;
        this.spawnX = x; this.spawnZ = z;
        this.baseColor = color;
    }

    public void takeDamage(int dmg) {
        health = Math.max(0, health - dmg);
        if (health <= 0) alive = false;
    }

    public void respawn() {
        health = 100;
        alive = true;
        x = spawnX; z = spawnZ;
    }

    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getSpawnX() { return spawnX; }
    public double getSpawnZ() { return spawnZ; }
    public int getHealth() { return health; }
    public int getBaseColor() { return baseColor; }
    public boolean isAlive() { return alive; }
    public double[] getPatrolTarget() { return patrolTarget; }

    public void setPosition(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    public void setRotation(double r) { this.rotY = r; }
    public void setPatrolTarget(double[] t) { this.patrolTarget = t; }
}
