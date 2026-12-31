package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.VillageColumns;
import java.util.stream.Stream;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PoiManager.class)
abstract class VillagePoiMixin {
    // Filter at consumption time: a bed may have been added after the query was created.
    @WrapOperation(method = "getInSquare", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/ChunkPos;rangeClosed(Lnet/minecraft/world/level/ChunkPos;I)Ljava/util/stream/Stream;"))
    private Stream<ChunkPos> unburden$columns(ChunkPos origin, int radius, Operation<Stream<ChunkPos>> original) {
        return original.call(origin, radius).filter(((VillageColumns) this)::unburden$mayHaveSites);
    }
}
