package io.github.rakjsu.unburden.core;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * All the combinations of a block in a single list. The position of each one in the list already tells its values, like the digits of a number: the last
 * property is the one that turns fastest. So each block state only needs to know its position.
 */
public final class StateGrid<S> {
    private final Object[] keys;
    private final Object[][] values;
    private final int[] steps;
    private final Object[] states;
    private final Collection<Object> keyView;
    /** The values of each block state as a map, made on demand and never twice: some mods ask several times and keep them all. */
    private volatile Row[] rows;

    private StateGrid(Object[] keys, Object[][] values, int[] steps, Object[] states) {
        this.keys = keys;
        this.values = values;
        this.steps = steps;
        this.states = states;
        keyView = List.of(keys);
    }

    /**
     * Builds the grid if the list really is complete and in order; otherwise returns {@code null}.
     *
     * @param all each combination and its block state, in the order they were created
     * @param possible the possible values of a property, in its order
     */
    public static <K, V, S> StateGrid<S> of(Map<? extends Map<K, V>, S> all, java.util.function.Function<? super K, ? extends Collection<? extends V>> possible) {
        if (all.isEmpty()) return null;
        Object[] keys = all.keySet().iterator().next().keySet().toArray();
        Object[][] values = new Object[keys.length][];
        int[] steps = new int[keys.length];
        long size = 1;
        for (int k = keys.length - 1; k >= 0; k--) {
            @SuppressWarnings("unchecked") K key = (K) keys[k];
            values[k] = possible.apply(key).toArray();
            if (new HashSet<>(List.of(values[k])).size() != values[k].length) return null;
            steps[k] = (int) size;
            size *= values[k].length;
            if (size > all.size()) return null;
        }
        if (size != all.size()) return null;
        Object[] states = new Object[(int) size];
        int at = 0;
        for (Map.Entry<? extends Map<K, V>, S> e : all.entrySet()) {
            if (e.getKey().size() != keys.length || e.getValue() == null) return null;
            for (int k = 0; k < keys.length; k++) if (e.getKey().get(keys[k]) != values[k][at / steps[k] % values[k].length]) return null;
            states[at++] = e.getValue();
        }
        return new StateGrid<>(keys, values, steps, states);
    }

    public int size() { return states.length; }

    /** The position of this block state, searching first where it should be; -1 if it isn't from here. */
    public int find(Object state, int guess) {
        for (int i = 0; i < states.length; i++) {
            int at = (guess + i) % states.length;
            if (states[at] == state) return at;
        }
        return -1;
    }

    /** The values of the block state at this position, read-only. Always the same object. */
    public Map<Object, Object> row(int at) {
        Row[] all = rows;
        if (all == null) synchronized (this) {
            if ((all = rows) == null) rows = all = new Row[states.length];
        }
        Row r = all[at];
        if (r == null) synchronized (this) {
            if ((r = all[at]) == null) all[at] = r = new Row(this, at);
        }
        return r;
    }

    /** Holds no values: reads from the grid. Properties are compared by identity, as in the game's map. */
    private static final class Row extends AbstractMap<Object, Object> {
        private final StateGrid<?> grid;
        private final int at;

        Row(StateGrid<?> grid, int at) {
            this.grid = grid;
            this.at = at;
        }

        @Override public int size() { return grid.keys.length; }
        @Override public boolean containsKey(Object key) { return grid.has(key); }
        @Override public Object get(Object key) { return grid.value(at, key); }

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            return new AbstractSet<>() {
                @Override public int size() { return grid.keys.length; }

                @Override
                public Iterator<Entry<Object, Object>> iterator() {
                    return new Iterator<>() {
                        private int k;

                        @Override public boolean hasNext() { return k < grid.keys.length; }

                        @Override
                        public Entry<Object, Object> next() {
                            if (k >= grid.keys.length) throw new NoSuchElementException();
                            Object key = grid.keys[k++];
                            return Map.entry(key, grid.value(at, key));
                        }
                    };
                }
            };
        }
    }

    private int key(Object key) {
        for (int k = 0; k < keys.length; k++) if (keys[k] == key) return k;
        return -1;
    }

    public boolean has(Object key) { return key(key) >= 0; }

    public Collection<Object> keys() { return keyView; }

    /** The value of a property in the block state at this position, or {@code null} if the block doesn't have it. */
    public Object value(int at, Object key) {
        int k = key(key);
        if (k < 0) return null;
        Object[] v = values[k];
        return v[at / steps[k] % v.length];
    }

    /** The block state equal to this one except for this property's value; {@code null} if the value doesn't exist. */
    @SuppressWarnings("unchecked")
    public S with(int at, Object key, Object value) {
        int k = key(key);
        if (k < 0) return null;
        Object[] v = values[k];
        int to = -1;
        for (int i = 0; i < v.length; i++) if (v[i] == value) { to = i; break; }
        if (to < 0) for (int i = 0; i < v.length; i++) if (v[i].equals(value)) { to = i; break; }
        return to < 0 ? null : (S) states[at + (to - at / steps[k] % v.length) * steps[k]];
    }
}
