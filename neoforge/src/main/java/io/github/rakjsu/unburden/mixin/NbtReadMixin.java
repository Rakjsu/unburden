package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.core.LongBatch;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import net.minecraft.nbt.NbtAccounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.nbt.LongArrayTag$1")
abstract class NbtReadMixin {
    // Keep both quota checks before allocation and leave custom DataInput implementations alone.
    @Inject(method = "readAccounted", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/nbt/NbtAccounter;accountBytes(JJ)V", shift = At.Shift.AFTER))
    private static void unburden$batch(DataInput input, NbtAccounter quota, CallbackInfoReturnable<long[]> cir,
                                        @Local int length) throws IOException {
        if (length >= 16 && input.getClass() == DataInputStream.class)
            cir.setReturnValue(LongBatch.read(input, length));
    }
}
