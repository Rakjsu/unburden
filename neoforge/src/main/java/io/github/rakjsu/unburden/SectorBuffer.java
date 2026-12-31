package io.github.rakjsu.unburden;

import java.nio.ByteBuffer;

/** A single sector window per I/O thread, used only by scoped storage reads. */
public final class SectorBuffer {
    private static final ThreadLocal<SectorBuffer> LOCAL = ThreadLocal.withInitial(SectorBuffer::new);
    private ByteBuffer cached;
    private int depth;
    private boolean opening;

    public static SectorBuffer enter() {
        var scope = LOCAL.get();
        scope.depth++;
        return scope;
    }

    public void leave() { depth--; }
    public static void opening(boolean value) { LOCAL.get().opening = value; }

    public static ByteBuffer borrow(int size) {
        var scope = LOCAL.get();
        if (scope.depth != 1 || !scope.opening || size > 65536 || size <= 0) return null;
        scope.opening = false;
        if (scope.cached == null || scope.cached.capacity() < size)
            scope.cached = ByteBuffer.allocate(size);
        return scope.cached.clear().limit(size);
    }
}
