package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Arrays;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.lighting.DataLayerStorageMap;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LayerLightSectionStorage.class)
abstract class LightStoreMixin {
    @Shadow @Final protected DataLayerStorageMap<?> updatingSectionData;
    @Shadow @Final protected LongSet changedSections;
    @Unique private static final byte[] UNBURDEN_FULL = new DataLayer(15).getData();

    // Replace only complete full-bright layers before publication. Never mutate an
    // older snapshot or share a writable byte array between sections.
    @Inject(method = "swapSectionMap", at = @At("HEAD"))
    private void unburden$compact(CallbackInfo ci) {
        if (changedSections.isEmpty()) return;
        boolean replaced = false;
        var keys = changedSections.iterator();
        while (keys.hasNext()) {
            long key = keys.nextLong();
            DataLayer layer = updatingSectionData.getLayer(key);
            if (layer == null || layer.getClass() != DataLayer.class || layer.isDefinitelyHomogenous()) continue;
            if (Arrays.equals(layer.getData(), UNBURDEN_FULL)) {
                updatingSectionData.setLayer(key, new DataLayer(15));
                replaced = true;
            }
        }
        if (replaced) updatingSectionData.clearCache();
    }
}
