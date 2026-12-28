package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.Footing;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Every entity on the ground asks this every tick. */
@Mixin(Entity.class)
abstract class FootingMixin {
    @WrapOperation(method = "checkSupportingBlock", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;findSupportingBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/util/Optional;"))
    private Optional<BlockPos> unburden$rightBelow(Level level, Entity self, AABB box, Operation<Optional<BlockPos>> search) {
        Optional<BlockPos> sure = Footing.under(level, self, box);
        return sure != null ? sure : search.call(level, self, box);
    }
}
