package io.github.rakjsu.unburden.mixin;

import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Two pieces that don't face each other never connect: no need to read the rest. If they get past this, the game decides. */
@Mixin(JigsawBlock.class)
abstract class JigsawFitMixin {
    @Inject(method = "canAttach", at = @At("HEAD"), cancellable = true)
    private static void unburden$faceFirst(StructureTemplate.StructureBlockInfo a, StructureTemplate.StructureBlockInfo b, CallbackInfoReturnable<Boolean> ci) {
        if (JigsawBlock.getFrontFacing(a.state()) != JigsawBlock.getFrontFacing(b.state()).getOpposite()
            || !a.nbt().getString("target").equals(b.nbt().getString("name"))) ci.setReturnValue(false);
    }
}
