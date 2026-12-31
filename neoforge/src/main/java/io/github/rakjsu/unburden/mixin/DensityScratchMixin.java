package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.core.DensityScratch;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions.TwoArgumentSimpleFunction.Type;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$Ap2")
abstract class DensityScratchMixin {
    @Shadow @Final private Type type;
    @Shadow @Final private DensityFunction argument1;
    @Shadow @Final private DensityFunction argument2;
    @Unique private static final ThreadLocal<DensityScratch> UNBURDEN_SCRATCH = ThreadLocal.withInitial(DensityScratch::new);

    @Inject(method = "fillArray", at = @At("HEAD"), cancellable = true)
    private void unburden$sum(double[] out, DensityFunction.ContextProvider context, CallbackInfo ci) {
        if (type != Type.ADD || !(context instanceof NoiseChunk) || out.length > 128) return;
        argument1.fillArray(out, context);
        DensityScratch pool = UNBURDEN_SCRATCH.get();
        double[] right = pool.borrow(out.length);
        try {
            argument2.fillArray(right, context);
            for (int i = 0; i < out.length; i++) out[i] += right[i];
        } finally {
            pool.release(right);
        }
        ci.cancel();
    }
}
