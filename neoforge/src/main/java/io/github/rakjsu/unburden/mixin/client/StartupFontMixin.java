package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.font.GlyphProvider;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.IdentityHashMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.providers.UnihexProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FontManager.class)
abstract class StartupFontMixin {
    @Unique private final IdentityHashMap<GlyphProvider, IntSet> unburden$alphabets = new IdentityHashMap<>();

    // Several fonts can reference the same immutable Unihex data. Each task still builds its own union.
    @WrapOperation(method = "finalizeProviderLoading", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/font/GlyphProvider;getSupportedGlyphs()Lit/unimi/dsi/fastutil/ints/IntSet;"))
    private IntSet unburden$alphabet(GlyphProvider provider, Operation<IntSet> original) {
        if (provider.getClass() != UnihexProvider.class) return original.call(provider);
        synchronized (unburden$alphabets) {
            IntSet keys = unburden$alphabets.get(provider);
            if (keys == null) {
                keys = original.call(provider);
                unburden$alphabets.put(provider, keys);
            }
            return keys;
        }
    }

    @ModifyReturnValue(method = "prepare", at = @At("RETURN"))
    private CompletableFuture<?> unburden$release(CompletableFuture<?> preparation) {
        preparation.whenComplete((result, failure) -> {
            synchronized (unburden$alphabets) {
                unburden$alphabets.clear();
            }
        });
        return preparation;
    }
}
