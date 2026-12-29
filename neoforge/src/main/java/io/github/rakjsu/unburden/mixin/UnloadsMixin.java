package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A chunk can be needed again right after it is told to unload. The old request stays in the queue and, while the chunk is still being generated, it puts itself
 * back forever. Generation waits for the same thread, so closing the world never ends. The request is useless by then: it only saves chunks that are still
 * waiting to unload, and unloading again makes a new one.
 */
@Mixin(ChunkMap.class)
abstract class UnloadsMixin {
    @Shadow @Final private Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads;

    @Inject(method = "scheduleUnload", at = @At("HEAD"), cancellable = true)
    private void unburden$onlyIfStillLeaving(long pos, ChunkHolder chunk, CallbackInfo ci) {
        if (pendingUnloads.get(pos) != chunk) ci.cancel();
    }
}
