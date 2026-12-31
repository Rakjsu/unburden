package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.function.IntConsumer;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PalettedContainer.class)
abstract class ChunkPaletteMixin {
    /** Count local block IDs in a small array. Insert into the game's map in first-seen order to keep the same iteration order. */
    @WrapOperation(method = "count", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/BitStorage;getAll(Ljava/util/function/IntConsumer;)V"))
    private void unburden$count(BitStorage data, IntConsumer accept, Operation<Void> original, @Local Int2IntOpenHashMap totals) {
        int bits = data.getBits();
        if (data.getClass() != SimpleBitStorage.class || data.getSize() != 4096 || bits < 4 || bits > 8 || !totals.isEmpty()) {
            original.call(data, accept);
            return;
        }
        int capacity = 1 << bits, mask = capacity - 1, perWord = 64 / bits;
        int[] table = new int[capacity * 2];
        int end = capacity, left = data.getSize();
        for (long word : data.getRaw()) {
            int n = Math.min(perWord, left);
            left -= n;
            // Padding at the end of each word and the last partial word never contributes.
            if (word == 0) {
                if (table[0] == 0) table[end++] = 0;
                table[0] += n;
                continue;
            }
            for (int j = 0; j < n; j++) {
                int id = (int) word & mask;
                if (table[id]++ == 0) table[end++] = id;
                word >>>= bits;
            }
        }
        for (int i = capacity; i < end; i++) {
            int id = table[i];
            totals.addTo(id, table[id]);
        }
    }
}
