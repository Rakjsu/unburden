package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.core.LightBands;
import java.util.BitSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only coalesce renderer invalidations within a single synchronous light pass. */
@Mixin(ClientPacketListener.class)
abstract class RelightMixin {
    @WrapWithCondition(method = "enableChunkLight", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientLevel;setSectionDirtyWithNeighbors(III)V"))
    private boolean unburden$column(ClientLevel level, int x, int y, int z, @Local(argsOnly = true) LevelChunk chunk) {
        return LightBands.keep(y - level.getMinSection(), chunk.getSections().length, null, null);
    }

    @WrapWithCondition(method = "readSectionList", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientLevel;setSectionDirtyWithNeighbors(III)V"))
    private boolean unburden$layer(ClientLevel level, int x, int y, int z,
            @Local(argsOnly = true) LevelLightEngine engine,
            @Local(argsOnly = true, ordinal = 0) BitSet data, @Local(argsOnly = true, ordinal = 1) BitSet empty) {
        return LightBands.keep(y - engine.getMinLightSection(), engine.getLightSectionCount(), data, empty);
    }
}
