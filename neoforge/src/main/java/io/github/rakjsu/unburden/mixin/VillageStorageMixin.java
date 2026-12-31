package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.VillageColumns;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SectionStorage.class)
abstract class VillageStorageMixin<R> implements VillageColumns {
    @Shadow @Final protected LevelHeightAccessor levelHeightAccessor;
    @Shadow protected abstract Optional<R> get(long pos);
    @Unique private long[] unburden$empty;

    @Override
    public boolean unburden$mayHaveSites(ChunkPos pos) {
        if (!(levelHeightAccessor instanceof ServerLevel level) || !level.getServer().isSameThread()) return true;
        if (unburden$empty == null) {
            unburden$empty = new long[1024];
            Arrays.fill(unburden$empty, Long.MIN_VALUE);
        }
        int slot = unburden$slot(pos.x, pos.z);
        long key = pos.toLong();
        if (unburden$empty[slot] == key && key != Long.MIN_VALUE) return false;
        // Missing means unread. Only skip a column when every section is known to be absent.
        for (int y = level.getMinSection(); y < level.getMaxSection(); y++) {
            Optional<R> section = get(SectionPos.asLong(pos.x, y, pos.z));
            if (section == null || section.isPresent()) return true;
        }
        unburden$empty[slot] = key;
        return false;
    }

    @Unique
    private static int unburden$slot(int x, int z) { return (x & 31) | ((z & 31) << 5); }

    @Unique
    private void unburden$forgetColumn(long pos) {
        if (unburden$empty != null)
            unburden$empty[unburden$slot(SectionPos.x(pos), SectionPos.z(pos))] = Long.MIN_VALUE;
    }

    @Inject(method = "getOrCreate", at = @At("RETURN"))
    private void unburden$created(long pos, CallbackInfoReturnable<R> ci) { unburden$forgetColumn(pos); }

    @Inject(method = "remove", at = @At("HEAD"))
    private void unburden$unloaded(long pos, CallbackInfo ci) { unburden$forgetColumn(pos); }

    @Inject(method = "readColumn(Lnet/minecraft/world/level/ChunkPos;)V", at = {@At("HEAD"), @At("RETURN")})
    private void unburden$loaded(ChunkPos pos, CallbackInfo ci) {
        if (unburden$empty != null) unburden$empty[unburden$slot(pos.x, pos.z)] = Long.MIN_VALUE;
    }
}
