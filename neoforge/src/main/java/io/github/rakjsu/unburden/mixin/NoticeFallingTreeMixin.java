package io.github.rakjsu.unburden.mixin;

import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FallingTree only cares about a block that became air, but asks that last, after preparing everything. */
@Pseudo
@Mixin(targets = "fr.rakambda.fallingtree.neoforge.event.LeafBreakingListener", remap = false)
abstract class NoticeFallingTreeMixin {
    @Inject(method = "onNeighborNotifyEvent", at = @At("HEAD"), cancellable = true, require = 0)
    private void unburden$onlyAir(BlockEvent.NeighborNotifyEvent event, CallbackInfo ci) {
        if (event.getState().getBlock() != Blocks.AIR) ci.cancel();
    }
}
