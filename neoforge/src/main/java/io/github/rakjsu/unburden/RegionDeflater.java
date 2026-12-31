package io.github.rakjsu.unburden;

import java.io.OutputStream;
import java.util.zip.DeflaterOutputStream;

/** Let the JDK own and release the compressor, including on failed writes. */
public final class RegionDeflater extends DeflaterOutputStream {
    public RegionDeflater(OutputStream output) {
        super(output);
        def.setLevel(4);
    }
}
