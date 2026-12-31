package io.github.rakjsu.unburden.core;

/** One server thread. Nested polls can be waiting on a required chunk. */
public final class ChunkWindow {
    private int depth;
    private boolean active;
    private long deadline;

    public void begin(long now, long target, long period) {
        long reserve = Math.min(2_000_000L, period / 10);
        // Use the remaining tick rather than a fixed slice. A task already in
        // progress cannot be interrupted, so leave a small margin at the end.
        long cap = period - reserve;
        deadline = now + Math.max(reserve, Math.min(cap, target - now - reserve));
        active = true;
    }

    public void end() { active = false; }
    public void push() { depth++; }
    public void pop() { depth--; }
    public boolean expired(long now) { return active && depth == 1 && now - deadline >= 0; }
}
