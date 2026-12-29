package io.github.rakjsu.unburden.core;

/** Remembers the last value of each point of a plane, in a fixed amount of memory. Many threads may use it at once: a slot is replaced whole, so the worst case is working a value out again. */
public final class PointMemo {
    private static final int SIDE = 32;

    public record Point(int x, int z, float value) {}

    private final Point[] slots = new Point[SIDE * SIDE];

    private static int slot(int x, int z) { return (x & SIDE - 1) * SIDE + (z & SIDE - 1); }

    /** The point, or null if it was never seen or gave its place to another. */
    public Point get(int x, int z) {
        Point p = slots[slot(x, z)];
        return p != null && p.x == x && p.z == z ? p : null;
    }

    public float put(int x, int z, float value) {
        slots[slot(x, z)] = new Point(x, z, value);
        return value;
    }
}
