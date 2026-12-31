package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.core.DistanceOrder;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.NearestLivingEntitySensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NearestLivingEntitySensor.class)
abstract class PerceptionMixin {
    @WrapWithCondition(method = "doTick", at = @At(value = "INVOKE",
            target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
    private boolean unburden$needsSort(List<LivingEntity> candidates, Comparator<LivingEntity> comparator,
            @Local(argsOnly = true) LivingEntity observer) {
        return candidates.size() < 64 || !DistanceOrder.sort(candidates, observer::distanceToSqr);
    }
}
