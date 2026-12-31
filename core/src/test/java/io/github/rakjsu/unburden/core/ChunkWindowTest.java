package io.github.rakjsu.unburden.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ChunkWindowTest {
    @Test void onlyOuterPollYieldsAndNextTickRestoresProgress() {
        var window = new ChunkWindow();
        window.push();
        assertFalse(window.expired(100_000_000));
        window.pop();
        window.begin(0, 50_000_000, 50_000_000);
        window.push();
        assertFalse(window.expired(47_999_999));
        assertTrue(window.expired(48_000_000));
        window.push();
        assertFalse(window.expired(99_000_000));
        window.pop();
        assertTrue(window.expired(99_000_000));
        window.pop();
        window.end();
        window.begin(100_000_000, 50_000_000, 50_000_000);
        window.push();
        assertFalse(window.expired(101_000_000));
        assertTrue(window.expired(102_000_000));
        window.pop();
        window.end();
    }

    @Test void cannotBorrowTimeFromFutureTicks() {
        var window = new ChunkWindow();
        window.begin(0, 120_000_000, 50_000_000);
        window.push();
        assertTrue(window.expired(48_000_000));
        window.pop();
        window.end();
    }

    @Test void stopsApplyingOutsideTheWaitAndScalesWithTickRate() {
        var window = new ChunkWindow();
        window.begin(0, 5_000_000, 5_000_000);
        window.push();
        assertFalse(window.expired(4_499_999));
        assertTrue(window.expired(4_500_000));
        window.pop();
        window.end();
        window.push();
        assertFalse(window.expired(10_000_000));
        window.pop();
    }

    @Test void leavesRoomForTickAndHandlesClockWrap() {
        var window = new ChunkWindow();
        long start = Long.MAX_VALUE - 10;
        window.begin(start, start + 12_000_000, 50_000_000);
        window.push();
        assertFalse(window.expired(start + 9_999_999));
        assertTrue(window.expired(start + 10_000_000));
        window.pop();
        window.end();
    }
}
