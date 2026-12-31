package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkSerializer.class)
abstract class LightStoreSaveMixin {
    @WrapOperation(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/DataLayer;getData()[B"))
    private static byte[] unburden$temporary(DataLayer layer, Operation<byte[]> original) {
        return original.call(layer.getClass() == DataLayer.class && layer.isDefinitelyHomogenous() ? layer.copy() : layer);
    }
}
