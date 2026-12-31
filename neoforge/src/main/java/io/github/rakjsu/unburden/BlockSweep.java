package io.github.rakjsu.unburden;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small movement boxes touch at most two chunks on either horizontal axis, including the one-block margin. */
public final class BlockSweep {
    private static final double PAD = 1.0E-7;

    private BlockSweep() {}

    /** Null hands the entire query back before any shape has been requested. */
    public static List<VoxelShape> collect(Level level, Entity entity, AABB box) {
        if (entity == null || level.getClass() != ServerLevel.class || level.isDebug()
                || !((ServerLevel) level).getServer().isSameThread()) return null;
        if (!(box.getXsize() <= 8 && box.getYsize() <= 8 && box.getZsize() <= 8
                && box.minX >= -3.0E7 && box.maxX <= 3.0E7 && box.minZ >= -3.0E7 && box.maxZ <= 3.0E7
                && box.minY >= level.getMinBuildHeight() && box.maxY <= level.getMaxBuildHeight())) return null;

        int x0 = Mth.floor(box.minX - PAD) - 1, x1 = Mth.floor(box.maxX + PAD) + 1;
        int y0 = Mth.floor(box.minY - PAD) - 1, y1 = Mth.floor(box.maxY + PAD) + 1;
        int z0 = Mth.floor(box.minZ - PAD) - 1, z1 = Mth.floor(box.maxZ + PAD) + 1;
        int cx = x0 >> 4, cz = z0 >> 4;
        boolean east = cx != x1 >> 4, south = cz != z1 >> 4;
        BlockGetter nw = level.getChunkForCollisions(cx, cz);
        if (!ordinary(nw)) return null;
        BlockGetter ne = east ? level.getChunkForCollisions(cx + 1, cz) : nw;
        BlockGetter sw = south ? level.getChunkForCollisions(cx, cz + 1) : nw;
        BlockGetter se = east && south ? level.getChunkForCollisions(cx + 1, cz + 1) : sw;
        if (!ordinary(ne) || !ordinary(sw) || !ordinary(se)) return null;

        CollisionContext context = CollisionContext.of(entity);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();
        VoxelShape volume = null;
        List<VoxelShape> hits = null;
        // Preserve the order of the game's cursor. Only moving pistons reach across two margins.
        for (int z = z0; z <= z1; z++) {
            BlockGetter left = (z >> 4) == cz ? nw : sw, right = (z >> 4) == cz ? ne : se;
            int zEdge = z == z0 || z == z1 ? 1 : 0;
            for (int y = y0; y <= y1; y++) {
                int edges = zEdge + (y == y0 || y == y1 ? 1 : 0);
                for (int x = x0; x <= x1; x++) {
                    int margin = edges + (x == x0 || x == x1 ? 1 : 0);
                    if (margin == 3) continue;
                    BlockGetter chunk = (x >> 4) == cx ? left : right;
                    BlockState state = chunk.getBlockState(pos.set(x, y, z));
                    if (state == air || margin == 1 && !state.hasLargeCollisionShape()
                            || margin == 2 && !state.is(Blocks.MOVING_PISTON)) continue;
                    VoxelShape shape = state.getCollisionShape(level, pos, context);
                    VoxelShape hit;
                    if (shape == Shapes.block()) {
                        if (!box.intersects(x, y, z, x + 1, y + 1, z + 1)) continue;
                        hit = shape.move(x, y, z);
                    } else {
                        if (shape.isEmpty()) continue;
                        hit = shape.move(x, y, z);
                        if (volume == null) volume = Shapes.create(box);
                        if (!Shapes.joinIsNotEmpty(hit, volume, BooleanOp.AND)) continue;
                    }
                    if (hits == null) hits = new ArrayList<>(4);
                    hits.add(hit);
                }
            }
        }
        return hits == null ? List.of() : hits;
    }

    private static boolean ordinary(BlockGetter chunk) {
        return chunk != null && chunk.getClass() == LevelChunk.class;
    }
}
