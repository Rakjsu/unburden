package io.github.rakjsu.unburden.core;

/** Coordinates of the twelve sites around one aquifer cell, in the order supplied by the caller. */
public final class AquiferSites {
    private final int[] coords = new int[36];
    private int gap;

    public void put(int index, int x, int y, int z) {
        int p = index * 3;
        coords[p] = x;
        coords[p + 1] = y;
        coords[p + 2] = z;
    }

    /** Below a squared distance gap of 25 the game also needs pressure and a third site. */
    public int isolated(int x, int y, int z) {
        int first = Integer.MAX_VALUE, second = Integer.MAX_VALUE, winner = 0;
        for (int p = 0; p < coords.length; p += 3) {
            int dx = coords[p] - x, dy = coords[p + 1] - y, dz = coords[p + 2] - z;
            int d = dx * dx + dy * dy + dz * dz;
            second = Math.min(second, Math.max(first, d));
            if (d < first) {
                first = d;
                winner = p;
            }
        }
        gap = second - first;
        return gap >= 25 ? winner / 3 : -1;
    }

    public boolean schedule() { return gap <= 44; }
}
