package io.github.rakjsu.unburden.mixin;

import java.util.Map;
import net.minecraft.server.level.ChunkTaskPriorityQueue;
import net.minecraft.server.level.ChunkTaskPriorityQueueSorter;
import net.minecraft.util.thread.ProcessorMailbox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkTaskPriorityQueueSorter.class)
abstract class AsyncSorterMixin {
    @Shadow @Final private Map<?, ChunkTaskPriorityQueue<?>> queues;
    @Shadow @Final private ProcessorMailbox<?> mailbox;
    @Unique private ChunkTaskPriorityQueue<?>[] unburden$workers;

    // Membership is fixed at construction. Never cache the live work flags.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void unburden$index(CallbackInfo ci) {
        unburden$workers = queues.values().toArray(ChunkTaskPriorityQueue<?>[]::new);
    }

    @Inject(method = "hasWork", at = @At("HEAD"), cancellable = true)
    private void unburden$pending(CallbackInfoReturnable<Boolean> cir) {
        if (mailbox.hasWork()) {
            cir.setReturnValue(true);
            return;
        }
        for (var queue : unburden$workers) {
            if (queue.hasWork()) {
                cir.setReturnValue(true);
                return;
            }
        }
        cir.setReturnValue(false);
    }
}
