package io.github.rakjsu.unburden.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class SaveTempTest {
    @TempDir Path dir;

    @Test void onlyOwnerMayTakeOnceAndCloseLeavesClaimedFileAlone() throws IOException {
        Path claimed;
        try (var scope = SaveTemp.begin(this, dir, Runnable::run)) {
            assertNotNull(scope);
            assertNull(SaveTemp.begin(this, dir, Runnable::run));
            assertNull(SaveTemp.take(new Object(), dir));
            assertNull(SaveTemp.take(this, dir.resolve("other")));
            claimed = SaveTemp.take(this, dir);
            assertNotNull(claimed);
            assertNull(SaveTemp.take(this, dir));
        }
        assertTrue(Files.isRegularFile(claimed));
    }

    @Test void pendingWorkNeverBlocksAndCleansUpAfterScopeEnds() throws IOException {
        var queue = new ArrayDeque<Runnable>();
        try (var scope = SaveTemp.begin(this, dir, queue::add)) {
            assertNotNull(scope);
            assertNull(SaveTemp.take(this, dir));
        }
        queue.remove().run();
        try (var files = Files.list(dir)) { assertEquals(0, files.count()); }
    }

    @Test void failedOrRejectedCreationLeavesNormalPathAvailable() {
        assertNull(SaveTemp.begin(this, dir, task -> { throw new RejectedExecutionException(); }));
        var missing = dir.resolve("missing");
        try (var scope = SaveTemp.begin(this, missing, Runnable::run)) {
            assertNotNull(scope);
            assertNull(SaveTemp.take(this, missing));
        }
    }

    @Test void abortedSaveLeavesWorldAndBackupIntact() throws IOException {
        var live = Files.writeString(dir.resolve("level.dat"), "current");
        var backup = Files.writeString(dir.resolve("level.dat_old"), "old");
        try (var scope = SaveTemp.begin(this, dir, Runnable::run)) { assertNotNull(scope); }
        assertEquals("current", Files.readString(live));
        assertEquals("old", Files.readString(backup));
        try (var files = Files.list(dir)) { assertEquals(2, files.count()); }
    }
}
