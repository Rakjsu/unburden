package io.github.rakjsu.unburden.mixin;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.IdMap;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PalettedContainer.class)
abstract class PackingMixin<T> {
    @Shadow private volatile PalettedContainer.Data<T> data;
    @Shadow public abstract void acquire();
    @Shadow public abstract void release();

    // With zero bits every index is zero. Keep the normal access guard and
    // recheck after acquiring it in case a resize replaced the data.
    @Inject(method = "pack", at = @At("HEAD"), cancellable = true)
    private void unburden$uniform(IdMap<T> ids, PalettedContainer.Strategy strategy,
                                   CallbackInfoReturnable<PackedData<T>> cir) {
        if (strategy != PalettedContainer.Strategy.SECTION_STATES
                && strategy != PalettedContainer.Strategy.SECTION_BIOMES) return;
        if (data.storage().getClass() != ZeroBitStorage.class) return;
        acquire();
        try {
            var current = data;
            if (current.storage().getClass() == ZeroBitStorage.class && current.palette().getSize() == 1)
                cir.setReturnValue(new PackedData<>(List.of(current.palette().valueFor(0)), Optional.empty()));
        } finally {
            release();
        }
    }
}
