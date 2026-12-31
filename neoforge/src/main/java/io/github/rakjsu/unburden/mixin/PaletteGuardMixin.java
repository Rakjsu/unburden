package io.github.rakjsu.unburden.mixin;

import io.github.rakjsu.unburden.core.PaletteGuard;
import net.minecraft.util.ThreadingDetector;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The private detector field keeps a marker. All synchronization is per container. */
@Mixin(PalettedContainer.class)
abstract class PaletteGuardMixin {
    @Unique private static final ThreadingDetector UNBURDEN_MARKER = new ThreadingDetector("PalettedContainer");
    @Unique private final PaletteGuard unburden$guard = new PaletteGuard();

    @Redirect(method = "<init>*", at = @At(value = "NEW", target = "net/minecraft/util/ThreadingDetector"))
    private ThreadingDetector unburden$marker(String name) {
        return UNBURDEN_MARKER;
    }

    @Redirect(method = "acquire", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/ThreadingDetector;checkAndLock()V"))
    private void unburden$enter(ThreadingDetector detector) {
        if (detector == UNBURDEN_MARKER) unburden$guard.enter();
        else detector.checkAndLock();
    }

    @Redirect(method = "release", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/ThreadingDetector;checkAndUnlock()V"))
    private void unburden$exit(ThreadingDetector detector) {
        if (detector == UNBURDEN_MARKER)
            unburden$guard.exit(thread -> ThreadingDetector.makeThreadingException("PalettedContainer", thread));
        else detector.checkAndUnlock();
    }
}
