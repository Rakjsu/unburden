package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.SplittableRandom;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PointMemoTest {
    private static float value(int x, int z) { return x * 31.5F - z * 7.25F; }

    @Test
    void neverAnswersForAnotherPoint() {
        PointMemo memo = new PointMemo();
        assertNull(memo.get(0, 0));
        memo.put(1, 2, 5);
        assertEquals(5, memo.get(1, 2).value());
        assertNull(memo.get(33, 2));
        assertNull(memo.get(1, -30));
        memo.put(33, 2, 6);
        assertNull(memo.get(1, 2));
        memo.put(-1, -1, 7);
        assertEquals(7, memo.get(-1, -1).value());
    }

    @Test
    void manyThreads() {
        PointMemo memo = new PointMemo();
        IntStream.range(0, 16).parallel().forEach(t -> {
            SplittableRandom r = new SplittableRandom(t);
            for (int i = 0; i < 300_000; i++) {
                int x = r.nextInt(-60, 60), z = r.nextInt(-60, 60);
                PointMemo.Point p = memo.get(x, z);
                assertEquals(value(x, z), p != null ? p.value() : memo.put(x, z, value(x, z)));
            }
        });
    }
}
