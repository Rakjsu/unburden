package io.github.rakjsu.unburden.api;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;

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

    public static boolean areRequired(Class<?> recipe) { return HONEST.contains(recipe) || PLAIN.get(recipe); }

    /** A crafting recipe from another mod that keeps the game's own check and ingredient list, untouched, behaves like the game's. */
    private static final ClassValue<Boolean> PLAIN = new ClassValue<>() {
        @Override
        protected Boolean computeValue(Class<?> recipe) {
            Class<?> base = ShapedRecipe.class.isAssignableFrom(recipe) ? ShapedRecipe.class : ShapelessRecipe.class.isAssignableFrom(recipe) ? ShapelessRecipe.class : null;
            if (base == null) return false;
            try {
                return recipe.getMethod("matches", CraftingInput.class, Level.class).getDeclaringClass() == base && recipe.getMethod("getIngredients").getDeclaringClass() == base;
            } catch (NoSuchMethodException | LinkageError e) {
                return false;
            }
        }
    };
}
