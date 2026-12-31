package io.github.rakjsu.unburden.mixin.client;

import com.mojang.blaze3d.vertex.VertexBuffer;
import io.github.rakjsu.unburden.SectionBuffer;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SectionRenderDispatcher.RenderSection.class)
abstract class BuffersSectionMixin {
    @ModifyArg(method = "<init>", index = 1, require = 0, at = @At(value = "INVOKE",
        target = "Ljava/util/stream/Collectors;toMap(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/stream/Collector;"))
    private Function<RenderType, VertexBuffer> unburden$sectionLayer(Function<RenderType, VertexBuffer> factory) {
        return layer -> new SectionBuffer();
    }
}
