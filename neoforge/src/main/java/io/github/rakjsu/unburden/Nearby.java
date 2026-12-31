package io.github.rakjsu.unburden;

import net.minecraft.world.phys.AABB;

/** Each bit covers a 2 by 2 column. Repeating every 16 blocks may add candidates but never excludes an overlap. */
public interface Nearby {
    boolean unburden$attach(long[] cells, int slot);
    void unburden$detach(long[] cells);

    static long columns(AABB b) {
        if (!(b.minX >= -3.1E7 && b.maxX <= 3.1E7 && b.minZ >= -3.1E7 && b.maxZ <= 3.1E7)) return -1L;
        int x = (int) Math.floor(b.minX * 0.5), z = (int) Math.floor(b.minZ * 0.5);
        int dx = (int) Math.floor(b.maxX * 0.5) - x, dz = (int) Math.floor(b.maxZ * 0.5) - z;
        if (dx >= 8 || dz >= 8) return -1L;
        int row = ((2 << dx) - 1) << (x & 7);
        long bits = (row | row >>> 8) & 255;
        long mask = bits << (z * 8);
        for (int i = 1; i <= dz; i++) mask |= bits << ((z + i) * 8);
        return mask;
    }
}
