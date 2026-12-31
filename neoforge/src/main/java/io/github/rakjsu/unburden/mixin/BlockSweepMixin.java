package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.BlockSweep;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only the movement path that already consumes every block shape. Other callers may stop early. */
@Mixin(Entity.class)
abstract class BlockSweepMixin {
    @WrapOperation(method = "collectColliders", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;getBlockCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/lang/Iterable;"))
    private static Iterable<VoxelShape> unburden$blocks(Level level, Entity entity, AABB box, Operation<Iterable<VoxelShape>> original) {
        var hits = BlockSweep.collect(level, entity, box);
        return hits != null ? hits : original.call(level, entity, box);
    }
}
