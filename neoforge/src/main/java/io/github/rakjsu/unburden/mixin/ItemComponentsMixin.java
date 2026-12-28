package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import java.util.Optional;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An item that went through a change and became plain again kept its own empty map. Here it goes back to the empty one the game uses for all. */
@Mixin(PatchedDataComponentMap.class)
abstract class ItemComponentsMixin {
    @Shadow private Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch;
    @Shadow private boolean copyOnWrite;

    @Unique
    private void unburden$letGo() {
        if (!copyOnWrite && patch.isEmpty()) {
            patch = Reference2ObjectMaps.emptyMap();
            copyOnWrite = true;      // before the next change, the game makes a new map
        }
    }

    @Inject(method = {"set", "remove"}, at = @At("RETURN"))
    private void unburden$afterOne(CallbackInfoReturnable<?> ci) { unburden$letGo(); }

    @Inject(method = {"applyPatch(Lnet/minecraft/core/component/DataComponentPatch;)V", "restorePatch"}, at = @At("RETURN"))
    private void unburden$afterMany(DataComponentPatch changes, CallbackInfo ci) { unburden$letGo(); }
}
