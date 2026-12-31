package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.SectorInput;
import io.github.rakjsu.unburden.Part;
import java.io.InputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RegionFileVersion.class)
abstract class SectorInflaterMixin {
    @WrapOperation(method = "lambda$static$2", at = @At(value = "NEW", target = "java/util/zip/InflaterInputStream"))
    private static InflaterInputStream unburden$decode(InputStream input, Operation<InflaterInputStream> original) {
        if (!(input instanceof SectorInput sector)) return original.call(input);
        return Part.INFLATE.wanted() ? new SectorInput.ReusableDecoder(sector) : new SectorInput.Decoder(sector);
    }
}
