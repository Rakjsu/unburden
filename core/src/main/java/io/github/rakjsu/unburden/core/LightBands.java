package io.github.rakjsu.unburden.core;

import java.util.BitSet;

public final class LightBands {
    private LightBands() {}

    public static boolean keep(int i, int size, BitSet data, BitSet empty) {
        // Each mark reaches one section above and below. Keep the ends of every
        // run and a grid three apart inside it, so even isolated marks survive.
        if (i <= 0 || i >= size - 1 || i % 3 == 0) return true;
        if (data == null) return false;
        return !(data.get(i - 1) || empty.get(i - 1)) || !(data.get(i + 1) || empty.get(i + 1));
    }
}
