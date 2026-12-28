package io.github.rakjsu.unburden.mixin;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The order is the game's (highest priority first, ties stay as they came), but each priority is read once, not on every comparison. */
@Mixin(SinglePoolElement.class)
abstract class JigsawPieceMixin {
    @Inject(method = "sortBySelectionPriority", at = @At("HEAD"), cancellable = true)
    private static void unburden$readOnce(List<StructureTemplate.StructureBlockInfo> blocks, CallbackInfo ci) {
        int n = blocks.size();
        int[] priority = new int[n];
        boolean sorted = true;
        for (int i = 0; i < n; i++) {
            StructureTemplate.StructureBlockInfo b = blocks.get(i);
            priority[i] = b.nbt() == null ? 0 : b.nbt().getInt("selection_priority");
            if (i > 0 && priority[i] > priority[i - 1]) sorted = false;
        }
        ci.cancel();
        if (sorted) return;
        List<StructureTemplate.StructureBlockInfo> before = List.copyOf(blocks);
        long[] order = new long[n];
        for (int i = 0; i < n; i++) order[i] = -(long) priority[i] << 32 | i;
        Arrays.sort(order);
        for (int i = 0; i < n; i++) blocks.set(i, before.get((int) order[i]));
    }
}
