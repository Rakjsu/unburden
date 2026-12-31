package io.github.rakjsu.unburden.mixin;

import java.util.Map;
import net.minecraft.world.level.chunk.storage.IOWorker;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IOWorker.class)
abstract class IoReadMixin {
    @Shadow @Final private Map<?, ?> pendingWrites;

    // Called on the serial mailbox after foreground work and each store.
    // Every new write schedules its own drain, including after an idle read.
    @Inject(method = "tellStorePending", at = @At("HEAD"), cancellable = true)
    private void unburden$noWrites(CallbackInfo ci) {
        if (pendingWrites.isEmpty()) ci.cancel();
    }
}
