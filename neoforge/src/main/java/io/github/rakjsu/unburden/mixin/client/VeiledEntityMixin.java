package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.Veiled;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
abstract class VeiledEntityMixin implements Veiled {
    @Unique private volatile int unburden$hiddenIn;

    @Override
    public int unburden$hiddenIn() { return unburden$hiddenIn; }

    @Override
    public void unburden$hiddenIn(int pass) { unburden$hiddenIn = pass; }
}
