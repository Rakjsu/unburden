package io.github.rakjsu.unburden.mixin.client;

import io.github.rakjsu.unburden.TintVersion;
import io.github.rakjsu.unburden.core.ColourWindow;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A block's color is the average of its neighbors, and side-by-side blocks have almost the same neighbors: each one is computed only once. */
@Mixin(ClientLevel.class)
abstract class ClientLevelTintMixin {
    @Unique private static final ThreadLocal<Map<ColorResolver, ColourWindow>> UNBURDEN_WINDOWS = ThreadLocal.withInitial(IdentityHashMap::new);

    @Inject(method = "calculateBlockTint", at = @At("HEAD"), cancellable = true)
    private void unburden$shareNeighbours(BlockPos pos, ColorResolver resolver, CallbackInfoReturnable<Integer> ci) {
        int radius = Minecraft.getInstance().options.biomeBlendRadius().get();
        if (radius == 0) return;
        ClientLevel level = (ClientLevel) (Object) this;
        Map<ColorResolver, ColourWindow> windows = UNBURDEN_WINDOWS.get();
        ColourWindow w = windows.get(resolver);
        if (w == null) {
            if (windows.size() >= 8) windows.clear();      // whoever creates one resolver per call must not fill up memory
            windows.put(resolver, w = new ColourWindow());
        }
        w.at(TintVersion.now());
        int r = 0, g = 0, b = 0, y = pos.getY();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int z = pos.getZ() - radius; z <= pos.getZ() + radius; z++)
            for (int x = pos.getX() - radius; x <= pos.getX() + radius; x++) {
                int slot = ColourWindow.slot(x, y, z);
                long place = ColourWindow.place(x, y, z);
                int c;
                if (w.has(slot, place)) c = w.get(slot);
                else w.put(slot, place, c = resolver.getColor(level.getBiome(at.set(x, y, z)).value(), x, z));
                r += c >> 16 & 255;
                g += c >> 8 & 255;
                b += c & 255;
            }
        int n = (radius * 2 + 1) * (radius * 2 + 1);
        ci.setReturnValue((r / n & 255) << 16 | (g / n & 255) << 8 | b / n & 255);
    }
}
