package io.github.rakjsu.unburden.mixin;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import io.github.rakjsu.unburden.GridMaker;
import io.github.rakjsu.unburden.core.StateGrid;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Collection;
import java.util.Map;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Each block state kept its own values and a table with all its neighbors; in a modpack that's hundreds of thousands. Here the block has a single grid,
 * and the block state keeps its position in it. These are redirects, not injections, because reading a value happens millions of times per second.
 */
@Mixin(StateHolder.class)
abstract class StateHolderMixin<O, S> {
    @Shadow @Final @Mutable private Reference2ObjectArrayMap<Property<?>, Comparable<?>> values;
    @Shadow private Table<Property<?>, Comparable<?>, S> neighbours;
    @Unique private StateGrid<S> unburden$grid;
    @Unique private int unburden$at;

    @SuppressWarnings("unchecked")
    @Inject(method = "populateNeighbours", at = @At("HEAD"), cancellable = true)
    private void unburden$takePlace(Map<Map<Property<?>, Comparable<?>>, S> all, CallbackInfo ci) {
        if (unburden$grid != null) throw new IllegalStateException();
        StateGrid<S> grid = (StateGrid<S>) GridMaker.grid(all);
        int at = GridMaker.next(all);
        if (grid == null || neighbours != null) return;
        at = grid.find(this, at);
        if (at < 0) return;
        unburden$at = at;
        unburden$grid = grid;
        neighbours = ImmutableTable.of();
        values = null;
        ci.cancel();
    }

    @Redirect(method = {"getValue", "getOptionalValue", "setValue", "trySetValue"},
        at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Reference2ObjectArrayMap;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object unburden$value(Reference2ObjectArrayMap<?, ?> own, Object property) {
        return unburden$grid != null ? unburden$grid.value(unburden$at, property) : own.get(property);
    }

    @Redirect(method = {"setValue", "trySetValue"}, at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Table;get(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object unburden$neighbour(Table<?, ?, ?> own, Object property, Object value) {
        return unburden$grid != null ? unburden$grid.with(unburden$at, property, value) : own.get(property, value);
    }

    @Redirect(method = "hasProperty", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Reference2ObjectArrayMap;containsKey(Ljava/lang/Object;)Z"))
    private boolean unburden$has(Reference2ObjectArrayMap<?, ?> own, Object property) {
        return unburden$grid != null ? unburden$grid.has(property) : own.containsKey(property);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "getProperties", at = @At("HEAD"), cancellable = true)
    private void unburden$properties(CallbackInfoReturnable<Collection<Property<?>>> ci) {
        if (unburden$grid != null) ci.setReturnValue((Collection) unburden$grid.keys());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "getValues", at = @At("HEAD"), cancellable = true)
    private void unburden$values(CallbackInfoReturnable<Map<Property<?>, Comparable<?>>> ci) {
        if (unburden$grid != null) ci.setReturnValue((Map) unburden$grid.row(unburden$at));
    }
}
