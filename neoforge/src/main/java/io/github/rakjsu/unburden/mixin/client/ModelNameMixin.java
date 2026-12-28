package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.resources.model.ModelResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** "facing=north" shows up in thousands of blocks: one string serves them all. */
@Mixin(ModelResourceLocation.class)
abstract class ModelNameMixin {
    @ModifyReturnValue(method = "lowercaseVariant", at = @At("RETURN"))
    private static String unburden$oneText(String name) { return name.intern(); }
}
