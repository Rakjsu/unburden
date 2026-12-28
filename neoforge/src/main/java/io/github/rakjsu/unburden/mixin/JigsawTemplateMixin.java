package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** When trying a piece, the game rebuilds the list of its connectors, rotated, on every attempt. With only four rotations, each list is made once and copied. */
@Mixin(StructureTemplate.class)
abstract class JigsawTemplateMixin {
    @Shadow @Final private List<StructureTemplate.Palette> palettes;
    /** Per rotation: the palette it came from and the list. Replaced whole, never changed in place. */
    @Unique private final Object[][] unburden$turned = new Object[4][];

    @WrapMethod(method = "filterBlocks(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Lnet/minecraft/world/level/block/Block;Z)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;")
    private ObjectArrayList<StructureTemplate.StructureBlockInfo> unburden$onceATurn(BlockPos at, StructurePlaceSettings how, Block block, boolean relative,
            Operation<ObjectArrayList<StructureTemplate.StructureBlockInfo>> original) {
        if (block != Blocks.JIGSAW || !relative || palettes.size() != 1 || !at.equals(BlockPos.ZERO) || how.getBoundingBox() != null || how.getMirror() != Mirror.NONE
            || !how.getRotationPivot().equals(BlockPos.ZERO)) return original.call(at, how, block, relative);
        int turn = how.getRotation().ordinal();
        Object palette = palettes.getFirst();
        Object[] kept = unburden$turned[turn];
        if (kept == null || kept[0] != palette) unburden$turned[turn] = kept = new Object[] {palette, List.copyOf(original.call(at, how, block, relative))};
        @SuppressWarnings("unchecked") List<StructureTemplate.StructureBlockInfo> list = (List<StructureTemplate.StructureBlockInfo>) kept[1];
        return new ObjectArrayList<>(list);      // the caller shuffles the list
    }
}
