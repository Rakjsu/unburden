package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.core.BoxSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * When assembling a structure, the game cuts each piece out of the free space shape, and the next check gets more expensive. Here the shape stays as it was, and
 * placed pieces go into a list of boxes: fitting in the free space means fitting in the original shape without overlapping any box.
 */
@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer")
abstract class JigsawPlacerMixin {
    @Unique private final Map<VoxelShape, BoxSet> unburden$taken = new IdentityHashMap<>();

    @WrapOperation(method = "tryPlacingChildren", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/phys/shapes/Shapes;joinIsNotEmpty(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/BooleanOp;)Z"))
    private boolean unburden$doesNotFit(VoxelShape free, VoxelShape piece, BooleanOp op, Operation<Boolean> original) {
        BoxSet taken = unburden$taken.get(free);
        if (taken != null && !piece.isEmpty()) {
            AABB b = piece.bounds();
            if (taken.hits(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ)) return true;
        }
        return original.call(free, piece, op);
    }

    @WrapOperation(method = "tryPlacingChildren", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/phys/shapes/Shapes;joinUnoptimized(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/BooleanOp;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
    private VoxelShape unburden$remember(VoxelShape free, VoxelShape piece, BooleanOp op, Operation<VoxelShape> original) {
        if (free == Shapes.block() || free.isEmpty()) return original.call(free, piece, op);      // the game reuses these: they don't work as an identity
        if (!piece.isEmpty()) {
            AABB b = piece.bounds();
            unburden$taken.computeIfAbsent(free, f -> new BoxSet()).add(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
        }
        return free;
    }

    @Unique private static final ThreadLocal<Map<String, ResourceKey<StructureTemplatePool>>> UNBURDEN_KEYS = ThreadLocal.withInitial(HashMap::new);

    /** The same pool name is read hundreds of times per structure. */
    @WrapOperation(method = "readPoolKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/data/worldgen/Pools;parseKey(Ljava/lang/String;)Lnet/minecraft/resources/ResourceKey;"))
    private static ResourceKey<StructureTemplatePool> unburden$known(String name, Operation<ResourceKey<StructureTemplatePool>> original) {
        Map<String, ResourceKey<StructureTemplatePool>> keys = UNBURDEN_KEYS.get();
        ResourceKey<StructureTemplatePool> k = keys.get(name);
        if (k == null) {
            if (keys.size() > 4096) keys.clear();
            keys.put(name, k = original.call(name));
        }
        return k;
    }
}
