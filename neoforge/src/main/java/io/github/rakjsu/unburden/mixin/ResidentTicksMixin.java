package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import net.minecraft.world.ticks.LevelChunkTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Only change the membership index. The ordered queue and its comparator are untouched. */
@Mixin(LevelChunkTicks.class)
abstract class ResidentTicksMixin {
    @Redirect(method = "<init>*", at = @At(value = "NEW",
        target = "it/unimi/dsi/fastutil/objects/ObjectOpenCustomHashSet"))
    private <T> ObjectOpenCustomHashSet<T> unburden$smallIndex(Hash.Strategy<T> strategy) {
        return new ObjectOpenCustomHashSet<>(1, strategy);
    }
}
