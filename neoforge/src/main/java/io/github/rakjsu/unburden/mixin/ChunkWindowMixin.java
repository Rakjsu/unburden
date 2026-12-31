package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.core.ChunkWindow;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
abstract class ChunkWindowMixin {
    @Unique private final ChunkWindow unburden$window = new ChunkWindow();

    // Only the regular loop, never startup, synchronous loads or shutdown.
    @WrapOperation(method = "runServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;waitUntilNextTick()V"))
    private void unburden$betweenTicks(MinecraftServer server, Operation<Void> original) {
        if (server.tickRateManager().isSprinting()) {
            original.call(server);
            return;
        }
        unburden$window.begin(Util.getNanos(), server.getNextTickTime(), server.tickRateManager().nanosecondsPerTick());
        try { original.call(server); }
        finally { unburden$window.end(); }
    }

    @WrapOperation(method = "pollTask", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;pollTaskInternal()Z"))
    private boolean unburden$nesting(MinecraftServer server, Operation<Boolean> original) {
        unburden$window.push();
        try { return original.call(server); }
        finally { unburden$window.pop(); }
    }

    // Normal server tasks have already had their turn. Yield before polling
    // the next chunk task without taking anything out of its original queue.
    @Inject(method = "pollTaskInternal", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;getAllLevels()Ljava/lang/Iterable;"))
    private void unburden$yieldChunks(CallbackInfoReturnable<Boolean> cir) {
        if (unburden$window.expired(Util.getNanos())) cir.setReturnValue(false);
    }
}
