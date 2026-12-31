package io.github.rakjsu.unburden;

import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Separable weights, scalar sums. Keep the exact sample and rounding order. */
public final class SkyBlend {
    private static final int[] ROW = {0, 1, 4, 6, 4, 1, 0};

    private SkyBlend() {}

    private static void axis(double[] weights, int offset, double fraction) {
        for (int i = 0; i < 6; i++) weights[offset + i] = ROW[i + 1] + fraction * (ROW[i] - ROW[i + 1]);
    }

    public static Vec3 sample(Vec3 point, CubicSampler.Vec3Fetcher colors) {
        int x = Mth.floor(point.x()), y = Mth.floor(point.y()), z = Mth.floor(point.z());
        double[] weights = new double[18];
        axis(weights, 0, point.x() - x);
        axis(weights, 6, point.y() - y);
        axis(weights, 12, point.z() - z);
        double r = 0, g = 0, b = 0, total = 0;
        for (int row = 0; row < 36; row++) {
            int dx = row / 6, dy = row % 6;
            double xy = weights[dx] * weights[6 + dy];
            for (int dz = 0; dz < 6; dz++) {
                double weight = xy * weights[12 + dz];
                Vec3 value = colors.fetch(x + dx - 2, y + dy - 2, z + dz - 2);
                if (value.getClass() != Vec3.class) {
                    // A custom dimension may supply a vector with its own scale operation.
                    value = value.scale(weight);
                    r += value.x;
                    g += value.y;
                    b += value.z;
                } else {
                    r += value.x * weight;
                    g += value.y * weight;
                    b += value.z * weight;
                }
                total += weight;
            }
        }
        double scale = 1.0 / total;
        return new Vec3(r * scale, g * scale, b * scale);
    }
}
