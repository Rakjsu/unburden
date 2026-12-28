package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.QuadPool;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SimpleBakedModel.class)
abstract class ModelSimpleMixin {
    @Shadow @Final protected List<BakedQuad> unculledFaces;
    @Shadow @Final protected Map<Direction, List<BakedQuad>> culledFaces;

    @Inject(method = "<init>(Ljava/util/List;Ljava/util/Map;ZZZLnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lnet/minecraft/client/renderer/block/model/ItemTransforms;Lnet/minecraft/client/renderer/block/model/ItemOverrides;Lnet/neoforged/neoforge/client/RenderTypeGroup;)V",
        at = @At("RETURN"))
    private void unburden$share(CallbackInfo ci) {
        QuadPool.share(unculledFaces);
        if (culledFaces != null) culledFaces.values().forEach(QuadPool::share);
    }
}
