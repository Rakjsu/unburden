package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.rakjsu.unburden.RecipeIndex;
import java.util.Collection;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** The game tests recipe by recipe. Here it only tests those that use one of the items put in; the matching is still the game's own. */
@Mixin(RecipeManager.class)
abstract class RecipeManagerMixin {
    @Unique private final RecipeIndex unburden$index = new RecipeIndex();

    @WrapOperation(
        method = {
            "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;",
            "getRecipesFor"
        },
        at = @At(value = "INVOKE", target = "Ljava/util/Collection;stream()Ljava/util/stream/Stream;"))
    private Stream<?> unburden$onlyLikely(Collection<?> all, Operation<Stream<?>> stream, @Local(argsOnly = true) RecipeType<?> type, @Local(argsOnly = true) RecipeInput input) {
        return stream.call(unburden$index.narrow(type, all, input));
    }
}
