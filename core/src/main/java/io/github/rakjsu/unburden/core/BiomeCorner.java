package io.github.rakjsu.unburden.core;

/**
 * The game stores a biome every 4 blocks and, so borders don't come out square, picks for each block one of the 8 surrounding corners, with the
 * distance jittered by the seed. The choice here is the same, but only corners that can still win get jittered.
 */
public final class BiomeCorner {
    private static final long MUL = 6364136223846793005L, ADD = 1442695040888963407L;
    /** The jitter moves each axis by less than 0.45. The slack covers rounding. */
    private static final double REACH = 0.4500001;

    private BiomeCorner() {}

    /** The chosen corner, 0 to 7: bit 4 adds one in x, bit 2 in y, bit 1 in z. The coordinates already have 2 subtracted. */
    public static int pick(long seed, int x, int y, int z) {
        int qx = x >> 2, qy = y >> 2, qz = z >> 2;
        double fx = (x & 3) / 4.0, fy = (y & 3) / 4.0, fz = (z & 3) / 4.0;
        // Start with the nearest corner: it almost always wins and rules out the others without any math.
        int first = (fx > 0.5 ? 4 : 0) | (fy > 0.5 ? 2 : 0) | (fz > 0.5 ? 1 : 0);
        int best = first;
        double least = distance(seed, qx, qy, qz, fx, fy, fz, first);
        for (int c = 0; c < 8; c++) {
            if (c == first || floor(fx, c & 4) + floor(fy, c & 2) + floor(fz, c & 1) > least) continue;
            double d = distance(seed, qx, qy, qz, fx, fy, fz, c);
            if (d < least || d == least && c < best) {      // on a tie, the game keeps the lower number
                least = d;
                best = c;
            }
        }
        return best;
    }

    /** The smallest square this axis can give, whatever the jitter is. */
    private static double floor(double f, int bit) {
        double away = (bit == 0 ? f : 1.0 - f) - REACH;
        return away <= 0 ? 0 : away * away;
    }

    private static double distance(long seed, int qx, int qy, int qz, double fx, double fy, double fz, int c) {
        if ((c & 4) != 0) { qx++; fx -= 1.0; }
        if ((c & 2) != 0) { qy++; fy -= 1.0; }
        if ((c & 1) != 0) { qz++; fz -= 1.0; }
        long h = mix(mix(mix(mix(mix(mix(seed, qx), qy), qz), qx), qy), qz);
        double dx = fx + shift(h);
        h = mix(h, seed);
        double dy = fy + shift(h);
        h = mix(h, seed);
        double dz = fz + shift(h);
        return dz * dz + dy * dy + dx * dx;      // the order of the sum changes the last digit: this is the game's order
    }

    private static long mix(long h, long add) { return h * (h * MUL + ADD) + add; }

    private static double shift(long h) { return ((h >> 24 & 1023) / 1024.0 - 0.5) * 0.9; }
}
