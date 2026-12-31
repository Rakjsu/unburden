package io.github.rakjsu.unburden.mixin;

import java.util.Set;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Heightmap.class)
abstract class ChunkHeightsMixin {
    // The reader passes the set of missing maps. A complete save needs no block scan.
    @Inject(method = "primeHeightmaps", at = @At("HEAD"), cancellable = true)
    private static void unburden$complete(ChunkAccess chunk, Set<Heightmap.Types> missing, CallbackInfo ci) {
        if (missing.isEmpty()) ci.cancel();
    }
}
