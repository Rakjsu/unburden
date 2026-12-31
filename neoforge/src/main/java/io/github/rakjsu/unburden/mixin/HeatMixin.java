package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.rakjsu.unburden.Heat;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(NodeEvaluator.class)
abstract class HeatMixin {
    @WrapMethod(method = "isBurningBlock")
    private static boolean unburden$burning(BlockState state, Operation<Boolean> original) {
        return Heat.burning(state, original);
    }
}
