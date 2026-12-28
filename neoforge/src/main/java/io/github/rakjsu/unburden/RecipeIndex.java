package io.github.rakjsu.unburden;

import io.github.rakjsu.unburden.api.RecipeHints;
import io.github.rakjsu.unburden.core.KeyIndex;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;

/** The recipes of a manager, found by item. Each type is built on the first lookup. */
public final class RecipeIndex {
    /** A short list is faster to scan than to look up: measured on the vanilla furnace, with about 70 recipes. */
    private static final int WORTH_IT = 128;
    /** Goes up when tags change: the items of each ingredient may be different. */
    private static volatile int tags;

    private record Entry(Object source, int tags, KeyIndex<Item, RecipeHolder<?>> index) {}

    private final Map<Object, Entry> types = new ConcurrentHashMap<>();

    static void forget() { tags++; }

    static int tags() { return tags; }

    /** The recipes that can serve this input, in the game's order. {@code all} is the type's list, and it changes when recipes are reloaded. */
    @SuppressWarnings("unchecked")
    public <T> Collection<T> narrow(Object type, Collection<T> all, RecipeInput input) {
        if (all.size() < WORTH_IT) return all;
        int now = tags;
        Entry e = types.get(type);
        if (e == null || e.source != all || e.tags != now) {
            e = new Entry(all, now, new KeyIndex<>((Collection<RecipeHolder<?>>) all, RecipeIndex::needs));
            types.put(type, e);
        }
        if (e.index.unindexed() == e.index.size()) return all;
        List<Item> items = new ArrayList<>(input.size());
        for (int i = 0; i < input.size(); i++) {
            ItemStack s = input.getItem(i);
            if (!s.isEmpty() && !items.contains(s.getItem())) items.add(s.getItem());
        }
        return (Collection<T>) e.index.candidates(items);
    }

    /** The items of the rarest ingredient: without one of them, the recipe doesn't work. */
    private static Collection<Item> needs(RecipeHolder<?> holder) {
        if (!RecipeHints.areRequired(holder.value().getClass())) return null;
        ItemStack[] fewest = null;
        for (Ingredient i : holder.value().getIngredients()) {
            if (i.isEmpty() || i.isCustom()) continue;      // another mod's ingredient may accept more than it shows
            ItemStack[] of = i.getItems();
            if (fewest == null || of.length < fewest.length) fewest = of;
        }
        if (fewest == null) return null;
        List<Item> out = new ArrayList<>(fewest.length);
        for (ItemStack s : fewest) out.add(s.getItem());
        return out;
    }
}
