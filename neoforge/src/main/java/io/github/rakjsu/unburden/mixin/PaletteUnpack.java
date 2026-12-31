package io.github.rakjsu.unburden.mixin;

import com.mojang.serialization.DataResult;
import net.minecraft.core.IdMap;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PalettedContainer.class)
public interface PaletteUnpack {
    @Invoker("unpack")
    static <T> DataResult<PalettedContainer<T>> unburden$unpack(IdMap<T> ids, PalettedContainer.Strategy strategy,
                                                               PalettedContainerRO.PackedData<T> packed) {
        throw new AssertionError();
    }
}
