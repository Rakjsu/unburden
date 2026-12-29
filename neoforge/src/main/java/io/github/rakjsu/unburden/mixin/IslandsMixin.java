package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.core.PointMemo;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** How close the End islands are does not depend on the height, yet the game works it out again for every height of the same column. */
@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$EndIslandDensityFunction")
abstract class IslandsMixin {
    @Unique private final PointMemo unburden$known = new PointMemo();

    @WrapOperation(method = "compute", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/levelgen/DensityFunctions$EndIslandDensityFunction;getHeightValue(Lnet/minecraft/world/level/levelgen/synth/SimplexNoise;II)F"))
    private float unburden$once(SimplexNoise noise, int x, int z, Operation<Float> work) {
        PointMemo.Point known = unburden$known.get(x, z);
        return known != null ? known.value() : unburden$known.put(x, z, work.call(noise, x, z));
    }
}
