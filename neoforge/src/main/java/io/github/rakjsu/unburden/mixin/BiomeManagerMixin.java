package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.core.BiomeCorner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeManager.class)
abstract class BiomeManagerMixin {
    @Shadow @Final private BiomeManager.NoiseBiomeSource noiseBiomeSource;
    @Shadow @Final public long biomeZoomSeed;

    @Inject(method = "getBiome", at = @At("HEAD"), cancellable = true)
    private void unburden$nearest(BlockPos pos, CallbackInfoReturnable<Holder<Biome>> ci) {
        int x = pos.getX() - 2, y = pos.getY() - 2, z = pos.getZ() - 2;
        int c = BiomeCorner.pick(biomeZoomSeed, x, y, z);
        ci.setReturnValue(noiseBiomeSource.getNoiseBiome((x >> 2) + (c >> 2), (y >> 2) + (c >> 1 & 1), (z >> 2) + (c & 1)));
    }
}
