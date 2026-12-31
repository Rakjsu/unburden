package io.github.rakjsu.unburden.core;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaletteGuardTest {
    @Test void independentGuardsAllowRepeatedUse() {
        PaletteGuard a = new PaletteGuard(), b = new PaletteGuard();
        for (int i = 0; i < 1000; i++) {
            a.enter();
            b.enter();
            b.exit(t -> fail());
            a.exit(t -> fail());
        }
    }

    @Test void bothThreadsReceiveTheSameReportEvenWhenInterrupted() throws Exception {
        PaletteGuard gate = new PaletteGuard();
        gate.enter();
        var got = new AtomicReference<RuntimeException>();
        Thread other = Thread.ofPlatform().daemon().start(() -> {
            try { gate.enter(); }
            catch (RuntimeException problem) { got.set(problem); }
        });
        long end = System.nanoTime() + 2_000_000_000L;
        while (other.isAlive() && other.getState() != Thread.State.WAITING && System.nanoTime() < end)
            Thread.sleep(1);
        assertEquals(Thread.State.WAITING, other.getState());
        other.interrupt();
        var failure = new IllegalStateException("overlap");
        assertSame(failure, assertThrows(IllegalStateException.class, () -> gate.exit(t -> {
            assertSame(other, t);
            return failure;
        })));
        other.join(2000);
        assertFalse(other.isAlive());
        assertSame(failure, got.get());
        assertTrue(other.isInterrupted());
    }
}
