package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Looks for the ground of one level of a column, from the top. The game asks the whole region for every block; here the chunk is found once and empty sections are skipped. */
@Mixin(CountOnEveryLayerPlacement.class)
abstract class LayersMixin {
    @Shadow private static boolean isEmpty(BlockState state) { throw new AssertionError(); }

    @WrapOperation(method = "getPositions", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/levelgen/placement/CountOnEveryLayerPlacement;findOnGroundYPosition(Lnet/minecraft/world/level/levelgen/placement/PlacementContext;IIII)I"))
    private int unburden$downTheColumn(PlacementContext context, int x, int top, int z, int layer, Operation<Integer> search) {
        if (!(context.getLevel() instanceof WorldGenRegion region)) return search.call(context, x, top, z, layer);
        ChunkAccess chunk = region.getChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
        // Other kinds of chunk may answer in their own way.
        if (chunk.getClass() != ProtoChunk.class) return search.call(context, x, top, z, layer);
        int min = context.getMinBuildHeight(), floor = chunk.getMinBuildHeight(), y = Math.min(top, chunk.getMaxBuildHeight());
        if (min < floor) return search.call(context, x, top, z, layer);
        LevelChunkSection[] sections = chunk.getSections();
        BlockState above = null;
        boolean open = true;
        if (y == top) {
            // Nothing is above yet: the first block only says whether the space starts open.
            above = y >= chunk.getMaxBuildHeight() || y < floor ? Blocks.VOID_AIR.defaultBlockState() : unburden$at(sections[(y - floor) >> 4], x, y, z);
            open = isEmpty(above);
        }
        for (y--; y >= min; y--) {
            LevelChunkSection section = sections[(y - floor) >> 4];
            if (section.hasOnlyAir()) {
                above = null;
                open = true;
                y = Math.max(min, y - ((y - floor) & 15));
                continue;
            }
            BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
            if (state == above) continue;
            boolean empty = isEmpty(state);
            if (open && !empty && !state.is(Blocks.BEDROCK) && layer-- == 0) return y + 1;
            above = state;
            open = empty;
        }
        return Integer.MAX_VALUE;
    }

    private static BlockState unburden$at(LevelChunkSection section, int x, int y, int z) {
        return section.hasOnlyAir() ? Blocks.AIR.defaultBlockState() : section.getBlockState(x & 15, y & 15, z & 15);
    }
}
