package io.github.rakjsu.unburden.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.VanillaInventoryCodeHooks;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = VanillaInventoryCodeHooks.class, remap = false)
abstract class HopperOutputMixin {
    // Only the hopper push path. Other handlers may accept items even when their visible slots look full.
    @WrapOperation(method = "lambda$insertHook$2", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/items/VanillaInventoryCodeHooks;isFull(Lnet/neoforged/neoforge/items/IItemHandler;)Z"))
    private static boolean unburden$full(IItemHandler handler, Operation<Boolean> original,
            @Local(argsOnly = true) HopperBlockEntity hopper) {
        if (hopper.getClass() != HopperBlockEntity.class || handler.getClass() != InvWrapper.class)
            return original.call(handler);
        var container = ((InvWrapper) handler).getInv();
        if (container == null || (container.getClass() != BarrelBlockEntity.class
                && container.getClass() != ChestBlockEntity.class && container.getClass() != HopperBlockEntity.class))
            return original.call(handler);

        // Match the rejection threshold of InvWrapper.insertItem, including per-stack components.
        // Check live stacks on every attempt, even after changes without a container notification.
        for (int i = 0, size = container.getContainerSize(); i < size; i++) {
            var stack = container.getItem(i);
            if (stack.isEmpty() || stack.getCount() < Math.min(stack.getMaxStackSize(), handler.getSlotLimit(i)))
                return false;
        }
        return true;
    }
}
