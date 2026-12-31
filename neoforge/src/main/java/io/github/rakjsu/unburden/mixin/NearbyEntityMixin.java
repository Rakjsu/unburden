package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.Nearby;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class NearbyEntityMixin implements Nearby {
    // Only primitive masks, never a reference back to the section or its other entities.
    @Unique private long[] unburden$cells;
    @Unique private int unburden$slot;

    @Override
    public boolean unburden$attach(long[] cells, int slot) {
        if (unburden$cells != null) return false;
        unburden$slot = slot;
        unburden$cells = cells;
        return true;
    }

    @Override
    public void unburden$detach(long[] cells) {
        if (unburden$cells == cells) unburden$cells = null;
    }

    @Inject(method = "setBoundingBox", at = @At("RETURN"))
    private void unburden$moved(AABB box, CallbackInfo ci) {
        if (unburden$cells != null)
            unburden$cells[unburden$slot] = Nearby.columns(((Entity) (Object) this).getBoundingBox());
    }
}
