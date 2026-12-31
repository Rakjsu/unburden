package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.material.MaterialRuleList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MaterialRuleList.class)
abstract class RuleMaterialMixin {
    @Shadow @Final private List<NoiseChunk.BlockStateFiller> materialRuleList;

    @WrapMethod(method = "calculate")
    private BlockState unburden$indexed(DensityFunction.FunctionContext point, Operation<BlockState> original) {
        if (!(materialRuleList instanceof ImmutableList<?>)) return original.call(point);
        for (int i = 0, n = materialRuleList.size(); i < n; i++) {
            BlockState result = materialRuleList.get(i).calculate(point);
            if (result != null) return result;
        }
        return null;
    }
}
