package com.surfacestrike.engine;

import com.surfacestrike.algorithms.*;
import com.surfacestrike.game.*;
import com.surfacestrike.network.GameServer;

import java.util.*;
import java.util.concurrent.*;

/**
 * GAME ENGINE - Core game loop running at 60 TPS
 * Integrates all CG algorithms into gameplay
 */
public class GameEngine {
    private static final int TPS = 60;
    private static final long TICK_NS = 1_000_000_000L / TPS;

    private final GameServer server;
    private final GameState gameState;
    private final Map<String, Player> players = new ConcurrentHashMap<>();

    // CG Algorithm modules
    private final BresenhamAlgorithm bresenham;
    private final MidpointCircle midpointCircle;
    private final PhongShading phongShading;
    private final ZBuffer zBuffer;
    private final PerspectiveProjection perspective;
    private final FloodFill floodFill;
    private final Transformations transformations;
    private final ClippingAlgorithm clipping;
    private final EnemyAI enemyAI;

    private volatile boolean running = false;

    public GameEngine(GameServer server) {
        this.server = server;
        this.gameState = new GameState();

        // Initialize all CG algorithms
        this.bresenham = new BresenhamAlgorithm();
        this.midpointCircle = new MidpointCircle();
        this.phongShading = new PhongShading();
        this.zBuffer = new ZBuffer(800, 600);
        this.perspective = new PerspectiveProjection(800, 600, 90.0, 0.1, 100.0);
        this.floodFill = new FloodFill();
        this.transformations = new Transformations();
        this.clipping = new ClippingAlgorithm(0, 0, 800, 600);
        this.enemyAI = new EnemyAI(gameState, bresenham);

        initArena();
        System.out.println("[ENGINE] Game Engine initialized with all CG algorithms");
    }

    private void initArena() {
        // Spawn enemies
        gameState.spawnEnemy("enemy_1", 10, 0, 10, 0xFF4444);
        gameState.spawnEnemy("enemy_2", -8, 0, 5, 0xFF8800);
        gameState.spawnEnemy("enemy_3", 5, 0, -10, 0xAA44FF);
        gameState.spawnEnemy("enemy_4", -5, 0, -8, 0xFF4488);

        // Place arena blocks
        gameState.initArenaBlocks(midpointCircle);
        System.out.println("[ENGINE] Arena initialized");
    }

