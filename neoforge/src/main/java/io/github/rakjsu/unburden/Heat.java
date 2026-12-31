package io.github.rakjsu.unburden;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.block.state.BlockState;

/** Fire and campfire membership depend on the state and the current tags, never on the mob or position. */
public final class Heat {
    private record Entry(BlockState state, boolean burning) {}
    private static volatile Entry[] table = new Entry[1024];

    private Heat() {}

    public static void forget() { table = new Entry[1024]; }

    public static boolean burning(BlockState state, Operation<Boolean> original) {
        Entry[] current = table;
        int slot = System.identityHashCode(state) & (current.length - 1);
        Entry hit = current[slot];
        if (hit != null && hit.state == state) return hit.burning;
        boolean burning = original.call(state);
        current[slot] = new Entry(state, burning);
        return burning;
    }
}
