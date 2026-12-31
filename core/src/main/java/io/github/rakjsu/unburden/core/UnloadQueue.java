package io.github.rakjsu.unburden.core;

import java.util.AbstractQueue;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;

/** Producers enqueue from completion callbacks. The server runs tasks outside the lock. */
public final class UnloadQueue<E> extends AbstractQueue<E> {
    private ArrayDeque<E> items = new ArrayDeque<>();
    private boolean oversized;

    @Override public synchronized boolean offer(E task) {
        items.addLast(task);
        if (items.size() > 16384) oversized = true;
        return true;
    }

    @Override public synchronized E poll() {
        E head = items.pollFirst();
        if (oversized && items.isEmpty()) {
            items = new ArrayDeque<>();
            oversized = false;
        }
        return head;
    }

    @Override public synchronized E peek() { return items.peekFirst(); }
    @Override public synchronized int size() { return items.size(); }
    @Override public synchronized Iterator<E> iterator() { return List.copyOf(items).iterator(); }
}
