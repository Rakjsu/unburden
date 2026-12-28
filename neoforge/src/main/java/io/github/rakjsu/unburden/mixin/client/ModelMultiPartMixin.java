package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** A wall's states all use the same parts recipe, and the baked model picks the parts by block state: one serves them all. */
@Mixin(MultiPart.class)
abstract class ModelMultiPartMixin {
    @Unique private BakedModel unburden$ready;
    @Unique private ModelState unburden$turned;

    @WrapMethod(method = "bake")
    private synchronized BakedModel unburden$once(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state, Operation<BakedModel> original) {
        if (unburden$ready == null || unburden$turned != state) {
            unburden$ready = original.call(baker, sprites, state);
            unburden$turned = state;
        }
        return unburden$ready;
    }
}
