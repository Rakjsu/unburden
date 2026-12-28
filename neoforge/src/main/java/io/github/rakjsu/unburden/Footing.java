package io.github.rakjsu.unburden;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;

/** The block an entity stands on. The game measures every block around the feet and keeps the closest; when a full cube is right below, nothing can be closer. */
public final class Footing {
    /** Too close to the edge between two blocks, the game's own arithmetic decides which one is closer. */
    private static final double EDGE = 1.0E-6, LEVEL = 1.0E-7;

    private Footing() {}

    /** The game's answer when it is certain, or null when the game has to look. {@code box} is the thin slice under the feet. */
    public static Optional<BlockPos> under(Level level, Entity e, AABB box) {
        Vec3 p = e.position();
        long y = Math.round(box.maxY);
        if (p.y != box.maxY || Math.abs(box.maxY - y) > LEVEL) return null;      // on a slab, a carpet, a fence
        int x = Mth.floor(p.x), z = Mth.floor(p.z), top = (int) y;
        double inX = p.x - x, inZ = p.z - z;
        if (inX < EDGE || inX > 1 - EDGE || inZ < EDGE || inZ > 1 - EDGE) return null;
        if (box.minX >= x + 1 || box.maxX <= x || box.minZ >= z + 1 || box.maxZ <= z || box.minY >= top) return null;
        BlockGetter chunk = level.getChunkForCollisions(x >> 4, z >> 4);
        if (chunk == null) return null;
        CollisionContext context = CollisionContext.of(e);
        BlockPos below = new BlockPos(x, top - 1, z);
        BlockState ground = chunk.getBlockState(below);
        if (ground.getCollisionShape(level, below, context) != Shapes.block()) return null;
        // A block at the feet is as close as the one below, and its shape may reach down: an open shulker box, a moving piston.
        BlockPos feet = below.above();
        BlockState at = chunk.getBlockState(feet);
        if (!at.isAir() && !at.getCollisionShape(level, feet, context).isEmpty()) return null;
        Optional<BlockPos> last = e.mainSupportingBlockPos;
        return last.isPresent() && last.get().equals(below) ? last : Optional.of(below);
    }
}
