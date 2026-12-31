package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Reuse the raw foot cell classification only for the final OPEN check of this node. */
@Mixin(WalkNodeEvaluator.class)
abstract class RouteTypeMixin {
    @Unique private EnumSet<PathType> unburden$scan;
    @Unique private PathType unburden$feet;

    // The scan starts at the feet. Capture the result before door or rail adjustments.
    @ModifyExpressionValue(method = "getPathTypeWithinMobBB", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/level/pathfinder/WalkNodeEvaluator;getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;"))
    private PathType unburden$remember(PathType type, @Local EnumSet<PathType> types) {
        if (types.isEmpty()) {
            // The set is unique to this scan, even if another search runs inside a callback.
            unburden$scan = types;
            unburden$feet = type;
        }
        return type;
    }

    @WrapOperation(method = "getPathTypeOfMob", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/pathfinder/WalkNodeEvaluator;getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;"))
    private PathType unburden$reuse(WalkNodeEvaluator evaluator, PathfindingContext context, int x, int y, int z,
            Operation<PathType> original, @Local Set<PathType> types) {
        if (evaluator.getClass() == WalkNodeEvaluator.class && context.getClass() == PathfindingContext.class
                && context.level().getClass() == PathNavigationRegion.class && types == unburden$scan
                && unburden$feet != null) return unburden$feet;
        return original.call(evaluator, context, x, y, z);
    }
}
