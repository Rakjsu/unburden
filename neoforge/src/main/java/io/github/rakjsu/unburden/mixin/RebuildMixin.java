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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkSerializer.class)
abstract class RebuildMixin {
    @WrapOperation(method = "read", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/mojang/serialization/Codec;parse(Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult;"))
    private static DataResult<?> unburden$states(Codec<?> codec, DynamicOps<?> ops, Object input,
                                                 Operation<DataResult<?>> original,
                                                 @Share("states") LocalRef<PaletteDecoder<BlockState>> local) {
        if (ops == NbtOps.INSTANCE && input instanceof CompoundTag tag) {
            if (local.get() == null) local.set(new PaletteDecoder<>(BlockState.CODEC, Block.BLOCK_STATE_REGISTRY,
                    PalettedContainer.Strategy.SECTION_STATES, Tag.TAG_COMPOUND));
            var decoded = local.get().read(tag);
            if (decoded != null) return decoded;
        }
        return original.call(codec, ops, input);
    }
}
