package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LevelChunk.class)
abstract class ResidentEventsMixin {
    @Redirect(method = "<init>*", at = @At(value = "NEW", target = "it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap"))
    private Int2ObjectOpenHashMap<?> unburden$smallRegistry() {
        return new Int2ObjectOpenHashMap<>(1);
    }
}
