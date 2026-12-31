package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.SectorBuffer;
import java.io.DataInputStream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionFileStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegionFileStorage.class)
abstract class SectorStorageMixin {
    // Both storage methods close the stream before returning. Public RegionFile
    // callers can keep streams open, so they must get independent buffers.
    @WrapMethod(method = "read")
    private CompoundTag unburden$read(ChunkPos pos, Operation<CompoundTag> original) {
        var scope = SectorBuffer.enter();
        try { return original.call(pos); }
        finally { scope.leave(); }
    }

    @WrapMethod(method = "scanChunk")
    private void unburden$scan(ChunkPos pos, StreamTagVisitor visitor, Operation<Void> original) {
        var scope = SectorBuffer.enter();
        try { original.call(pos, visitor); }
        finally { scope.leave(); }
    }

    @WrapOperation(method = {"read", "scanChunk"}, require = 2, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/chunk/storage/RegionFile;getChunkDataInputStream(Lnet/minecraft/world/level/ChunkPos;)Ljava/io/DataInputStream;"))
    private DataInputStream unburden$open(RegionFile file, ChunkPos pos, Operation<DataInputStream> original) {
        SectorBuffer.opening(true);
        try { return original.call(file, pos); }
        finally { SectorBuffer.opening(false); }
    }
}
