package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(WalkNodeEvaluator.class)
abstract class RoutePosMixin {
    @Shadow @Final private Long2ObjectMap<PathType> pathTypesByPosCacheByMob;

    // Avoid constructing the capturing mapping function on hits. Vanilla owns misses and invalidation.
    @WrapMethod(method = "getCachedPathType")
    private PathType unburden$knownCell(int x, int y, int z, Operation<PathType> original) {
        PathType known = pathTypesByPosCacheByMob.get(BlockPos.asLong(x, y, z));
        return known != null ? known : original.call(x, y, z);
    }
}
