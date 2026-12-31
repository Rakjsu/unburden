package io.github.rakjsu.unburden.core;

import java.util.Arrays;

/** One stack per worker. The retained payload is at most 8 KiB per thread. */
public final class DensityScratch {
    private final double[][] slots = new double[8][];
    private int depth;

    public double[] borrow(int length) {
        int index = depth++;
        if (index >= slots.length || length > 128) return new double[length];
        double[] values = slots[index];
        if (values == null || values.length != length) return slots[index] = new double[length];
        Arrays.fill(values, 0.0);
        return values;
    }

    public void release(double[] array) {
        --depth;
    }
}
