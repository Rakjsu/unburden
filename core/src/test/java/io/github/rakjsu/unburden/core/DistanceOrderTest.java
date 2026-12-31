package io.github.rakjsu.unburden.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DistanceOrderTest {
    record Entry(int index, double key) {}

    @Test void preservesAllTiesAndPermutationCycles() {
        var random = new Random(730);
        for (int size : new int[]{64, 65, 128, 511, 1000, 2048}) {
            var entries = new ArrayList<Entry>();
            for (int i = 0; i < size; i++) entries.add(new Entry(i, random.nextInt(40)));
            for (int n = 0; n < 20; n++) {
                Collections.shuffle(entries, random);
                var expected = new ArrayList<>(entries);
                expected.sort(Comparator.comparingDouble(Entry::key));
                assertTrue(DistanceOrder.sort(entries, Entry::key));
                assertEquals(expected, entries);
            }
        }
    }

    @Test void fallbackLeavesOriginalOrderIntact() {
        for (double key : new double[]{Double.NaN, Double.POSITIVE_INFINITY, -0.0, -1, Math.nextUp(1.0)}) {
            var entries = new ArrayList<>(Collections.nCopies(100, 1.0));
            entries.set(1, key);
            var original = List.copyOf(entries);
            assertFalse(DistanceOrder.sort(entries, Double::doubleValue));
            assertEquals(original, entries);
        }
        for (int size : new int[]{0, 63, 2049})
            assertFalse(DistanceOrder.sort(new ArrayList<>(Collections.nCopies(size, 1)), Integer::doubleValue));
    }

    @Test void handlesNestedAndFailedMeasurements() {
        var entries = new ArrayList<>(Collections.nCopies(70, 1));
        assertThrows(IllegalStateException.class, () -> DistanceOrder.sort(entries, v -> { throw new IllegalStateException(); }));
        assertTrue(DistanceOrder.sort(entries, v -> {
            assertFalse(DistanceOrder.sort(entries, Integer::doubleValue));
            return v;
        }));
    }
}
