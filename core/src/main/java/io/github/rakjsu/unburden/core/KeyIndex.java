package io.github.rakjsu.unburden.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Finds, in a big list, only the values that can serve certain keys, in the list's original order. Doesn't change after it's built. */
public final class KeyIndex<K, V> {
    private static final int[] NONE = {};
    private final List<V> all;
    private final Map<K, int[]> byKey;
    private final int[] always;

    /** {@code keys} gives the keys the value needs (any one present is enough), or {@code null} if it can't be known: that one is always a candidate. */
    public KeyIndex(Collection<V> values, Function<? super V, ? extends Collection<K>> keys) {
        all = List.copyOf(values);
        Map<K, Ints> building = new HashMap<>();
        Ints unknown = new Ints();
        for (int i = 0; i < all.size(); i++) {
            Collection<K> of = keys.apply(all.get(i));
            if (of == null) unknown.add(i);
            else for (K k : of) building.computeIfAbsent(k, x -> new Ints()).add(i);
        }
        byKey = new HashMap<>(building.size() * 2);
        building.forEach((k, v) -> byKey.put(k, v.done()));
        always = unknown.done();
    }

    /** How many values are candidates for any key. */
    public int unindexed() { return always.length; }

    public int size() { return all.size(); }

    /** The candidates for these keys, without repeats and in the original order. */
    public List<V> candidates(Collection<? extends K> keys) {
        int[][] lists = new int[keys.size() + 1][];
        int n = 0, total = always.length;
        if (total > 0) lists[n++] = always;
        for (K k : keys) {
            int[] found = byKey.getOrDefault(k, NONE);
            if (found.length > 0) {
                lists[n++] = found;
                total += found.length;
            }
        }
        if (n == 0) return List.of();
        int[] merged = lists[0];
        if (n > 1) {
            merged = new int[total];
            int at = 0;
            for (int i = 0; i < n; i++) {
                System.arraycopy(lists[i], 0, merged, at, lists[i].length);
                at += lists[i].length;
            }
            Arrays.sort(merged);
        }
        List<V> out = new ArrayList<>(merged.length);
        int last = -1;
        for (int i : merged) {
            if (i != last) out.add(all.get(i));
            last = i;
        }
        return out;
    }

    private static final class Ints {
        private int[] data = new int[2];
        private int size;

        void add(int v) {
            if (size > 0 && data[size - 1] == v) return;      // the same key twice on the same value
            if (size == data.length) data = Arrays.copyOf(data, size * 2);
            data[size++] = v;
        }

        int[] done() { return size == 0 ? NONE : Arrays.copyOf(data, size); }
    }
}
