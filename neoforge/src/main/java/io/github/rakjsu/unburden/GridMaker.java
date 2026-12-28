package io.github.rakjsu.unburden;

import io.github.rakjsu.unburden.core.StateGrid;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.Property;

/** A block's states are linked one after another, always with the same map: the grid is built on the first and served to the rest. */
public final class GridMaker {
    private static final ThreadLocal<GridMaker> HERE = ThreadLocal.withInitial(GridMaker::new);
    private Map<?, ?> of;
    private StateGrid<?> grid;
    private int served;

    private GridMaker() {}

    /** The grid for this map, or {@code null} if it isn't complete and in order: then the game's path applies. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static StateGrid<?> grid(Map<?, ?> all) {
        GridMaker m = HERE.get();
        if (m.of != all) {
            m.of = all;
            m.served = 0;
            m.grid = StateGrid.of((Map<Map<Property<?>, Comparable<?>>, Object>) all, p -> (java.util.Collection) p.getPossibleValues());
        }
        return m.grid;
    }

    /** How many have been served, which is the position of the next one. On the last one, the map is released. */
    public static int next(Map<?, ?> all) {
        GridMaker m = HERE.get();
        int n = m.served++;
        if (m.served >= all.size()) {
            m.of = null;
            m.grid = null;
        }
        return n;
    }
}
