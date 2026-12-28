package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.TintVersion;
import net.minecraft.client.color.block.BlockTintCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockTintCache.class)
abstract class BlockTintCacheMixin {
    @Inject(method = {"invalidateForChunk", "invalidateAll", "<init>"}, at = @At("RETURN"))
    private void unburden$changed(CallbackInfo ci) { TintVersion.changed(); }
}
