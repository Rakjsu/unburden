package io.github.rakjsu.unburden;

import java.lang.ref.SoftReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import net.minecraft.world.phys.shapes.CubeVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Thousands of block states have the same shape, each with its own copy. Here equal shapes are a single one, and so are their faces. */
public final class ShapePool {
    private record Form(Class<?> kind, double[][] lines, long[] full) {
        @Override
        public boolean equals(Object o) { return o instanceof Form f && f.kind == kind && Arrays.equals(f.full, full) && Arrays.deepEquals(f.lines, lines); }

        @Override
        public int hashCode() { return Arrays.deepHashCode(lines) * 31 + Arrays.hashCode(full); }
    }

    private static final class Pool {
        final Map<Form, VoxelShape> forms = new HashMap<>();
        final Map<VoxelShape, VoxelShape> known = new IdentityHashMap<>();
        final Map<VoxelShape, VoxelShape[]> faces = new IdentityHashMap<>();
    }

    /** Released by Java if memory gets tight: rebuilding only costs time. */
    private static SoftReference<Pool> pool = new SoftReference<>(null);

    private ShapePool() {}

    private static Pool pool() {
        Pool p = pool.get();
        if (p == null) pool = new SoftReference<>(p = new Pool());
        return p;
    }

    /** The first shape equal to this one. Shapes from other mods pass straight through: they may do more than they show. */
    public static synchronized VoxelShape same(VoxelShape s) {
        if (s == Shapes.block() || s == Shapes.empty() || s.getClass() != ArrayVoxelShape.class && s.getClass() != CubeVoxelShape.class) return s;
        Pool p = pool();
        VoxelShape known = p.known.get(s);
        if (known != null) return known;
        double[][] lines = new double[3][];
        for (Direction.Axis a : Direction.Axis.values()) lines[a.ordinal()] = s.getCoords(a).toDoubleArray();
        DiscreteVoxelShape d = s.shape;
        int x = d.getSize(Direction.Axis.X), y = d.getSize(Direction.Axis.Y), z = d.getSize(Direction.Axis.Z), n = 0;
        long[] full = new long[(x * y * z + 63) / 64];
        for (int i = 0; i < x; i++) for (int j = 0; j < y; j++) for (int k = 0; k < z; k++, n++) if (d.isFull(i, j, k)) full[n >> 6] |= 1L << n;
        VoxelShape first = p.forms.putIfAbsent(new Form(s.getClass(), lines, full), s);
        if (first == null) first = s;
        p.known.put(s, first);
        return first;
    }

    public static synchronized VoxelShape face(VoxelShape s, Direction side, java.util.function.BiFunction<VoxelShape, Direction, VoxelShape> make) {
        VoxelShape one = same(s);
        VoxelShape[] all = pool().faces.computeIfAbsent(one, k -> new VoxelShape[6]);
        VoxelShape f = all[side.ordinal()];
        return f != null ? f : (all[side.ordinal()] = make.apply(one, side));
    }
}
