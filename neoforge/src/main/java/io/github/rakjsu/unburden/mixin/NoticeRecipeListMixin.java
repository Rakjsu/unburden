package io.github.rakjsu.unburden.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Asking for all recipes of a type copied the whole list each time. Neither the source nor the copy can change, so one copy serves everyone. */
@Mixin(RecipeManager.class)
abstract class NoticeRecipeListMixin {
    @Unique private final Map<RecipeType<?>, Map.Entry<Collection<?>, List<?>>> unburden$copies = new ConcurrentHashMap<>();

    @WrapOperation(method = "getAllRecipesFor", at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;"))
    private List<?> unburden$oneCopy(Collection<?> all, Operation<List<?>> copy, @Local(argsOnly = true) RecipeType<?> type) {
        if (!(all instanceof ImmutableList)) return copy.call(all);      // another mod keeps a list that may change
        Map.Entry<Collection<?>, List<?>> last = unburden$copies.get(type);
        if (last == null || last.getKey() != all) unburden$copies.put(type, last = Map.entry(all, copy.call(all)));
        return last.getValue();
    }
}
