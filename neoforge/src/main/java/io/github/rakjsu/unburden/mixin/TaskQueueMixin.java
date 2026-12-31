package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ChunkTaskPriorityQueue;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkTaskPriorityQueue.class)
abstract class TaskQueueMixin<T> {
    @Shadow private volatile int firstQueue;
    @Shadow @Final private List<Long2ObjectLinkedOpenHashMap<List<Optional<T>>>> taskQueue;

    // Queue mutations are serialized by the sorter mailbox. Buckets before
    // firstQueue are empty, including every bucket when the queue is idle.
    @Inject(method = "resortChunkTasks", at = @At("HEAD"), cancellable = true)
    private void unburden$move(int from, ChunkPos chunk, int to, CallbackInfo ci) {
        if (from < firstQueue) {
            ci.cancel();
            return;
        }
        if (from >= taskQueue.size() || from == to) return;
        var source = taskQueue.get(from);
        if (source.isEmpty()) {
            ci.cancel();
            return;
        }
        long key = chunk.toLong();
        var batch = source.get(key);
        if (batch == null) {
            ci.cancel();
            return;
        }
        // Keep the game's append order if the destination already owns a batch.
        // Let it advance the head when removing the last entry at that level.
        if (batch.isEmpty() || (from == firstQueue && source.size() == 1)) return;
        var destination = taskQueue.get(to);
        if (destination.containsKey(key)) return;
        source.remove(key);
        destination.put(key, batch);
        firstQueue = Math.min(firstQueue, to);
        ci.cancel();
    }

    @Redirect(method = "release", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private Iterator<?> unburden$activeBuckets(List<?> buckets) {
        return buckets.listIterator(firstQueue);
    }
}
