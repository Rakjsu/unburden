package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.core.SaveTemp;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MinecraftServer.class)
abstract class AutosaveMixin {
    @Shadow @Final protected LevelStorageSource.LevelStorageAccess storageSource;

    @WrapOperation(method = "tickServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;saveEverything(ZZZ)Z"))
    private boolean unburden$save(MinecraftServer server, boolean silent, boolean flush, boolean force,
            Operation<Boolean> original) {
        try (var slot = SaveTemp.begin(storageSource, storageSource.getLevelDirectory().path(), Util.ioPool())) {
            return original.call(server, silent, flush, force);
        }
    }
}
