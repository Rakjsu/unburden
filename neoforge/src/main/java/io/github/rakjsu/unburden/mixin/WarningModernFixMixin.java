package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** ModernFix up to 5.28. It warns that memory use will be very high without FerriteCore, which is not so when Unburden does that job. Only added then: see Switches. */
@Pseudo
@Mixin(targets = "org.embeddedt.modernfix.neoforge.init.ModernFixForge", remap = false)
abstract class WarningModernFixMixin {
    @WrapOperation(method = "/^lambda\\$commonSetup\\$\\d+$/", at = @At(value = "INVOKE", target = "Lnet/neoforged/fml/ModList;isLoaded(Ljava/lang/String;)Z"), require = 0)
    private static boolean unburden$covered(ModList mods, String id, Operation<Boolean> loaded) { return id.equals("ferritecore") || loaded.call(mods, id); }
}
