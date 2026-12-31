package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.rakjsu.unburden.core.SaveTemp;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelStorageSource.LevelStorageAccess.class)
abstract class AutosaveFileMixin {
    @WrapOperation(method = "saveLevelData", at = @At(value = "INVOKE",
            target = "Ljava/nio/file/Files;createTempFile(Ljava/nio/file/Path;Ljava/lang/String;Ljava/lang/String;[Ljava/nio/file/attribute/FileAttribute;)Ljava/nio/file/Path;"))
    private Path unburden$temp(Path directory, String prefix, String suffix, FileAttribute<?>[] attrs, Operation<Path> original) {
        if ("level".equals(prefix) && ".dat".equals(suffix) && attrs.length == 0) {
            Path file = SaveTemp.take(this, directory);
            if (file != null) return file;
        }
        return original.call(directory, prefix, suffix, attrs);
    }
}
