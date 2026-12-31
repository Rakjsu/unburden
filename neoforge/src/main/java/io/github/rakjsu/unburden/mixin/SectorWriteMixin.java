package io.github.rakjsu.unburden.mixin;

import java.io.ByteArrayOutputStream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.world.level.chunk.storage.RegionFile$ChunkBuffer")
abstract class SectorWriteMixin extends ByteArrayOutputStream {
    // Neighbouring chunks often need a similar number of sectors. Keep only
    // a bounded size hint, never a reference to the previous chunk or stream.
    @Unique private static final ThreadLocal<Integer> UNBURDEN_HINT = ThreadLocal.withInitial(() -> 8192);

    @Inject(method = "close", at = @At("RETURN"))
    private void unburden$rememberSize(CallbackInfo ci) {
        int hint = count <= 4096 ? 4096 : count <= 8192 ? 8192 : count <= 12288 ? 12288 : 16384;
        if (hint != UNBURDEN_HINT.get()) UNBURDEN_HINT.set(hint);
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
            target = "Ljava/io/ByteArrayOutputStream;<init>(I)V"), index = 0)
    private static int unburden$initialCapacity(int original) {
        return UNBURDEN_HINT.get();
    }
}
