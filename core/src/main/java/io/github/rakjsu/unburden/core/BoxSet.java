package io.github.rakjsu.unburden.core;

import java.util.Arrays;

/** Boxes already taken. It only answers whether a new box overlaps any of them; touching doesn't count. */
public final class BoxSet {
    private double[] data = new double[6 * 16];
    private int end;

    public void add(double x0, double y0, double z0, double x1, double y1, double z1) {
        if (end == data.length) data = Arrays.copyOf(data, end * 2);
        data[end++] = x0;
        data[end++] = y0;
        data[end++] = z0;
        data[end++] = x1;
        data[end++] = y1;
        data[end++] = z1;
    }

    public int size() { return end / 6; }

    /** Back to front: the last piece placed is usually the one in the way. */
    public boolean hits(double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] d = data;
        for (int i = end - 6; i >= 0; i -= 6)
            if (x0 < d[i + 3] && x1 > d[i] && z0 < d[i + 5] && z1 > d[i + 2] && y0 < d[i + 4] && y1 > d[i + 1]) return true;
        return false;
    }
}
