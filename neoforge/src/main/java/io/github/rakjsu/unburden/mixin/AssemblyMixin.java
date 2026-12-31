package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelChunkSection.class)
abstract class AssemblyMixin {
    // Only the section counter sums results independently of iteration order.
    // Leave public palette.count callers and the global palette alone.
    @SuppressWarnings("unchecked")
    @WrapOperation(method = "recalcBlockCounts", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/PalettedContainer;count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V"))
    private void unburden$counts(PalettedContainer<BlockState> states,
            PalettedContainer.CountConsumer<BlockState> consumer, Operation<Void> original) {
        var data = ((AssemblyAccess<BlockState>) states).unburden$data();
        var storage = data.storage();
        int bits = storage.getBits();
        if (storage.getClass() != SimpleBitStorage.class || storage.getSize() != 4096 || bits < 4 || bits > 8
                || data.palette().getSize() <= 1) {
            original.call(states, consumer);
            return;
        }
        int[] counts = new int[1 << bits];
        int mask = counts.length - 1, group = 64 / bits, left = 4096;
        for (long word : storage.getRaw()) {
            int n = Math.min(group, left);
            left -= n;
            while (n > 0 && word != 0) {
                counts[(int) word & mask]++;
                word >>>= bits;
                n--;
            }
            counts[0] += n;
        }
        for (int i = 0; i < counts.length; i++)
            if (counts[i] != 0) consumer.accept(data.palette().valueFor(i), counts[i]);
    }
}
