package io.github.rakjsu.unburden.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DensityScratchTest {
    @Test void nestedSumsHaveIndependentZeroedStorage() {
        var scratch = new DensityScratch();
        double[] a = scratch.borrow(128);
        a[0] = 42;
        double[] b = scratch.borrow(128);
        assertNotSame(a, b);
        b[127] = 3;
        scratch.release(b);
        assertEquals(42, a[0]);
        double[] again = scratch.borrow(128);
        assertSame(b, again);
        assertEquals(0, again[127]);
        scratch.release(again);
        scratch.release(a);
        assertSame(a, scratch.borrow(128));
        assertEquals(0, a[0]);
    }

    @Test void oversizedRequestsAndDeepRecursionAreNotRetained() {
        var scratch = new DensityScratch();
        double[] large = scratch.borrow(4096);
        scratch.release(large);
        assertNotSame(large, scratch.borrow(4096));
        scratch = new DensityScratch();
        double[][] levels = new double[20][];
        for (int i = 0; i < levels.length; i++) levels[i] = scratch.borrow(64);
        scratch.release(levels[19]);
        assertNotSame(levels[19], scratch.borrow(64));
        for (int i = 19; i >= 0; i--) scratch.release(levels[i]);
        assertEquals(19, scratch.borrow(19).length);
    }
}
