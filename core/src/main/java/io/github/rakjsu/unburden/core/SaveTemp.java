package io.github.rakjsu.unburden.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/** One empty file for one synchronous autosave. Never owns the live world file or backup. */
public final class SaveTemp implements AutoCloseable {
    private static final ThreadLocal<SaveTemp> ACTIVE = new ThreadLocal<>();
    private final Object owner;
    private final Path directory;
    private CompletableFuture<Path> pending;

    public static SaveTemp begin(Object owner, Path directory, Executor executor) {
        if (ACTIVE.get() != null) return null;
        try {
            var slot = new SaveTemp(owner, directory, executor);
            ACTIVE.set(slot);
            return slot;
        } catch (RejectedExecutionException ignored) {
            return null;
        }
    }

    private SaveTemp(Object owner, Path directory, Executor executor) {
        this.owner = owner;
        this.directory = directory;
        pending = CompletableFuture.supplyAsync(() -> {
            try { return Files.createTempFile(directory, "level", ".dat"); }
            catch (IOException | RuntimeException ignored) { return null; }
        }, executor);
    }

    public static Path take(Object owner, Path directory) {
        var slot = ACTIVE.get();
        if (slot == null || slot.owner != owner || !slot.directory.equals(directory) || slot.pending == null)
            return null;
        // A busy executor must never hold up the server. Close will reclaim a late file.
        if (!slot.pending.isDone()) return null;
        Path file = slot.pending.getNow(null);
        slot.pending = null;
        return file;
    }

    @Override
    public void close() {
        ACTIVE.remove();
        if (pending != null) pending.thenAccept(file -> {
            if (file == null) return;
            try { Files.deleteIfExists(file); }
            catch (IOException | SecurityException error) {
                System.getLogger("Unburden").log(System.Logger.Level.WARNING, "Unused save file " + file, error);
            }
        });
    }
}
