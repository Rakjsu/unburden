package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.core.UnloadQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
abstract class DrainMixin {
    @Shadow @Final @Mutable private Queue<Runnable> unloadQueue;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void unburden$queue(CallbackInfo ci) {
        if (unloadQueue.getClass() == ConcurrentLinkedQueue.class && unloadQueue.isEmpty())
            unloadQueue = new UnloadQueue<>();
    }
}
