package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class SightTest {
    private static Sight from(Sight.Opaque w, double x, double y, double z) {
        Sight s = new Sight();
        s.from(w, x, y, z);
        return s;
    }

    @Test
    void wallHidesAndHoleShows() {
        assertTrue(from((x, y, z) -> x == 5, 0.5, 0.5, 0.5).hidden(10, 0, 0, 11, 1, 1));
        assertFalse(from((x, y, z) -> x == 5 && !(y == 0 && z == 0), 0.5, 0.5, 0.5).hidden(10, 0, 0, 11, 1, 1));
        assertFalse(from((x, y, z) -> x == 5 && y < 1, 0.5, 1.6, 0.5).hidden(10, 0, 0, 11, 1, 1), "over the wall");
        assertFalse(from((x, y, z) -> false, 0.5, 0.5, 0.5).hidden(10, 0, 0, 11, 1, 1));
        assertTrue(from((x, y, z) -> x == 9, 0.5, 0.5, 0.5).hidden(10, 0, 0, 11, 1, 1), "up against the wall");
        assertFalse(from((x, y, z) -> x == 10, 0.5, 0.5, 0.5).hidden(10, 0, 0, 11, 1, 1), "the block doesn't hide itself");
    }

    /** Against a crude, slow calculation: thousands of lines to the box. What is really visible must not be reported as hidden. */
    @Test
    void neverHidesWhatIsPlainlySeen() {
        SplittableRandom r = new SplittableRandom(9);
        int hidden = 0, wrong = 0, slivers = 0, total = 6000;
        for (int t = 0; t < total; t++) {
            long seed = r.nextLong();
            int fill = 5 + r.nextInt(40);
            Sight.Opaque w = (x, y, z) -> {
                long h = (x * 73856093L ^ y * 19349663L ^ z * 83492791L ^ seed) * 0x9E3779B97F4A7C15L;
                return (h >>> 40) % 100 < fill;
            };
            double ex = r.nextDouble(), ey = r.nextDouble(), ez = r.nextDouble();
            double x0 = 4 + r.nextInt(9), y0 = r.nextInt(-5, 6), z0 = r.nextInt(-5, 6), size = r.nextInt(3) == 0 ? 0.6 : 1;
            if (!from(w, ex, ey, ez).hidden(x0, y0, z0, x0 + size, y0 + size, z0 + size)) continue;
            hidden++;
            int seen = 0;
            for (int i = 0; i < 900; i++) {
                double a = (i % 30 + 0.5) / 30 * size, b = (i / 30 + 0.5) / 30 * size;
                if (clear(w, ex, ey, ez, x0 - 0.01, y0 + a, z0 + b, 600)) seen++;
            }
            if (seen <= 45) continue;
            seen = 0;      // the crude calculation skips block corners: check again with fine steps
            for (int i = 0; i < 900; i++) if (clear(w, ex, ey, ez, x0 - 0.01, y0 + (i % 30 + 0.5) / 30 * size, z0 + (i / 30 + 0.5) / 30 * size, 20000)) seen++;
            if (seen > 45) slivers++;
            if (seen > 110) wrong++;      // more than 12% of the front in view: bigger than the gap between two sampled points
        }
        System.out.println("hidden " + hidden + ", slivers " + slivers + ", wrong " + wrong);
        assertTrue(hidden > 500);
        assertTrue(wrong * 1000 < hidden && slivers * 100 < hidden, "wrong: " + wrong + " of " + hidden);
    }

    private static boolean clear(Sight.Opaque w, double ex, double ey, double ez, double x, double y, double z, int steps) {
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            int cx = (int) Math.floor(ex + (x - ex) * t), cy = (int) Math.floor(ey + (y - ey) * t), cz = (int) Math.floor(ez + (z - ez) * t);
            if ((cx != 0 || cy != 0 || cz != 0) && w.at(cx, cy, cz)) return false;
        }
        return true;
    }
}
