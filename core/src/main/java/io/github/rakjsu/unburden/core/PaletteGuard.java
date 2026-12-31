package io.github.rakjsu.unburden.core;

import java.util.function.Function;

/** One monitor per palette. Only a conflicting access waits for the owner's report. */
public final class PaletteGuard {
    private Thread owner;
    private Thread contender;
    private RuntimeException failure;

    public synchronized void enter() {
        if (failure != null) throw failure;
        Thread current = Thread.currentThread();
        if (owner == null) {
            owner = current;
            return;
        }
        if (owner == current) throw new IllegalStateException("Recursive palette access");
        if (contender == null) contender = current;
        boolean interrupted = false;
        while (failure == null) {
            try {
                wait();
            } catch (InterruptedException ignored) {
                interrupted = true;
            }
        }
        if (interrupted) current.interrupt();
        throw failure;
    }

    public synchronized void exit(Function<Thread, RuntimeException> report) {
        if (failure != null) throw failure;
        owner = null;
        if (contender == null) return;
        try {
            failure = report.apply(contender);
        } finally {
            if (failure == null) failure = new IllegalStateException("Concurrent palette access");
            contender = null;
            notifyAll();
        }
        throw failure;
    }
}
