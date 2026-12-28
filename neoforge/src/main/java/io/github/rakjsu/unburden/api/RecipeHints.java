package io.github.rakjsu.unburden.api;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;

/** For other mods: tells which recipes can be found by ingredient, without going through the whole list. */
public final class RecipeHints {
    private static final Set<Class<?>> HONEST = ConcurrentHashMap.newKeySet();

    static {
        HONEST.addAll(Set.of(ShapedRecipe.class, ShapelessRecipe.class, SmeltingRecipe.class, BlastingRecipe.class, SmokingRecipe.class, CampfireCookingRecipe.class,
            StonecutterRecipe.class));
    }

    private RecipeHints() {}

    /**
     * Promises that this class's {@code matches} only answers yes if every non-empty ingredient in {@code getIngredients()} is in the input.
     * Applies only to the exact class, not to subclasses. Call it in the mod constructor.
     */
    public static void ingredientsAreRequired(Class<? extends Recipe<?>> recipe) { HONEST.add(recipe); }

    public static boolean areRequired(Class<?> recipe) { return HONEST.contains(recipe); }
}
