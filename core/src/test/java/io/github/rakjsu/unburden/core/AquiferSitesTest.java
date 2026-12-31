package io.github.rakjsu.unburden.core;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AquiferSitesTest {
    @Test void pressureBoundaryAndFluidUpdates() {
        var sites = new AquiferSites();
        for (int i = 2; i < 12; i++) sites.put(i, 50, 50, 50);
        sites.put(0, 0, 0, 0);
        sites.put(1, 4, 2, 2);
        assertEquals(-1, sites.isolated(0, 0, 0));
        sites.put(1, 5, 0, 0);
        assertEquals(0, sites.isolated(0, 0, 0));
        assertEquals(true, sites.schedule());
        sites.put(1, 6, 2, 2);
        assertEquals(0, sites.isolated(0, 0, 0));
        assertEquals(true, sites.schedule());
        sites.put(1, 6, 3, 0);
        assertEquals(0, sites.isolated(0, 0, 0));
        assertEquals(false, sites.schedule());
    }

    @Test void agreesWithSortedDistancesIncludingTies() {
        Random r = new Random(334);
        AquiferSites sites = new AquiferSites();
        int[] sorted = new int[12];
        for (int trial = 0; trial < 50000; trial++) {
            for (int i = 0; i < 12; i++) {
                int dx = r.nextInt(-16, 17), dy = r.nextInt(-20, 21), dz = r.nextInt(-16, 17);
                sites.put(i, dx - 29000000, dy - 64, dz + 28900000);
                sorted[i] = (dx * dx + dy * dy + dz * dz) * 16 + i;
            }
            Arrays.sort(sorted);
            int gap = sorted[1] / 16 - sorted[0] / 16;
            int got = sites.isolated(-29000000, -64, 28900000);
            assertEquals(gap < 25 ? -1 : sorted[0] % 16, got);
            if (got != -1) assertEquals(gap <= 44, sites.schedule());
        }
    }
}
