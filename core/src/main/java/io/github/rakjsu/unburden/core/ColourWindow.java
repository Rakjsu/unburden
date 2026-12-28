package io.github.rakjsu.unburden.core;

import java.util.Arrays;

/** Colors already computed near where the work is. Each position has only one slot; whoever comes later takes it. Belongs to a single thread. */
public final class ColourWindow {
    /** Four heights are enough: what has color in a section of terrain is almost all at the surface. Each thread has three of these. */
    private static final int SIZE = 32 * 4 * 16;
    private static final long EMPTY = Long.MIN_VALUE;
    private final long[] places = new long[SIZE];
    private final int[] colours = new int[SIZE];
    private long version;
    private boolean fresh;

    /** Forgets everything if the world version changed. */
    public void at(long version) {
        if (fresh && this.version == version) return;
        Arrays.fill(places, EMPTY);
        this.version = version;
        fresh = true;
    }

    /** The slot of a block. */
    public static int slot(int x, int y, int z) { return x & 31 | (y & 3) << 5 | (z & 15) << 7; }

    /** The block as a single number: 26 bits of x, 26 of z and 12 of y, like the game does. */
    public static long place(int x, int y, int z) { return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL; }

    public boolean has(int slot, long place) { return places[slot] == place; }

    public int get(int slot) { return colours[slot]; }

    public void put(int slot, long place, int colour) {
        places[slot] = place;
        colours[slot] = colour;
    }
}
