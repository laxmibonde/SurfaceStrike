package com.surfacestrike.algorithms;

import com.surfacestrike.game.*;
import java.util.*;


public class EnemyAI {
    private final GameState gameState;
    private final BresenhamAlgorithm bresenham;
    private final Random random = new Random();

    private static final double SPEED = 2.5;
    private static final double DETECT_RANGE = 15.0;
    private static final double ATTACK_RANGE = 3.0;

    public EnemyAI(GameState gameState, BresenhamAlgorithm bresenham) {
        this.gameState = gameState;
        this.bresenham = bresenham;
    }

    public void update(double dt, Map<String, Player> players) {
        for (Enemy enemy : gameState.getEnemies()) {
            if (!enemy.isAlive()) continue;

            Player target = findNearestPlayer(enemy, players);
            if (target != null) {
                chasePlayer(enemy, target, dt);
            } else {
                patrol(enemy, dt);
            }
        }
    }

    private Player findNearestPlayer(Enemy enemy, Map<String, Player> players) {
        Player nearest = null;
        double minDist = DETECT_RANGE;

        for (Player p : players.values()) {
            double dx = p.getX() - enemy.getX();
            double dz = p.getZ() - enemy.getZ();
            double dist = Math.sqrt(dx*dx + dz*dz);

            if (dist < minDist) {
                // Line of sight check using Bresenham
                if (hasLineOfSight(enemy, p)) {
                    nearest = p;
                    minDist = dist;
                }
            }
        }
        return nearest;
    }

    private boolean hasLineOfSight(Enemy enemy, Player player) {
        int ex = (int)(enemy.getX() * 2);
        int ez = (int)(enemy.getZ() * 2);
        int px = (int)(player.getX() * 2);
        int pz = (int)(player.getZ() * 2);

        List<int[]> line = bresenham.line2D(ex, ez, px, pz);
        for (int[] pt : line) {
            double wx = pt[0] / 2.0, wz = pt[1] / 2.0;
            if (gameState.isBlocked(wx, wz)) return false;
        }
        return true;
    }

    private void chasePlayer(Enemy enemy, Player target, double dt) {
        double dx = target.getX() - enemy.getX();
        double dz = target.getZ() - enemy.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);

        if (dist > ATTACK_RANGE) {
            double nx = dx / dist;
            double nz = dz / dist;
            double newX = enemy.getX() + nx * SPEED * dt;
            double newZ = enemy.getZ() + nz * SPEED * dt;

            if (!gameState.isBlocked(newX, newZ)) {
                enemy.setPosition(newX, 0, newZ);
            } else {
                // Try sliding around obstacle
                if (!gameState.isBlocked(newX, enemy.getZ())) enemy.setPosition(newX, 0, enemy.getZ());
                else if (!gameState.isBlocked(enemy.getX(), newZ)) enemy.setPosition(enemy.getX(), 0, newZ);
            }
        }

        // Face player
        double angle = Math.atan2(dx, dz);
        enemy.setRotation(angle);
    }

    private void patrol(Enemy enemy, double dt) {
        // Move towards patrol target, set new target when reached
        double[] patrol = enemy.getPatrolTarget();
        if (patrol == null || reachedTarget(enemy, patrol)) {
            patrol = newPatrolTarget(enemy);
            enemy.setPatrolTarget(patrol);
        }

        double dx = patrol[0] - enemy.getX();
        double dz = patrol[1] - enemy.getZ();
        double dist = Math.sqrt(dx*dx + dz*dz);
        if (dist < 0.1) return;

        double nx = dx/dist, nz = dz/dist;
        double newX = enemy.getX() + nx * SPEED * 0.5 * dt;
        double newZ = enemy.getZ() + nz * SPEED * 0.5 * dt;

        if (!gameState.isBlocked(newX, newZ)) {
            enemy.setPosition(newX, 0, newZ);
        }
    }

    private boolean reachedTarget(Enemy enemy, double[] target) {
        double dx = target[0] - enemy.getX();
        double dz = target[1] - enemy.getZ();
        return Math.sqrt(dx*dx + dz*dz) < 1.0;
    }

    private double[] newPatrolTarget(Enemy enemy) {
        double angle = random.nextDouble() * Math.PI * 2;
        double radius = 3 + random.nextDouble() * 5;
        return new double[]{
            enemy.getSpawnX() + Math.cos(angle) * radius,
            enemy.getSpawnZ() + Math.sin(angle) * radius
        };
    }
}
