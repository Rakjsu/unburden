package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.PoiReads;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkMap.class)
abstract class PoiReadMixin {
    @Shadow @Final private PoiManager poiManager;

    @WrapOperation(method = "scheduleChunkLoad", at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/CompletableFuture;thenApplyAsync(Ljava/util/function/Function;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<ChunkAccess> unburden$prepareColumn(CompletableFuture<Optional<CompoundTag>> ready,
            Function<Optional<CompoundTag>, ChunkAccess> decode, Executor executor,
            Operation<CompletableFuture<ChunkAccess>> original, @Local(argsOnly = true) ChunkPos pos) {
        PoiReads reads = (PoiReads) poiManager;
        var started = ready.thenApply(data -> {
            if (data.isPresent()) reads.unburden$prepare(pos);
            return data;
        });
        var result = original.call(started, decode, executor);
        result.whenComplete((chunk, error) -> reads.unburden$discard(pos));
        return result;
    }
}
