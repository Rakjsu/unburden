package io.github.rakjsu.unburden.mixin.client;

import net.minecraft.client.renderer.texture.MipmapGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MipmapGenerator.class)
abstract class MipmapsMixin {
    // The transparency-aware blend ignores all four channels of fully transparent inputs.
    @Inject(method = "alphaBlend", at = @At("HEAD"), cancellable = true)
    private static void unburden$transparent(int a, int b, int c, int d, boolean transparent,
            CallbackInfoReturnable<Integer> result) {
        if (transparent && ((a | b | c | d) >>> 24) == 0) result.setReturnValue(0);
    }
}
