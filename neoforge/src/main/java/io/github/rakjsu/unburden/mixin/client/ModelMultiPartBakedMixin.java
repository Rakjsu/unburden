package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.BitSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** The model now belongs to several block states, and several threads build terrain at once: the list of parts for each state is stored safely. */
@Mixin(MultiPartBakedModel.class)
abstract class ModelMultiPartBakedMixin {
    /** Only exists once the model shows up: many are never drawn. */
    @Unique private volatile Map<BlockState, BitSet> unburden$parts;

    @WrapMethod(method = "getSelectors")
    private BitSet unburden$safely(BlockState state, Operation<BitSet> original) {
        Map<BlockState, BitSet> all = unburden$parts;
        BitSet known = state == null || all == null ? null : all.get(state);
        if (known != null) return known;
        synchronized (this) {
            BitSet parts = original.call(state);
            if (state != null) {
                if (unburden$parts == null) unburden$parts = new ConcurrentHashMap<>(4);
                unburden$parts.put(state, parts);
            }
            return parts;
        }
    }
}
