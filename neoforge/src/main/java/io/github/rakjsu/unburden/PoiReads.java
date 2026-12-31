package io.github.rakjsu.unburden;

import net.minecraft.world.level.ChunkPos;

public interface PoiReads {
    void unburden$prepare(ChunkPos pos);
    void unburden$discard(ChunkPos pos);
}
