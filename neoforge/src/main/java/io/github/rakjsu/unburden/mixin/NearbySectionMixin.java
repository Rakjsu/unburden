package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.Nearby;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.AbortableIterationConsumer.Continuation;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Same order as the section, with a compact horizontal overlap test before reading an entity. */
@Mixin(EntitySection.class)
abstract class NearbySectionMixin<T extends EntityAccess> {
    @Shadow @Final private ClassInstanceMultiMap<T> storage;
    @Unique private Entity[] unburden$members;
    @Unique private long[] unburden$masks;
    @Unique private long unburden$owner;
    @Unique private int unburden$queries;

    @Inject(method = "add", at = @At("HEAD"))
    private void unburden$adding(T entity, CallbackInfo ci) { unburden$forget(); }

    @Inject(method = "remove", at = @At("HEAD"))
    private void unburden$removing(T entity, CallbackInfoReturnable<Boolean> ci) { unburden$forget(); }

    @Unique
    private void unburden$forget() {
        unburden$queries = 0;
        if (unburden$members == null) return;
        for (Entity e : unburden$members) ((Nearby) e).unburden$detach(unburden$masks);
        unburden$members = null;
        unburden$masks = null;
        unburden$owner = 0;
    }

    @Unique
    private boolean unburden$prepare() {
        // Avoid rebuilding on every item spawn or removal in a busy section.
        if (storage.size() < 32 || ++unburden$queries < 5) return false;
        Entity[] members = null;
        long[] masks = null;
        int i = 0;
        for (T access : storage) {
            if (!(access instanceof Entity e) || !(e.level() instanceof ServerLevel level) || !level.getServer().isSameThread()) break;
            if (members == null) {
                members = new Entity[storage.size()];
                masks = new long[members.length];
            }
            if (!((Nearby) e).unburden$attach(masks, i)) break;
            members[i] = e;
            masks[i++] = Nearby.columns(e.getBoundingBox());
        }
        if (i != storage.size()) {
            while (i > 0) ((Nearby) members[--i]).unburden$detach(masks);
            return false;
        }
        unburden$members = members;
        unburden$masks = masks;
        unburden$owner = Thread.currentThread().threadId();
        return true;
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)Lnet/minecraft/util/AbortableIterationConsumer$Continuation;",
            at = @At("HEAD"), cancellable = true)
    private void unburden$nearby(AABB box, AbortableIterationConsumer<T> consumer, CallbackInfoReturnable<Continuation> result) {
        if (unburden$members == null && !unburden$prepare()) return;
        if (Thread.currentThread().threadId() != unburden$owner) return;
        long query = Nearby.columns(box);
        Entity[] members = unburden$members;
        long[] masks = unburden$masks;
        for (int i = 0; i < masks.length; i++) {
            if ((masks[i] & query) == 0) continue;
            @SuppressWarnings("unchecked") T e = (T) members[i];
            if (e.getBoundingBox().intersects(box)) {
                if (consumer.accept(e).shouldAbort()) {
                    result.setReturnValue(Continuation.ABORT);
                    return;
                }
                if (masks != unburden$masks) query = -1L;
            }
        }
        result.setReturnValue(Continuation.CONTINUE);
    }
}
