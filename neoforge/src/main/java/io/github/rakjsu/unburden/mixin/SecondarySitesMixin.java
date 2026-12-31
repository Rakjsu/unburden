package io.github.rakjsu.unburden.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SecondaryPoiSensor;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SecondaryPoiSensor.class)
abstract class SecondarySitesMixin {
    @Inject(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;)V",
            at = @At("HEAD"), cancellable = true)
    private void unburden$empty(ServerLevel level, Villager villager, CallbackInfo ci) {
        if (villager.getClass() != Villager.class || !villager.getVillagerData().getProfession().secondaryPoi().isEmpty()
                || !level.getServer().isSameThread()) return;
        // Preserve any chunk loads the scan would have triggered at the edge of the loaded area.
        var pos = villager.blockPosition();
        for (int x = (pos.getX() - 4) >> 4; x <= (pos.getX() + 4) >> 4; x++)
            for (int z = (pos.getZ() - 4) >> 4; z <= (pos.getZ() + 4) >> 4; z++)
                if (level.getChunkSource().getChunkNow(x, z) == null) return;
        villager.getBrain().eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
        ci.cancel();
    }
}
