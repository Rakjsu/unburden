package io.github.rakjsu.unburden.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.core.SectionPos;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySectionStorage.class)
abstract class LocalSectionMixin<T extends EntityAccess> {
    @Shadow @Final private Long2ObjectMap<EntitySection<T>> sections;

    // Include the game's search margins. A single key needs no ordered tree iterator.
    @Inject(method = "forEachAccessibleNonEmptySection", at = @At("HEAD"), cancellable = true)
    private void unburden$singleSection(AABB box, AbortableIterationConsumer<EntitySection<T>> visit, CallbackInfo ci) {
        // Small herds in compact worlds did not benefit from checking the bounds twice.
        if (sections.size() < 256) return;
        int x = SectionPos.posToSectionCoord(box.minX - 2);
        if (x != SectionPos.posToSectionCoord(box.maxX + 2)) return;
        int z = SectionPos.posToSectionCoord(box.minZ - 2);
        if (z != SectionPos.posToSectionCoord(box.maxZ + 2)) return;
        int y = SectionPos.posToSectionCoord(box.minY - 4);
        if (y != SectionPos.posToSectionCoord(box.maxY)) return;
        long key = SectionPos.asLong(x, y, z);
        // Leave out-of-range keys and the last signed X column to the ordered traversal.
        if (SectionPos.y(key) != y || SectionPos.z(key) != z || SectionPos.x(key) != x
                || SectionPos.asLong(x, -1, -1) == Long.MAX_VALUE) return;
        EntitySection<T> section = sections.get(key);
        if (section != null && !section.isEmpty() && section.getStatus().isAccessible()) visit.accept(section);
        ci.cancel();
    }
}
