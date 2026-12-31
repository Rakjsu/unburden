package io.github.rakjsu.unburden;

import com.mojang.blaze3d.vertex.VertexBuffer;

/** Only section layers may defer their GL names. Worker threads still get a stable object. */
public final class SectionBuffer extends VertexBuffer {
    public SectionBuffer() { super(Usage.STATIC); }
}
