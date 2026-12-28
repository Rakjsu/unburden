package io.github.rakjsu.unburden.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ColourWindowTest {
    @Test
    void neverAnswersForAnotherPlace() {
        ColourWindow w = new ColourWindow();
        w.at(1);
        for (int x = -80; x < 80; x++) for (int y = -64; y < 64; y += 3) for (int z = -40; z < 40; z++) {
            int s = ColourWindow.slot(x, y, z);
            long p = ColourWindow.place(x, y, z);
            assertFalse(w.has(s, p));
            w.put(s, p, x * 31 + y * 7 + z);
            assertTrue(w.has(s, p));
            assertEquals(x * 31 + y * 7 + z, w.get(s));
        }
        w.at(2);
        assertFalse(w.has(ColourWindow.slot(79, 62, 39), ColourWindow.place(79, 62, 39)));
    }
}