    public void start() {
        running = true;
        System.out.println("[ENGINE] Game loop started at " + TPS + " TPS");
        long lastTime = System.nanoTime();
        long accumulator = 0;

        while (running) {
            long now = System.nanoTime();
            accumulator += now - lastTime;
            lastTime = now;

            while (accumulator >= TICK_NS) {
                tick();
                accumulator -= TICK_NS;
            }

            long sleep = (TICK_NS - accumulator) / 1_000_000;
            if (sleep > 0) {
                try { Thread.sleep(sleep); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    private void tick() {
        double dt = 1.0 / TPS;

        // Update enemy AI
        enemyAI.update(dt, players);

        // Update bullets
        updateBullets(dt);

        // Update explosions
        gameState.updateExplosions(dt);

        // Check collisions
        checkCollisions();

        // Rebuild render data using CG algorithms
        String state = buildStateJSON();
        server.broadcast(state);
    }

    private void updateBullets(double dt) {
        List<Bullet> toRemove = new ArrayList<>();
        for (Bullet bullet : gameState.getBullets()) {
            bullet.update(dt);

            // Use Bresenham to trace bullet path for collision
            List<int[]> path = bresenham.line3D(
                (int)(bullet.getPrevX() * 10), (int)(bullet.getPrevY() * 10), (int)(bullet.getPrevZ() * 10),
                (int)(bullet.getX() * 10), (int)(bullet.getY() * 10), (int)(bullet.getZ() * 10)
            );

            // Clip bullet path
            if (!clipping.clipLine(bullet.getPrevX(), bullet.getPrevZ(), bullet.getX(), bullet.getZ())) {
                if (bullet.isOutOfBounds()) { toRemove.add(bullet); continue; }
            }

            if (bullet.getLifetime() <= 0) toRemove.add(bullet);
        }
        gameState.getBullets().removeAll(toRemove);
    }

    private void checkCollisions() {
        List<Bullet> hitBullets = new ArrayList<>();

        for (Bullet bullet : gameState.getBullets()) {
            // Check enemy hits
            for (Enemy enemy : gameState.getEnemies()) {
                if (!enemy.isAlive()) continue;
                double dx = bullet.getX() - enemy.getX();
                double dz = bullet.getZ() - enemy.getZ();
                double dist = Math.sqrt(dx*dx + dz*dz);

                if (dist < 1.2) {
                    enemy.takeDamage(25);
                    // Flood fill explosion effect
                    int[][] explosionPattern = floodFill.generateExplosion(
                        (int)enemy.getX(), (int)enemy.getZ(), 3
                    );
                    gameState.addExplosion(enemy.getX(), enemy.getY(), enemy.getZ(), explosionPattern);
                    hitBullets.add(bullet);

                    if (!enemy.isAlive()) {
                        String shooter = bullet.getShooterId();
                        Player p = players.get(shooter);
                        if (p != null) p.addKill();
                        System.out.println("[GAME] Enemy " + enemy.getId() + " killed by " + shooter);
                        // Schedule respawn
                        scheduleEnemyRespawn(enemy);
                    }
                    break;
                }
            }

            // Check block hits
            for (Block block : gameState.getBlocks()) {
                if (block.intersects(bullet.getX(), bullet.getY(), bullet.getZ())) {
                    int[][] explosionPattern = floodFill.generateExplosion(
                        (int)bullet.getX(), (int)bullet.getZ(), 2
                    );
                    gameState.addExplosion(bullet.getX(), bullet.getY(), bullet.getZ(), explosionPattern);
                    hitBullets.add(bullet);
                    break;
                }
            }
        }
        gameState.getBullets().removeAll(hitBullets);
    }

    private void scheduleEnemyRespawn(Enemy enemy) {
        new Thread(() -> {
            try {
                Thread.sleep(3000);
                enemy.respawn();
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }).start();
    }

    public void processInput(String playerId, String message) {
        Player player = players.get(playerId);
        if (player == null) return;

        // Parse JSON command
        String type = extractField(message, "type");
        if (type == null) return;

        switch (type) {
            case "move" -> {
                double dx = parseDouble(message, "dx");
                double dz = parseDouble(message, "dz");
                double rotY = parseDouble(message, "rotY");

                // Apply 3D transformation matrix
                double[] newPos = transformations.applyMovement(
                    player.getX(), player.getY(), player.getZ(),
                    dx, dz, rotY
                );

                // Collision check with blocks
                if (!gameState.isBlocked(newPos[0], newPos[2])) {
                    player.setPosition(newPos[0], newPos[1], newPos[2]);
                }
                player.setRotation(rotY);
            }
            case "shoot" -> {
                if (player.canShoot()) {
                    double rotY = parseDouble(message, "rotY");
                    double rotX = parseDouble(message, "rotX");
                    Bullet bullet = new Bullet(
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        rotY, rotX, playerId
                    );
                    gameState.addBullet(bullet);
                    player.recordShot();
                }
            }
            case "ping" -> {
                // Heartbeat
            }
        }
    }

    private String buildStateJSON() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"state\",");

        // Players
        sb.append("\"players\":[");
        boolean first = true;
        for (Player p : players.values()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"id\":\"").append(p.getId()).append("\",");
            sb.append("\"x\":").append(fmt(p.getX())).append(",");
            sb.append("\"y\":").append(fmt(p.getY())).append(",");
            sb.append("\"z\":").append(fmt(p.getZ())).append(",");
            sb.append("\"rotY\":").append(fmt(p.getRotY())).append(",");
            sb.append("\"health\":").append(p.getHealth()).append(",");
            sb.append("\"kills\":").append(p.getKills()).append("}");
        }
        sb.append("],");

        // Enemies
        sb.append("\"enemies\":[");
        first = true;
        for (Enemy e : gameState.getEnemies()) {
            if (!first) sb.append(",");
            first = false;
            double[] projected = perspective.project(e.getX(), e.getY(), e.getZ(), 0, 0, 0);
            // Phong shading for enemy color
            int[] shaded = phongShading.compute(
                e.getX(), e.getY(), e.getZ(),
                0, 1, 0,
                e.getBaseColor()
            );
            sb.append("{\"id\":\"").append(e.getId()).append("\",");
            sb.append("\"x\":").append(fmt(e.getX())).append(",");
            sb.append("\"y\":").append(fmt(e.getY())).append(",");
            sb.append("\"z\":").append(fmt(e.getZ())).append(",");
            sb.append("\"health\":").append(e.getHealth()).append(",");
            sb.append("\"alive\":").append(e.isAlive()).append(",");
            sb.append("\"color\":\"rgb(").append(shaded[0]).append(",").append(shaded[1]).append(",").append(shaded[2]).append(")\"}");
        }
        sb.append("],");

        // Bullets
        sb.append("\"bullets\":[");
        first = true;
        for (Bullet b : gameState.getBullets()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"x\":").append(fmt(b.getX())).append(",");
            sb.append("\"y\":").append(fmt(b.getY())).append(",");
            sb.append("\"z\":").append(fmt(b.getZ())).append("}");
        }
        sb.append("],");

        // Explosions
        sb.append("\"explosions\":[");
        first = true;
        for (Explosion ex : gameState.getExplosions()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{\"x\":").append(fmt(ex.getX())).append(",");
            sb.append("\"y\":").append(fmt(ex.getY())).append(",");
            sb.append("\"z\":").append(fmt(ex.getZ())).append(",");
            sb.append("\"life\":").append(fmt(ex.getLife())).append("}");
        }
        sb.append("],");

        // Blocks
        sb.append("\"blocks\":[");
        first = true;
        for (Block block : gameState.getBlocks()) {
            if (!first) sb.append(",");
            first = false;
            int[] shaded = phongShading.compute(block.getX(), block.getY(), block.getZ(), 0, 1, 0, block.getColor());
            sb.append("{\"x\":").append(block.getX()).append(",");
            sb.append("\"y\":").append(block.getY()).append(",");
            sb.append("\"z\":").append(block.getZ()).append(",");
            sb.append("\"w\":").append(block.getW()).append(",");
            sb.append("\"h\":").append(block.getH()).append(",");
            sb.append("\"d\":").append(block.getD()).append(",");
            sb.append("\"color\":\"rgb(").append(shaded[0]).append(",").append(shaded[1]).append(",").append(shaded[2]).append(")\"}");
        }
        sb.append("],");

        // Algorithm info
        sb.append("\"algo\":{");
        sb.append("\"bullets\":").append(gameState.getBullets().size()).append(",");
        sb.append("\"enemies\":").append(gameState.getEnemies().stream().filter(Enemy::isAlive).count()).append(",");
        sb.append("\"explosions\":").append(gameState.getExplosions().size());
        sb.append("}");

        sb.append("}");
        return sb.toString();
    }

    public void addPlayer(String id) {
        players.put(id, new Player(id));
        System.out.println("[ENGINE] Player joined: " + id + " (total: " + players.size() + ")");
    }

    public void removePlayer(String id) {
        players.remove(id);
        System.out.println("[ENGINE] Player left: " + id);
    }

    private String extractField(String json, String key) {
        String search = "\"" + key + "\":\"";
        int idx = json.indexOf(search);
        if (idx == -1) {
            search = "\"" + key + "\":";
            idx = json.indexOf(search);
            if (idx == -1) return null;
            int start = idx + search.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end).trim().replace("\"", "");
        }
        int start = idx + search.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    private double parseDouble(String json, String key) {
        String val = extractField(json, key);
        if (val == null) return 0;
        try { return Double.parseDouble(val); } catch (Exception e) { return 0; }
    }

    private String fmt(double v) {
        return String.format("%.3f", v);
    }
}
