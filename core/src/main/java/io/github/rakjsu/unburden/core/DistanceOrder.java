package io.github.rakjsu.unburden.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.ToDoubleFunction;

/** Stable ordering of a fresh candidate list. Scratch space retains only numbers. */
public final class DistanceOrder {
    private static final int LIMIT = 2048;
    private static final int MASK = LIMIT - 1;
    private static final ThreadLocal<DistanceOrder> LOCAL = ThreadLocal.withInitial(DistanceOrder::new);
    private final long[] order = new long[LIMIT];
    private final double[] distances = new double[LIMIT];
    private boolean busy;

    private DistanceOrder() {}

    /** Returns false without rearranging the input when the caller should use its original sort. */
    public static <T> boolean sort(List<T> list, ToDoubleFunction<T> measure) {
        int n = list.size();
        if (n < 64 || n > LIMIT || list.getClass() != ArrayList.class) return false;
        var work = LOCAL.get();
        if (work.busy) return false;
        work.busy = true;
        try {
            return work.apply(list, measure, n);
        } finally {
            work.busy = false;
        }
    }

    private <T> boolean apply(List<T> list, ToDoubleFunction<T> measure, int n) {
        for (int i = 0; i < n; i++) {
            double distance = measure.applyAsDouble(list.get(i));
            long bits = Double.doubleToRawLongBits(distance);
            if (bits < 0 || !Double.isFinite(distance)) return false;
            distances[i] = distance;
            // Nonnegative finite doubles sort by their bits. The index breaks ties in encounter order.
            order[i] = (bits & ~((long) MASK)) | i;
        }
        Arrays.sort(order, 0, n);
        // Dropping low bits can group distinct keys. Reject any inversion at full precision.
        double previous = 0;
        for (int i = 0; i < n; i++) {
            double next = distances[(int) order[i] & MASK];
            if (next < previous) return false;
            previous = next;
        }
        // Move each permutation cycle in place. A visited position points to itself.
        for (int i = 0; i < n; i++) {
            int from = (int) order[i] & MASK;
            if (from == i) continue;
            T first = list.get(i);
            int to = i;
            while (from != i) {
                list.set(to, list.get(from));
                order[to] = to;
                to = from;
                from = (int) order[to] & MASK;
            }
            list.set(to, first);
            order[to] = to;
        }
        return true;
    }
}
