package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.SaveCursor;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkMap.class)
abstract class SavePacingMixin {
    @Shadow private volatile Long2ObjectLinkedOpenHashMap<ChunkHolder> visibleChunkMap;
    @Unique private final SaveCursor unburden$cursor = new SaveCursor();
    @Unique private boolean unburden$regularTick;

    @WrapOperation(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/server/level/ChunkMap;processUnloads(Ljava/util/function/BooleanSupplier;)V"))
    private void unburden$regular(ChunkMap map, BooleanSupplier time, Operation<Void> original) {
        unburden$regularTick = true;
        try {
            original.call(map, time);
        } finally {
            unburden$regularTick = false;
        }
    }

    // Leave explicit saves, unload work, the time check and the 20-save cap untouched.
    @WrapOperation(method = "processUnloads", at = @At(value = "INVOKE",
        target = "Lit/unimi/dsi/fastutil/objects/ObjectCollection;iterator()Lit/unimi/dsi/fastutil/objects/ObjectIterator;"))
    private ObjectIterator<ChunkHolder> unburden$spread(ObjectCollection<ChunkHolder> values, Operation<ObjectIterator<ChunkHolder>> original) {
        if (!unburden$regularTick || visibleChunkMap.size() <= 256) {
            unburden$cursor.reset();
            return original.call(values);
        }
        return unburden$cursor.slice(visibleChunkMap);
    }
}
