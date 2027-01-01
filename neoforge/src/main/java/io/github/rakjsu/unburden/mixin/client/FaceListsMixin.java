package io.github.rakjsu.unburden.mixin.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleBakedModel.Builder.class)
abstract class FaceListsMixin {
    @Shadow @Final private List<BakedQuad> unculledFaces;
    @Shadow @Final private Map<Direction, List<BakedQuad>> culledFaces;

    @Inject(method = "build(Lnet/neoforged/neoforge/client/RenderTypeGroup;)Lnet/minecraft/client/resources/model/BakedModel;",
            at = @At("HEAD"))
    private void unburden$compact(CallbackInfoReturnable<?> ci) {
        unburden$trim(unculledFaces);
        for (var faces : culledFaces.values()) unburden$trim(faces);
    }

    // Keep list identity, order and mutability. Empty lists already use a shared array.
    @Unique
    private static void unburden$trim(List<BakedQuad> faces) {
        if (faces.getClass() == ArrayList.class && !faces.isEmpty() && faces.size() < 10)
            ((ArrayList<?>) faces).trimToSize();
    }
}
