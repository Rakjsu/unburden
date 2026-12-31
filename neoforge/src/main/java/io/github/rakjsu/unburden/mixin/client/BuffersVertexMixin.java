package io.github.rakjsu.unburden.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import io.github.rakjsu.unburden.SectionBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VertexBuffer.class)
abstract class BuffersVertexMixin {
    @Shadow private int vertexBufferId;
    @Shadow private int indexBufferId;
    @Shadow private int arrayObjectId;

    // Zero is reserved by GL. The game's closed sentinel (-1) must stay distinct
    // so a queued upload cannot revive a section after a dimension change.
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glGenBuffers()I"), require = 2)
    private int unburden$deferBuffer(Operation<Integer> original) {
        return (Object) this instanceof SectionBuffer ? 0 : original.call();
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
        target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glGenVertexArrays()I"))
    private int unburden$deferArray(Operation<Integer> original) {
        return (Object) this instanceof SectionBuffer ? 0 : original.call();
    }

    @Inject(method = "bind", at = @At("HEAD"))
    private void unburden$firstBind(CallbackInfo ci) {
        if (arrayObjectId != 0 || !((Object) this instanceof SectionBuffer)) return;
        RenderSystem.assertOnRenderThread();
        vertexBufferId = GlStateManager._glGenBuffers();
        indexBufferId = GlStateManager._glGenBuffers();
        arrayObjectId = GlStateManager._glGenVertexArrays();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void unburden$discardUnused(CallbackInfo ci) {
        if (arrayObjectId == 0 && (Object) this instanceof SectionBuffer) {
            vertexBufferId = indexBufferId = arrayObjectId = -1;
        }
    }
}
