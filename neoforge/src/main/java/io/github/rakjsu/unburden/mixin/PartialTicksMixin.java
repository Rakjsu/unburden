package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import net.minecraft.world.ticks.ProtoChunkTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only change the membership index. The ordered list of pending ticks is untouched. */
@Mixin(ProtoChunkTicks.class)
abstract class PartialTicksMixin {
    @Redirect(method = "<init>*", at = @At(value = "NEW",
        target = "it/unimi/dsi/fastutil/objects/ObjectOpenCustomHashSet"))
    private <T> ObjectOpenCustomHashSet<T> unburden$smallIndex(Hash.Strategy<T> strategy) {
        return new ObjectOpenCustomHashSet<>(1, strategy);
    }
}
