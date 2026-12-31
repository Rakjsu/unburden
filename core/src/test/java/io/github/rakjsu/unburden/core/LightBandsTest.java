package io.github.rakjsu.unburden.core;

import java.util.BitSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class LightBandsTest {
    @Test void everyMaskPreservesNeighbors() {
        for (int mask = 0; mask < 65536; mask++) {
            BitSet data = BitSet.valueOf(new long[]{mask & 0x5555});
            BitSet empty = BitSet.valueOf(new long[]{mask & 0xaaaa});
            int marked = 0;
            for (int i = 0; i < 16; i++) {
                if ((data.get(i) || empty.get(i)) && LightBands.keep(i, 16, data, empty)) marked |= 7 << i;
            }
            assertEquals(mask | (mask << 1) | (mask << 2), marked);
        }
    }

    @Test void fullColumnKeepsBothEnds() {
        int marked = 0, calls = 0;
        for (int i = 0; i < 24; i++) {
            if (LightBands.keep(i, 24, null, null)) {
                marked |= 7 << i;
                calls++;
            }
        }
        assertEquals((1 << 26) - 1, marked);
        assertEquals(9, calls);
    }
}
