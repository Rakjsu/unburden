package io.github.rakjsu.unburden;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.chunk.LevelChunk;

/** Flat dust with no external signal source. A negative result requests the full game calculation. */
public final class WireStrength {
    private WireStrength() {}

    public static int flat(Level world, BlockPos pos) {
        int x = pos.getX() & 15, z = pos.getZ() & 15, y = pos.getY();
        if (x == 0 || z == 0 || x == 15 || z == 15 || world.getClass() != ServerLevel.class
                || world.isDebug() || !((ServerLevel) world).getServer().isSameThread()
                || y < world.getMinBuildHeight() + 2 || y >= world.getMaxBuildHeight() - 1) return -1;
        LevelChunk chunk = ((ServerLevel) world).getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null || chunk.getClass() != LevelChunk.class) return -1;
        var sections = chunk.getSections();
        int index = world.getSectionIndex(y);
        y &= 15;
        var center = sections[index];
        var floor = y == 0 ? sections[index - 1] : center;
        var lower = y < 2 ? sections[index - 1] : center;
        var upper = y == 15 ? sections[index + 1] : center;
        if (center.getBlockState(x, y, z).getBlock() != Blocks.REDSTONE_WIRE
                || upper.getBlockState(x, (y + 1) & 15, z).getBlock() != Blocks.AIR
                || !solid(floor.getBlockState(x, (y - 1) & 15, z).getBlock())
                || !passive(lower.getBlockState(x, (y - 2) & 15, z).getBlock())) return -1;

        // Dust does not emit while checking external power. The supporting conductor
        // can only receive direct power from below or its four horizontal neighbors.
        int best = 0;
        for (int i = 0; i < 4; i++) {
            int sx = x + (i == 0 ? -1 : i == 1 ? 1 : 0);
            int sz = z + (i == 2 ? -1 : i == 3 ? 1 : 0);
            var side = center.getBlockState(sx, y, sz);
            if (side.getBlock() == Blocks.REDSTONE_WIRE) best = Math.max(best, side.getValue(RedStoneWireBlock.POWER));
            else if (side.getBlock() != Blocks.AIR) return -1;
            // A wire one step down or a component beside the support needs the full rules.
            if (!passive(floor.getBlockState(sx, (y - 1) & 15, sz).getBlock())) return -1;
        }
        return Math.max(0, best - 1);
    }

    private static boolean solid(Block block) {
        return block == Blocks.STONE || block == Blocks.DIRT || block == Blocks.GRASS_BLOCK
                || block == Blocks.COBBLESTONE || block == Blocks.SMOOTH_STONE;
    }

    private static boolean passive(Block block) {
        return block == Blocks.AIR || solid(block);
    }
}
