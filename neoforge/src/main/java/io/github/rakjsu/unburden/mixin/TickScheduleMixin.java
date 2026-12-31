package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.ticks.LevelTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelTicks.class)
abstract class TickScheduleMixin {
    @Unique private long unburden$earliest = Long.MIN_VALUE;
    @Unique private long unburden$scan;

    // A removal or postponement can leave a stale lower bound. That costs
    // one extra scan but cannot delay work, including inactive chunks.
    @Inject(method = "sortContainersToTick", at = @At("HEAD"), cancellable = true)
    private void unburden$skipFuture(long now, CallbackInfo ci) {
        if (now < unburden$earliest) ci.cancel();
        else unburden$scan = Long.MAX_VALUE;
    }

    @ModifyExpressionValue(method = "sortContainersToTick", at = @At(value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/longs/Long2LongMap$Entry;getLongValue()J"))
    private long unburden$observe(long time) {
        unburden$scan = Math.min(unburden$scan, time);
        return time;
    }

    @Inject(method = "sortContainersToTick", at = @At("RETURN"))
    private void unburden$publish(long now, CallbackInfo ci) {
        unburden$earliest = unburden$scan;
    }

    @ModifyArg(method = {"addContainer", "updateContainerScheduling"}, index = 1, require = 2,
            at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2LongMap;put(JJ)J"))
    private long unburden$scheduled(long time) {
        unburden$earliest = Math.min(unburden$earliest, time);
        unburden$scan = Math.min(unburden$scan, time);
        return time;
    }
}
