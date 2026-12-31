package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$SequenceRule")
abstract class RuleSurfaceMixin {
    @Shadow @Final private List<SurfaceRules.SurfaceRule> rules;

    @WrapMethod(method = "tryApply")
    private BlockState unburden$indexed(int x, int y, int z, Operation<BlockState> original) {
        if (!(rules instanceof ImmutableList<?>)) return original.call(x, y, z);
        for (int i = 0, n = rules.size(); i < n; i++) {
            BlockState result = rules.get(i).tryApply(x, y, z);
            if (result != null) return result;
        }
        return null;
    }
}
