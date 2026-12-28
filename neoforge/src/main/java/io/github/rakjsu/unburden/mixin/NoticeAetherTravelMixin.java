package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** The Aether reads the name of its dimension from text, for every entity, every tick. The same text gives the same name. */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.world.LevelUtil", remap = false)
abstract class NoticeAetherTravelMixin {
    @Unique private static volatile java.util.Map.Entry<String, ResourceLocation> unburden$last;

    @WrapOperation(method = "destinationDimension", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;parse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;"), require = 0)
    private static ResourceLocation unburden$sameName(String text, Operation<ResourceLocation> parse) {
        java.util.Map.Entry<String, ResourceLocation> last = unburden$last;
        if (last == null || !last.getKey().equals(text)) unburden$last = last = java.util.Map.entry(text, parse.call(text));
        return last.getValue();
    }
}
