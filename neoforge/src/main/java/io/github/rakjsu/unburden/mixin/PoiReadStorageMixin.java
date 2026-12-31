package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.PoiReads;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SectionStorage.class)
abstract class PoiReadStorageMixin implements PoiReads {
    @Shadow @Final private SimpleRegionStorage simpleRegionStorage;
    @Unique private final Map<ChunkPos, CompletableFuture<Optional<CompoundTag>>> unburden$reads = new HashMap<>();

    @Override
    public void unburden$prepare(ChunkPos pos) {
        // Only enqueue raw I/O here. Registry access and section decoding stay on the server.
        synchronized (unburden$reads) {
            if (unburden$reads.size() >= 128 || unburden$reads.containsKey(pos)) return;
            try {
                unburden$reads.put(pos, simpleRegionStorage.read(pos));
            } catch (RejectedExecutionException ignored) {
                // Let the normal read handle shutdown.
            }
        }
    }

    @Override
    public void unburden$discard(ChunkPos pos) {
        synchronized (unburden$reads) { unburden$reads.remove(pos); }
    }

    @WrapOperation(method = "tryRead", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/storage/SimpleRegionStorage;read(Lnet/minecraft/world/level/ChunkPos;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Optional<CompoundTag>> unburden$take(SimpleRegionStorage store, ChunkPos pos,
            Operation<CompletableFuture<Optional<CompoundTag>>> original) {
        synchronized (unburden$reads) {
            var pending = unburden$reads.remove(pos);
            if (pending != null && !pending.isCompletedExceptionally()) return pending;
        }
        return original.call(store, pos);
    }

    @Inject(method = "writeColumn(Lnet/minecraft/world/level/ChunkPos;)V", at = @At("RETURN"))
    private void unburden$written(ChunkPos pos, CallbackInfo ci) { unburden$discard(pos); }

    @Inject(method = "remove", at = @At("HEAD"))
    private void unburden$removed(long section, CallbackInfo ci) {
        synchronized (unburden$reads) {
            if (!unburden$reads.isEmpty())
                unburden$reads.remove(new ChunkPos(SectionPos.x(section), SectionPos.z(section)));
        }
    }
}
