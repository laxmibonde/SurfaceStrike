package com.surfacestrike.game;

public class Block {
    private final int x, y, z;
    private final int w, h, d;
    private final int color;

    public Block(int x, int y, int z, int w, int h, int d, int color) {
        this.x = x; this.y = y; this.z = z;
        this.w = w; this.h = h; this.d = d;
        this.color = color;
    }

    public boolean intersects(double bx, double by, double bz) {
        return bx >= x - 0.5 && bx <= x + w + 0.5 &&
               bz >= z - 0.5 && bz <= z + d + 0.5;
    }

    public boolean blocksMovement(double px, double pz) {
        return px >= x - 0.8 && px <= x + w + 0.8 &&
               pz >= z - 0.8 && pz <= z + d + 0.8;
    }

    public int getX() { return x; } public int getY() { return y; } public int getZ() { return z; }
    public int getW() { return w; } public int getH() { return h; } public int getD() { return d; }
    public int getColor() { return color; }
}
