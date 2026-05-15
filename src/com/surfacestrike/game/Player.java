package com.surfacestrike.game;

public class Player {
    private final String id;
    private double x, y, z;
    private double rotY, rotX;
    private int health = 100;
    private int kills = 0;
    private long lastShot = 0;
    private static final long SHOOT_COOLDOWN = 200; // ms

    private static final double[][] SPAWN_POINTS = {{8,0,8},{-8,0,8},{8,0,-8},{-8,0,-8}};
    private static int spawnIndex = 0;

    public Player(String id) {
        this.id = id;
        double[] sp = SPAWN_POINTS[spawnIndex++ % SPAWN_POINTS.length];
        this.x = sp[0] + (Math.random() - 0.5);
        this.y = 0;
        this.z = sp[2] + (Math.random() - 0.5);
    }

    public boolean canShoot() {
        return System.currentTimeMillis() - lastShot > SHOOT_COOLDOWN;
    }
    public void recordShot() { lastShot = System.currentTimeMillis(); }
    public void addKill() { kills++; }
    public void takeDamage(int dmg) { health = Math.max(0, health - dmg); }

    public String getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getRotY() { return rotY; }
    public int getHealth() { return health; }
    public int getKills() { return kills; }

    public void setPosition(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    public void setRotation(double rotY) { this.rotY = rotY; }
}
