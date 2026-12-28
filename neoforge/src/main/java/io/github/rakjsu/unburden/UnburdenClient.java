package io.github.rakjsu.unburden;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = "unburden", dist = Dist.CLIENT)
public final class UnburdenClient {
    public UnburdenClient(IEventBus bus, ModContainer me) {
        bus.addListener(ModelEvent.BakingCompleted.class, e -> QuadPool.done());
        me.registerExtensionPoint(IConfigScreenFactory.class, (mod, back) -> new PartsScreen(back));
    }
}
