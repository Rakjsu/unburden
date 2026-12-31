package io.github.rakjsu.unburden.mixin;

import com.google.common.base.Supplier;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A surface context evaluates one position at a time. Keep its lookup lazy and local. */
@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$Context")
abstract class SurfaceBiomeMixin {
    @Shadow @Final private Function<BlockPos, Holder<Biome>> biomeGetter;
    @Shadow @Final BlockPos.MutableBlockPos pos;
    @Unique private final Supplier<Holder<Biome>> unburden$lookup = this::unburden$read;
    @Unique private Holder<Biome> unburden$current;
    @Unique private int unburden$x, unburden$y, unburden$z;

    @Unique private Holder<Biome> unburden$read() {
        if (unburden$current == null) {
            unburden$current = biomeGetter.apply(pos.set(unburden$x, unburden$y, unburden$z));
        }
        return unburden$current;
    }

    @Redirect(method = "updateY", at = @At(value = "INVOKE",
        target = "Lcom/google/common/base/Suppliers;memoize(Lcom/google/common/base/Supplier;)Lcom/google/common/base/Supplier;"))
    private Supplier<Holder<Biome>> unburden$reuse(Supplier<Holder<Biome>> unused, int above, int below,
            int water, int x, int y, int z) {
        unburden$current = null;
        unburden$x = x;
        unburden$y = y;
        unburden$z = z;
        return unburden$lookup;
    }
}
