package io.github.rakjsu.unburden.core;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/** Per-thread terrain colours. Neither the world nor a callback capturing it may outlive a session here. */
public final class ColourWindows {
    private record Entry(WeakReference<Object> resolver, ColourWindow window) {}

    private final Entry[] entries = new Entry[8];
    private WeakReference<Object> world = new WeakReference<>(null);
    private int next;

    public ColourWindow forResolver(Object level, Object resolver) {
        if (!world.refersTo(level)) {
            Arrays.fill(entries, null);
            world = new WeakReference<>(level);
            next = 0;
        }
        int free = -1;
        for (int i = 0; i < entries.length; i++) {
            Entry entry = entries[i];
            if (entry == null) {
                if (free < 0) free = i;
                break;
            }
            if (entry.resolver.refersTo(resolver)) return entry.window;
            if (free < 0 && entry.resolver.refersTo(null)) free = i;
        }
        if (free < 0) {
            free = next;
            next = (next + 1) % entries.length;
        }
        ColourWindow fresh = new ColourWindow();
        entries[free] = new Entry(new WeakReference<>(resolver), fresh);
        return fresh;
    }
}
