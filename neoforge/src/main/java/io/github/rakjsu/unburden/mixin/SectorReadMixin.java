package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.SectorBuffer;
import io.github.rakjsu.unburden.SectorInput;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import net.minecraft.world.level.chunk.storage.RegionFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegionFile.class)
abstract class SectorReadMixin {
    @WrapOperation(method = "createStream", at = @At(value = "NEW", target = "java/io/ByteArrayInputStream"))
    private static ByteArrayInputStream unburden$view(byte[] bytes, int offset, int length,
                                                       Operation<ByteArrayInputStream> original) {
        return new SectorInput(bytes, offset, length);
    }

    @WrapOperation(method = "getChunkDataInputStream", at = @At(value = "INVOKE",
            target = "Ljava/nio/ByteBuffer;allocate(I)Ljava/nio/ByteBuffer;"))
    private ByteBuffer unburden$read(int size, Operation<ByteBuffer> original) {
        var buffer = SectorBuffer.borrow(size);
        return buffer == null ? original.call(size) : buffer;
    }
}
