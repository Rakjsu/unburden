package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class BoxSetTest {
    /** Block by block: the new box, shrunk a little, overlaps another if and only if they share some block. */
    @Test
    void hitsOnlyWhenABlockIsShared() {
        SplittableRandom r = new SplittableRandom(5);
        for (int t = 0; t < 400; t++) {
            BoxSet s = new BoxSet();
            List<int[]> kept = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                int[] b = new int[6];
                for (int k = 0; k < 3; k++) b[k + 3] = (b[k] = r.nextInt(-20, 20)) + r.nextInt(0, 6);
                boolean shares = kept.stream().anyMatch(o -> o[0] <= b[3] && b[0] <= o[3] && o[1] <= b[4] && b[1] <= o[4] && o[2] <= b[5] && b[2] <= o[5]);
                assertEquals(shares, s.hits(b[0] + .25, b[1] + .25, b[2] + .25, b[3] + .75, b[4] + .75, b[5] + .75));
                if (!shares) {
                    s.add(b[0], b[1], b[2], b[3] + 1, b[4] + 1, b[5] + 1);
                    kept.add(b);
                }
            }
            assertEquals(kept.size(), s.size());
        }
    }
}
