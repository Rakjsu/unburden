package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.SkyBlend;
import net.minecraft.util.CubicSampler;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(net.minecraft.client.renderer.FogRenderer.class)
abstract class SkyFogMixin {
    @Redirect(method = "setupColor", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/CubicSampler;gaussianSampleVec3(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/util/CubicSampler$Vec3Fetcher;)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 unburden$blend(Vec3 point, CubicSampler.Vec3Fetcher colors) {
        return SkyBlend.sample(point, colors);
    }
}
