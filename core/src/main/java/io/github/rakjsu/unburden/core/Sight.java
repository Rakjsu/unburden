package io.github.rakjsu.unburden.core;

/** Answers whether a box is entirely behind opaque blocks, seen from a point. When in doubt, it says it's visible. Belongs to a single thread. */
public final class Sight {
    /** Whether the block fully blocks the view. */
    public interface Opaque { boolean at(int x, int y, int z); }

    /** The distance between sampled points. A one-block gap near the eyes shows a block or more far behind: a third of a block doesn't miss it. */
    private static final double STEP = 0.34, OUT = 0.01, EDGE = 0.02;
    private static final int CELLS = 1 << 15;
    private final long[] places = new long[CELLS];
    private final byte[] known = new byte[CELLS];
    private Opaque world;
    private double ex, ey, ez;
    private int lastX, lastY, lastZ;
    private boolean lastSet;

    /** Starts looking from this point. What was known about the blocks is forgotten. */
    public void from(Opaque world, double x, double y, double z) {
        this.world = world;
        ex = x;
        ey = y;
        ez = z;
        lastSet = false;
        java.util.Arrays.fill(known, (byte) 0);
    }

    /** Release the block lookup between passes while keeping the scratch arrays. */
    public void finish() { world = null; }

    public boolean hidden(double x0, double y0, double z0, double x1, double y1, double z1) {
        if (ex > x0 - 1 && ex < x1 + 1 && ey > y0 - 1 && ey < y1 + 1 && ez > z0 - 1 && ez < z1 + 1) return false;      // right up against it
        if (ex < x0 && !face(0, x0 - OUT, y0, y1, z0, z1) || ex > x1 && !face(0, x1 + OUT, y0, y1, z0, z1)) return false;
        if (ey < y0 && !face(1, y0 - OUT, x0, x1, z0, z1) || ey > y1 && !face(1, y1 + OUT, x0, x1, z0, z1)) return false;
        return !(ez < z0 && !face(2, z0 - OUT, x0, x1, y0, y1) || ez > z1 && !face(2, z1 + OUT, x0, x1, y0, y1));
    }

    /** Whether every sampled point on this side is covered. Only the sides facing the eyes can show. */
    private boolean face(int axis, double at, double a0, double a1, double b0, double b1) {
        int na = Math.max(1, (int) Math.ceil((a1 - a0) / STEP)), nb = Math.max(1, (int) Math.ceil((b1 - b0) / STEP));
        double ea = Math.min(EDGE, (a1 - a0) / 4), eb = Math.min(EDGE, (b1 - b0) / 4);
        for (int i = 0; i <= na; i++) for (int j = 0; j <= nb; j++) {
            // Inside, each row is shifted a bit from its neighbor: if aligned, the points would let thin strips through between them.
            double u = i == 0 || i == na ? i : i + (j + 0.5) / (nb + 1) - 0.5, v = j == 0 || j == nb ? j : j + (i + 0.5) / (na + 1) - 0.5;
            double a = a0 + ea + (a1 - a0 - 2 * ea) * u / na, b = b0 + eb + (b1 - b0 - 2 * eb) * v / nb;
            if (!(axis == 0 ? blocked(at, a, b) : axis == 1 ? blocked(a, at, b) : blocked(a, b, at))) return false;
        }
        return true;
    }

    /** Walks block by block from the eyes to the point, not counting the block the eyes are in. */
    private boolean blocked(double x, double y, double z) {
        double dx = x - ex, dy = y - ey, dz = z - ez;
        if (lastSet && crosses(dx, dy, dz)) return true;      // what blocked the neighboring point usually blocks this one
        int cx = floor(ex), cy = floor(ey), cz = floor(ez);
        int tx = floor(x), ty = floor(y), tz = floor(z);
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double ix = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx), iy = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy), iz = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
        double nx = dx == 0 ? Double.POSITIVE_INFINITY : (dx > 0 ? cx + 1 - ex : ex - cx) * ix;
        double ny = dy == 0 ? Double.POSITIVE_INFINITY : (dy > 0 ? cy + 1 - ey : ey - cy) * iy;
        double nz = dz == 0 ? Double.POSITIVE_INFINITY : (dz > 0 ? cz + 1 - ez : ez - cz) * iz;
        for (int left = Math.abs(tx - cx) + Math.abs(ty - cy) + Math.abs(tz - cz); left > 0; left--) {
            if (nx <= ny && nx <= nz) {
                cx += sx;
                nx += ix;
            } else if (ny <= nz) {
                cy += sy;
                ny += iy;
            } else {
                cz += sz;
                nz += iz;
            }
            if (opaque(cx, cy, cz)) {
                lastX = cx;
                lastY = cy;
                lastZ = cz;
                lastSet = true;
                return true;
            }
        }
        return false;
    }

    /** Whether the line to the point goes through the last block that blocked. */
    private boolean crosses(double dx, double dy, double dz) {
        double in = 0, out = 1;
        for (int k = 0; k < 3; k++) {
            double d = k == 0 ? dx : k == 1 ? dy : dz, lo = k == 0 ? lastX - ex : k == 1 ? lastY - ey : lastZ - ez;
            if (Math.abs(d) < 1e-9) {
                if (lo > 0 || lo + 1 < 0) return false;
                continue;
            }
            double a = lo / d, b = (lo + 1) / d;
            in = Math.max(in, Math.min(a, b));
            out = Math.min(out, Math.max(a, b));
        }
        return out - in > 1e-6;
    }

    private boolean opaque(int x, int y, int z) {
        long place = (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
        int slot = (int) (place * 0x9E3779B97F4A7C15L >>> 49);
        if (known[slot] != 0 && places[slot] == place) return known[slot] == 2;
        boolean o = world.at(x, y, z);
        places[slot] = place;
        known[slot] = (byte) (o ? 2 : 1);
        return o;
    }

    private static int floor(double v) { return (int) Math.floor(v); }
}
