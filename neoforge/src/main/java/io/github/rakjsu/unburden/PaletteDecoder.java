package io.github.rakjsu.unburden;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.github.rakjsu.unburden.mixin.PaletteUnpack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Optional;
import java.util.stream.LongStream;
import net.minecraft.core.IdMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;

/** Scoped to one chunk read. Only successful element decodes are reusable.
 * Each section still gets its own palette, storage and resize handler. */
public final class PaletteDecoder<T> {
    private final HashMap<Tag, T> values = new HashMap<>();
    private final Codec<T> codec;
    private final IdMap<T> ids;
    private final PalettedContainer.Strategy strategy;
    private final int type;

    public PaletteDecoder(Codec<T> codec, IdMap<T> ids, PalettedContainer.Strategy strategy, int type) {
        this.codec = codec;
        this.ids = ids;
        this.strategy = strategy;
        this.type = type;
    }

    public DataResult<PalettedContainer<T>> read(CompoundTag section) {
        var entries = section.getList("palette", type);
        int size = entries.size();
        if (size == 0 || size > 256 || section.size() != (size == 1 ? 1 : 2)) return null;
        if (size > 1 && !section.contains("data", Tag.TAG_LONG_ARRAY)) return null;
        var palette = new ArrayList<T>(size);
        for (int i = 0; i < size; i++) {
            var key = entries.get(i);
            T value = values.get(key);
            if (value == null) {
                var decoded = codec.parse(NbtOps.INSTANCE, key);
                if (decoded.error().isPresent()) return null;
                value = decoded.result().orElseThrow();
                if (values.size() < 256) values.put(key, value);
            }
            palette.add(value);
        }
        // The game unpacks the stream into a fresh array and validates the bit widths.
        Optional<LongStream> data = size == 1 ? Optional.empty() : Optional.of(Arrays.stream(section.getLongArray("data")));
        var result = PaletteUnpack.unburden$unpack(ids, strategy, new PalettedContainerRO.PackedData<>(palette, data));
        return result.error().isPresent() ? null : result;
    }
}
