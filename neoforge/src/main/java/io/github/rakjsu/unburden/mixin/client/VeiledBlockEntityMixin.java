package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.Veiled;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockEntity.class)
abstract class VeiledBlockEntityMixin implements Veiled {
    @Unique private volatile int unburden$hiddenIn;

    @Override
    public int unburden$hiddenIn() { return unburden$hiddenIn; }

    @Override
    public void unburden$hiddenIn(int pass) { unburden$hiddenIn = pass; }
}
