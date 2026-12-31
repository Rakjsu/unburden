package io.github.rakjsu.unburden.mixin;

import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlendedNoise.class)
abstract class NoiseBlendedMixin {
    @Redirect(require = 0, method = "compute", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/levelgen/synth/PerlinNoise;wrap(D)D"))
    private static double unburden$inside(double coordinate) {
        // Stay clear of rounding at half the period (2^24), including its predecessor.
        return Math.abs(coordinate) < 16_000_000.0 ? coordinate : PerlinNoise.wrap(coordinate);
    }
}
