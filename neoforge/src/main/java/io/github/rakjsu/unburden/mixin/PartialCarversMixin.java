package io.github.rakjsu.unburden.mixin;

import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStatusTasks.class)
abstract class PartialCarversMixin {
    // Vanilla carving is synchronous and is the last user of the interpolation caches.
    // A later explicit request can still rebuild them through getOrCreateNoiseChunk.
    @Inject(method = "generateCarvers", at = @At("RETURN"))
    private static void unburden$afterCarving(WorldGenContext world, ChunkStep step,
            StaticCache2D<GenerationChunkHolder> cache, ChunkAccess chunk, CallbackInfoReturnable<?> ci) {
        if (chunk.getClass() == ProtoChunk.class && world.generator().getClass() == NoiseBasedChunkGenerator.class)
            ((PartialNoiseAccess) chunk).unburden$resetNoise(null);
    }
}
