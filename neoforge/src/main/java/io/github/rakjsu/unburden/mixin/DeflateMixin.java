package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.RegionDeflater;
import java.io.OutputStream;
import java.util.zip.DeflaterOutputStream;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegionFileVersion.class)
abstract class DeflateMixin {
    @WrapOperation(method = "lambda$static$3", at = @At(value = "NEW", target = "java/util/zip/DeflaterOutputStream"))
    private static DeflaterOutputStream unburden$compress(OutputStream output, Operation<DeflaterOutputStream> original) {
        return new RegionDeflater(output);
    }
}
