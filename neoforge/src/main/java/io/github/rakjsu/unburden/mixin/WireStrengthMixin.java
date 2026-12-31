package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.WireStrength;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedStoneWireBlock.class)
abstract class WireStrengthMixin {
    @Shadow private boolean shouldSignal;

    @Inject(method = "calculateTargetStrength", at = @At("HEAD"), cancellable = true)
    private void unburden$flat(Level level, BlockPos pos, CallbackInfoReturnable<Integer> result) {
        if ((Object) this != Blocks.REDSTONE_WIRE || !shouldSignal) return;
        int strength = WireStrength.flat(level, pos);
        if (strength >= 0) result.setReturnValue(strength);
    }
}
