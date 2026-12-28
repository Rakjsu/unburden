package io.github.rakjsu.unburden;

import java.util.concurrent.atomic.AtomicLong;

/** Goes up whenever the game throws away terrain colors: new chunk, changed biome, another world. */
public final class TintVersion {
    private static final AtomicLong NOW = new AtomicLong();

    private TintVersion() {}

    public static long now() { return NOW.get(); }

    public static void changed() { NOW.incrementAndGet(); }
}
