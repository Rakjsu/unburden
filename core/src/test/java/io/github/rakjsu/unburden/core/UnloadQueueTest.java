package io.github.rakjsu.unburden.core;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UnloadQueueTest {
    @Test void severalProducersOneConsumer() throws Exception {
        var queue = new UnloadQueue<Integer>();
        int[] next = new int[4];
        var workers = new CompletableFuture<?>[next.length];
        for (int i = 0; i < workers.length; i++) {
            int id = i;
            workers[i] = CompletableFuture.runAsync(() -> {
                for (int n = 0; n < 5000; n++) queue.add(4 * n + id);
            });
        }
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        int count = 0;
        while (count < 20000 && System.nanoTime() < deadline) {
            Integer item = queue.poll();
            if (item == null) { Thread.yield(); continue; }
            assertEquals(next[item % 4]++, item / 4);
            count++;
        }
        CompletableFuture.allOf(workers).get(10, TimeUnit.SECONDS);
        assertEquals(20000, count);
        assertTrue(queue.isEmpty());
        assertThrows(NullPointerException.class, () -> queue.offer(null));
        queue.add(9);
        assertEquals(9, queue.peek());
        assertEquals(1, queue.size());
        assertEquals(9, queue.remove());
    }
}
