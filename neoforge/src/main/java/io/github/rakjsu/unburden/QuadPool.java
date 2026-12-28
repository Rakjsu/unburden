package io.github.rakjsu.unburden;

import io.github.rakjsu.unburden.mixin.client.ModelQuadAccessor;
import java.lang.ref.SoftReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;

/** Identical faces in different models end up using the same numbers. */
public final class QuadPool {
    private record Numbers(int[] of) {
        @Override
        public boolean equals(Object o) { return o instanceof Numbers n && Arrays.equals(n.of, of); }

        @Override
        public int hashCode() { return Arrays.hashCode(of); }
    }

    private static final int MOST = 400_000;
    private static SoftReference<Map<Numbers, int[]>> pool = new SoftReference<>(null);

    private QuadPool() {}

    /** Once everything is loaded, the table would only take up space. */
    public static synchronized void done() { pool.clear(); }

    public static synchronized void share(List<BakedQuad> quads) {
        if (quads == null || quads.isEmpty()) return;
        Map<Numbers, int[]> p = pool.get();
        if (p == null || p.size() > MOST) pool = new SoftReference<>(p = new HashMap<>());
        for (BakedQuad q : quads) {
            if (q.getClass() != BakedQuad.class) continue;
            ModelQuadAccessor a = (ModelQuadAccessor) q;
            int[] mine = a.unburden$vertices(), first = p.putIfAbsent(new Numbers(mine), mine);
            if (first != null && first != mine) a.unburden$vertices(first);
        }
    }
}
