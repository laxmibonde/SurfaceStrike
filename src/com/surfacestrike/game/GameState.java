package com.surfacestrike.game;

import com.surfacestrike.algorithms.MidpointCircle;
import java.util.*;
import java.util.concurrent.*;

public class GameState {
    private final List<Enemy> enemies = new CopyOnWriteArrayList<>();
    private final List<Bullet> bullets = new CopyOnWriteArrayList<>();
    private final List<Explosion> explosions = new CopyOnWriteArrayList<>();
    private final List<Block> blocks = new CopyOnWriteArrayList<>();

    public void spawnEnemy(String id, double x, double y, double z, int color) {
        enemies.add(new Enemy(id, x, y, z, color));
    }

    public void initArenaBlocks(MidpointCircle mc) {
        // Outer ring using Midpoint Circle
        List<int[]> ring = mc.generateCircularArena(0, 0, 18, 3);
        int[] colors = {0x44AAFF, 0xFF6644, 0x44FF88, 0xFFCC00, 0xAA44FF, 0xFF4488};
        int ci = 0;
        for (int[] pt : ring) {
            blocks.add(new Block(pt[0]-1, 0, pt[1]-1, 2, 3, 2, colors[ci++ % colors.length]));
        }

        // Inner cover blocks
        int[][] covers = {
            {-4, 0, -4, 2, 2, 2}, {3, 0, -4, 2, 2, 2},
            {-4, 0,  3, 2, 2, 2}, {3, 0,  3, 2, 2, 2},
            {-1, 0,  0, 3, 2, 1}, {-1, 0, -1, 3, 2, 1},
        };
        for (int[] c : covers) {
            blocks.add(new Block(c[0], c[1], c[2], c[3], c[4], c[5], 0x558866));
        }

        // Floor is handled in frontend
        System.out.println("[GAME] Arena: " + blocks.size() + " blocks placed");
    }

    public boolean isBlocked(double x, double z) {
        if (Math.abs(x) > 19 || Math.abs(z) > 19) return true;
        for (Block b : blocks) {
            if (b.blocksMovement(x, z)) return true;
        }
        return false;
    }

    public void addBullet(Bullet b) { bullets.add(b); }
    public void addExplosion(double x, double y, double z, int[][] pattern) {
        explosions.add(new Explosion(x, y, z, pattern));
    }

    public void updateExplosions(double dt) {
        explosions.removeIf(e -> { e.update(dt); return e.isDead(); });
    }

    public List<Enemy> getEnemies() { return enemies; }
    public List<Bullet> getBullets() { return bullets; }
    public List<Explosion> getExplosions() { return explosions; }
    public List<Block> getBlocks() { return blocks; }
}
