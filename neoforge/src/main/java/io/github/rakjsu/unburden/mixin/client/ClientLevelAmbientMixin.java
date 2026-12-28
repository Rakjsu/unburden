package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.Ambience;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game asks for the biome of over a thousand blocks per tick just to know whether it emits particles. Almost none do. */
@Mixin(ClientLevel.class)
abstract class ClientLevelAmbientMixin {
    @Unique private final Ambience unburden$ambience = new Ambience((ClientLevel) (Object) this);

    @Inject(method = "animateTick", at = @At("HEAD"))
    private void unburden$fresh(int x, int y, int z, CallbackInfo ci) { unburden$ambience.fresh(); }

    @WrapOperation(method = "doAnimateTick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;isCollisionShapeFullBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean unburden$nothingInTheAir(BlockState state, BlockGetter level, BlockPos pos, Operation<Boolean> original) {
        return original.call(state, level, pos) || !unburden$ambience.possible(pos.getX(), pos.getY(), pos.getZ());
    }
}
