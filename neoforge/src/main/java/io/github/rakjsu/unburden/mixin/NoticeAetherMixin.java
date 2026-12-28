package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.Notices;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The Aether goes through all of its placement rules on every block notice. It gets only the ones that can apply to that block, in the same order. */
@Pseudo
@Mixin(targets = "com.aetherteam.aether.event.hooks.RecipeHooks", remap = false)
abstract class NoticeAetherMixin {
    private static final String LIST = "Lnet/minecraft/world/item/crafting/RecipeManager;getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;";

    @ModifyExpressionValue(method = "isBlockPlacementBanned", at = @At(value = "INVOKE", target = LIST), require = 0)
    private static List<?> unburden$bans(List<?> all, @Local(argsOnly = true) BlockState state) { return Notices.bansFor(all, state); }

    @ModifyExpressionValue(method = "isBlockPlacementConvertable", at = @At(value = "INVOKE", target = LIST), require = 0)
    private static List<?> unburden$conversions(List<?> all, @Local(argsOnly = true) BlockState state) { return Notices.conversionsFor(all, state); }
}
