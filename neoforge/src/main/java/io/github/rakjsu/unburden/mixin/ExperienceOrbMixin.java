package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Orbs of the same value always merge (the game only merges 1 in 40), and the stack is picked up in batches. Total experience doesn't change. */
@Mixin(ExperienceOrb.class)
abstract class ExperienceOrbMixin {
    @Unique private static final int UNBURDEN_BATCH = 64;
    @Shadow private int count;
    @Shadow public int value;
    @Unique private boolean unburden$repeating;
    @Unique private int unburden$before;

    @Inject(method = "canMerge(Lnet/minecraft/world/entity/ExperienceOrb;II)Z", at = @At("HEAD"), cancellable = true)
    private static void unburden$sameValue(ExperienceOrb orb, int id, int value, CallbackInfoReturnable<Boolean> ci) {
        ci.setReturnValue(!orb.isRemoved() && orb.value == value);
    }

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void unburden$remember(Player player, CallbackInfo ci) { if (!unburden$repeating) unburden$before = count; }

    /** Each unit goes through the game's path, with item mending and the notice to other mods. If one of them cancels, the batch stops. */
    @Inject(method = "playerTouch", at = @At("RETURN"))
    private void unburden$wholeBatch(Player player, CallbackInfo ci) {
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        if (unburden$repeating || player.level().isClientSide || self.isRemoved() || count == unburden$before) return;
        unburden$repeating = true;
        try {
            int batch = unburden$batch(player);
            for (int i = 1; i < batch && count > 0 && !self.isRemoved(); i++) {
                int before = count;
                player.takeXpDelay = 0;
                self.playerTouch(player);
                if (count == before) break;
            }
        } finally {
            unburden$repeating = false;
            player.takeXpDelay = 2;
        }
    }

    /** Alone, a whole batch. With someone else in range, an eighth of the stack at a time: the two take turns, and the split stays close to the game's. */
    @Unique
    private int unburden$batch(Player player) {
        ExperienceOrb self = (ExperienceOrb) (Object) this;
        boolean shared = !player.level().getEntitiesOfClass(Player.class, self.getBoundingBox().inflate(3), p -> p != player && !p.isSpectator() && p.isAlive()).isEmpty();
        return shared ? Math.max(1, unburden$before / 8) : UNBURDEN_BATCH;
    }

    /** One sound and one animation per batch. */
    @WrapWithCondition(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;take(Lnet/minecraft/world/entity/Entity;I)V"))
    private boolean unburden$onceForAll(Player player, Entity orb, int amount) { return !unburden$repeating; }
}
