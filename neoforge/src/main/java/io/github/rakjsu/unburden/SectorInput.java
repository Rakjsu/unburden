package io.github.rakjsu.unburden;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

/** A bounded view of the compressed bytes already read from the region. */
public final class SectorInput extends ByteArrayInputStream {
    public SectorInput(byte[] bytes, int offset, int length) {
        super(bytes, offset, length);
    }

    public static final class Decoder extends InflaterInputStream {
        public Decoder(SectorInput input) {
            super(input);
            // Supply only the validated payload, excluding header and sector padding.
            input.feed(inf);
        }
    }

    /** A decoder owns its inflater until close, including when an NBT visitor stops early. */
    public static final class ReusableDecoder extends InflaterInputStream {
        private static final ArrayBlockingQueue<Inflater> IDLE = new ArrayBlockingQueue<>(8);
        private boolean released;

        private static Inflater acquire() {
            Inflater idle = IDLE.poll();
            return idle == null ? new Inflater() : idle;
        }

        public ReusableDecoder(SectorInput input) {
            // All bytes are supplied below. Any subsequent fill can only encounter EOF.
            super(input, acquire(), 1);
            input.feed(inf);
        }

        @Override public synchronized void close() throws IOException {
            if (released) return;
            released = true;
            try {
                super.close();
            } finally {
                inf.reset();
                if (!IDLE.offer(inf)) inf.end();
            }
        }
    }

    private void feed(Inflater target) {
        target.setInput(buf, pos, count - pos);
        pos = count;
    }
}
