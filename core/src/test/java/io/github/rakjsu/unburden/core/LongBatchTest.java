package io.github.rakjsu.unburden.core;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LongBatchTest {
    @Test void multipleBatchesShortReadsAndTruncation() throws IOException {
        var expected = new Random(19).longs(2049).toArray();
        byte[] bytes = new byte[8 * expected.length];
        ByteBuffer.wrap(bytes).asLongBuffer().put(expected);
        var incomplete = new DataInputStream(new ByteArrayInputStream(bytes, 0, bytes.length - 1));
        assertThrows(EOFException.class, () -> LongBatch.read(incomplete, expected.length));
        var split = new ByteArrayInputStream(bytes) {
            @Override public int read(byte[] b, int offset, int len) {
                return super.read(b, offset, Math.min(len, 7));
            }
        };
        assertArrayEquals(expected, LongBatch.read(new DataInputStream(split), expected.length));
    }

    @Test void nestedReadDoesNotOverwriteOuterBuffer() throws IOException {
        byte[] bytes = new byte[256];
        bytes[7] = 9;
        var outer = new ByteArrayInputStream(bytes) {
            @Override public int read(byte[] b, int offset, int len) {
                int n = super.read(b, offset, len);
                var nested = new DataInputStream(new ByteArrayInputStream(new byte[256]));
                assertEquals(0, assertDoesNotThrow(() -> LongBatch.read(nested, 32))[0]);
                return n;
            }
        };
        assertEquals(9, LongBatch.read(new DataInputStream(outer), 32)[0]);
    }
}
