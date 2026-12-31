package io.github.rakjsu.unburden.core;

import java.io.DataInput;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;

/** Big-endian scratch space. A nested read must not overwrite the outer batch. */
public final class LongBatch {
    private static final ThreadLocal<LongBatch> LOCAL = ThreadLocal.withInitial(LongBatch::new);
    private final byte[] bytes = new byte[8192];
    private final LongBuffer view = ByteBuffer.wrap(bytes).asLongBuffer();
    private boolean active;

    public static long[] read(DataInput input, int length) throws IOException {
        LongBatch batch = LOCAL.get();
        if (batch.active) batch = new LongBatch();
        batch.active = true;
        try {
            long[] values = new long[length];
            int offset = 0;
            while (offset < length) {
                int count = Math.min(length - offset, batch.view.capacity());
                input.readFully(batch.bytes, 0, count * Long.BYTES);
                batch.view.get(0, values, offset, count);
                offset += count;
            }
            return values;
        } finally {
            batch.active = false;
        }
    }
}
