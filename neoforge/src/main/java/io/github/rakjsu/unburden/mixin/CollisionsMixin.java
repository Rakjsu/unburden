package io.github.rakjsu.unburden.mixin;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** With no horizontal motion, the shapes are needed only once, in order. Stop asking for them as soon as movement stops. */
@Mixin(Entity.class)
abstract class CollisionsMixin {
    @Inject(method = "collideBoundingBox", at = @At("HEAD"), cancellable = true)
    private static void unburden$vertical(Entity entity, Vec3 move, AABB box, Level level, List<VoxelShape> others, CallbackInfoReturnable<Vec3> result) {
        if (move.x != 0 || move.z != 0 || move.y == 0 || entity == null) return;
        AABB swept = box.expandTowards(move);
        if (level.getWorldBorder().isInsideCloseToBorder(entity, swept)) return;
        double y = others.isEmpty() ? move.y : unburden$clip(box, others, move.y);
        if (y != 0) y = unburden$clip(box, level.getBlockCollisions(entity, swept), y);
        result.setReturnValue(y == move.y ? move : new Vec3(move.x, y, move.z));
    }

    @Unique
    private static double unburden$clip(AABB box, Iterable<VoxelShape> shapes, double y) {
        for (VoxelShape shape : shapes) {
            // Like Shapes.collide, apply the tolerance only if there is another shape.
            if (Math.abs(y) < 1.0E-7) return 0;
            y = shape.collide(Direction.Axis.Y, box, y);
            if (y == 0) return 0;
        }
        return y;
    }
}
