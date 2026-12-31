package io.github.rakjsu.unburden;

import it.unimi.dsi.fastutil.longs.AbstractLong2ObjectMap.BasicEntry;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.NoSuchElementException;

/** Only the position survives a tick. ChunkMap replaces its visible map as tickets change. */
public final class SaveCursor {
    private boolean resume;
    private long last;

    public <T> ObjectIterator<T> slice(Long2ObjectLinkedOpenHashMap<T> visible) {
        var entries = visible.long2ObjectEntrySet();
        var it = resume && visible.containsKey(last) ? entries.fastIterator(new BasicEntry<T>(last, null))
                : entries.fastIterator();
        // Aim for one sweep per 100 available ticks even on large servers.
        int limit = Math.max(256, (visible.size() + 99) / 100);
        return new ObjectIterator<>() {
            private int remaining = limit;

            public boolean hasNext() { return remaining > 0 && it.hasNext(); }

            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                var entry = it.next();
                remaining--;
                last = entry.getLongKey();
                resume = it.hasNext();
                return entry.getValue();
            }
        };
    }

    public void reset() { resume = false; }
}
