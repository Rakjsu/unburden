package io.github.rakjsu.unburden;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

/** The Aether asks its placement rules about every block that changes, redstone included. Which rules can apply depends only on the block state. */
public final class Notices {
    /** In these, {@code matches} says no whenever the ingredient does. Any other class is always kept. */
    private static final List<String> BY_STATE = List.of("com.aetherteam.aether.recipe.recipes.ban.BlockBanRecipe", "com.aetherteam.aether.recipe.recipes.block.PlacementConversionRecipe");

    private record Rules(List<?> all, int tags, Map<BlockState, List<?>> byState) {}

    private static volatile Rules bans, conversions;

    private Notices() {}

    public static List<?> bansFor(List<?> all, BlockState state) {
        Rules r = bans;
        if (r == null || r.all != all || r.tags != RecipeIndex.tags()) bans = r = new Rules(all, RecipeIndex.tags(), new ConcurrentHashMap<>());
        return r.byState.computeIfAbsent(state, s -> thatFit(all, s));
    }

    public static List<?> conversionsFor(List<?> all, BlockState state) {
        Rules r = conversions;
        if (r == null || r.all != all || r.tags != RecipeIndex.tags()) conversions = r = new Rules(all, RecipeIndex.tags(), new ConcurrentHashMap<>());
        return r.byState.computeIfAbsent(state, s -> thatFit(all, s));
    }

    private static List<?> thatFit(List<?> all, BlockState state) {
        List<Object> out = new ArrayList<>();
        for (Object o : all) if (mayFit(((RecipeHolder<?>) o).value(), state)) out.add(o);
        return List.copyOf(out);
    }

    @SuppressWarnings("unchecked")
    private static boolean mayFit(Object recipe, BlockState state) {
        if (!BY_STATE.contains(recipe.getClass().getName())) return true;
        try {
            Method ingredient = recipe.getClass().getMethod("getIngredient");
            return ((Predicate<BlockState>) ingredient.invoke(recipe)).test(state);
        } catch (ReflectiveOperationException | ClassCastException e) {
            return true;      // another version of the mod: let it decide
        }
    }
}
