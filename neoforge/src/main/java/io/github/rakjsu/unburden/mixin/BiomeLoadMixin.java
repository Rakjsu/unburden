package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import io.github.rakjsu.unburden.PaletteDecoder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkSerializer.class)
abstract class BiomeLoadMixin {
    @WrapOperation(method = "read", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"))
    private static DataResult<?> unburden$climate(Codec<?> codec, DynamicOps<?> ops, Object input,
                                                 Operation<DataResult<?>> original,
                                                 @Local Registry<Biome> registry,
                                                 @Share("climate") LocalRef<PaletteDecoder<Holder<Biome>>> local) {
        if (ops == NbtOps.INSTANCE && input instanceof CompoundTag tag) {
            if (local.get() == null) local.set(new PaletteDecoder<>(registry.holderByNameCodec(), registry.asHolderIdMap(),
                    PalettedContainer.Strategy.SECTION_BIOMES, Tag.TAG_STRING));
            var decoded = local.get().read(tag);
            if (decoded != null) return decoded;
        }
        return original.call(codec, ops, input);
    }
}
