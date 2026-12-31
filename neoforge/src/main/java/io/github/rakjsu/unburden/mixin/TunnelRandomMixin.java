package io.github.rakjsu.unburden.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.carver.CaveWorldCarver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CaveWorldCarver.class)
abstract class TunnelRandomMixin {
    // This generator belongs to a single tunnel call, including its branch seeds.
    @Redirect(method = "createTunnel", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/RandomSource;create(J)Lnet/minecraft/util/RandomSource;"))
    private RandomSource unburden$local(long seed) {
        return new SingleThreadedRandomSource(seed);
    }
}
