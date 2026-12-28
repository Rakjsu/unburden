package io.github.rakjsu.unburden;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** Which 16-block sections have any biome with ambient particles. Valid for one tick. */
public final class Ambience {
    private final ClientLevel level;
    private final Long2BooleanOpenHashMap sections = new Long2BooleanOpenHashMap();

    public Ambience(ClientLevel level) { this.level = level; }

    public void fresh() { sections.clear(); }

    /** False only when none of the biomes this block can get emits particles. The biome comes from a surrounding corner, from 2 blocks before to 5 after. */
    public boolean possible(int x, int y, int z) {
        int x0 = x - 2 >> 4, y0 = y - 2 >> 4, z0 = z - 2 >> 4, x1 = x + 2 >> 4, y1 = y + 2 >> 4, z1 = z + 2 >> 4;
        for (int a = x0; a <= x1; a++) for (int b = y0; b <= y1; b++) for (int c = z0; c <= z1; c++) if (section(a, b, c)) return true;
        return false;
    }

    private boolean section(int x, int y, int z) {
        long key = SectionPos.asLong(x, y, z);
        if (sections.containsKey(key)) return sections.get(key);
        boolean found = true;      // chunk that hasn't arrived: let the game answer
        ChunkAccess chunk = level.getChunk(x, z, ChunkStatus.BIOMES, false);
        if (chunk != null) {
            int i = Math.clamp(y - level.getMinSection(), 0, level.getSectionsCount() - 1);      // outside the world, the edge value applies, like in the game
            found = chunk.getSection(i).getBiomes().maybeHas(b -> b.value().getAmbientParticle().isPresent());
        }
        sections.put(key, found);
        return found;
    }
}
