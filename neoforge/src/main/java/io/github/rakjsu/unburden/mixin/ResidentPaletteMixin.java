package io.github.rakjsu.unburden.mixin;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.PalettedContainer.Configuration;
import net.minecraft.world.level.chunk.PalettedContainer.Strategy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Share only immutable metadata. Palettes, resize handlers and writable data stay private. */
@Mixin(targets = "net.minecraft.world.level.chunk.PalettedContainer$Data")
abstract class ResidentPaletteMixin {
    @Unique private static final ZeroBitStorage UNBURDEN_BLOCKS = new ZeroBitStorage(4096);
    @Unique private static final ZeroBitStorage UNBURDEN_BIOMES = new ZeroBitStorage(64);
    @Unique private static final ConcurrentHashMap<Configuration<?>, Configuration<?>> UNBURDEN_CONFIGS = new ConcurrentHashMap<>();

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static Configuration<?> unburden$configuration(Configuration<?> config) {
        if (config.bits() < 0 || config.bits() > 32) return config;
        var factory = config.factory();
        if (factory != Strategy.SINGLE_VALUE_PALETTE_FACTORY && factory != Strategy.LINEAR_PALETTE_FACTORY
                && factory != Strategy.HASHMAP_PALETTE_FACTORY) return config;
        var existing = UNBURDEN_CONFIGS.putIfAbsent(config, config);
        return existing == null ? config : existing;
    }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static BitStorage unburden$empty(BitStorage storage) {
        if (storage.getClass() != ZeroBitStorage.class) return storage;
        return switch (storage.getSize()) {
            case 4096 -> UNBURDEN_BLOCKS;
            case 64 -> UNBURDEN_BIOMES;
            default -> storage;
        };
    }
}
