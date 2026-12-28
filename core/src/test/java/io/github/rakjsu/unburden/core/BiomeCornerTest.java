package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class BiomeCornerTest {
    /** The math written out in full, no shortcuts: every corner, in order, and the first smallest wins. */
    private static int slow(long seed, int x, int y, int z) {
        int best = 0;
        double least = Double.POSITIVE_INFINITY;
        for (int c = 0; c < 8; c++) {
            int[] q = {(x >> 2) + (c >> 2), (y >> 2) + (c >> 1 & 1), (z >> 2) + (c & 1)};
            double[] f = {(x & 3) / 4.0 - (c >> 2), (y & 3) / 4.0 - (c >> 1 & 1), (z & 3) / 4.0 - (c & 1)};
            long h = seed;
            for (int i = 0; i < 6; i++) h = step(h, q[i % 3]);
            double[] s = new double[3];
            for (int i = 0; i < 3; i++) {
                if (i > 0) h = step(h, seed);
                s[i] = (Math.floorMod(h >> 24, 1024) / 1024.0 - 0.5) * 0.9;
            }
            double d = sq(f[2] + s[2]) + sq(f[1] + s[1]) + sq(f[0] + s[0]);
            if (least > d) {
                best = c;
                least = d;
            }
        }
        return best;
    }

    private static long step(long h, long add) {
        h *= h * 6364136223846793005L + 1442695040888963407L;
        return h + add;
    }

    private static double sq(double v) { return v * v; }

    @Test
    void sameCornerAsTheLongWay() {
        SplittableRandom r = new SplittableRandom(7);
        for (int i = 0; i < 4_000_000; i++) {
            long seed = r.nextLong();
            int x = r.nextInt(-30_000_000, 30_000_000), y = r.nextInt(-70, 330), z = r.nextInt(-30_000_000, 30_000_000);
            assertEquals(slow(seed, x, y, z), BiomeCorner.pick(seed, x, y, z), () -> seed + " " + x + " " + y + " " + z);
        }
    }

    @Tag("tempo")
    @Test
    void howLong() {
        long sum = 0;
        for (int round = 0; round < 6; round++) {
            long a = System.nanoTime();
            for (int i = 0; i < 5_000_000; i++) sum += slowInline(i);
            long b = System.nanoTime();
            for (int i = 0; i < 5_000_000; i++) sum += BiomeCorner.pick(12345L, i * 31, i & 127, i * 17);
            long c = System.nanoTime();
            System.out.printf("biome: game %.1f ns, ours %.1f ns%n", (b - a) / 5e6, (c - b) / 5e6);
        }
        assertEquals(sum, sum);
    }

    private static int slowInline(int i) { return slow(12345L, i * 31, i & 127, i * 17); }
}
