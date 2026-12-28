package io.github.rakjsu.unburden.mixin.client;

import net.minecraft.client.renderer.block.model.BakedQuad;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BakedQuad.class)
public interface ModelQuadAccessor {
    @Accessor("vertices")
    int[] unburden$vertices();

    @Mutable
    @Final
    @Accessor("vertices")
    void unburden$vertices(int[] vertices);
}
