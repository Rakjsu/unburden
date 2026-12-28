package io.github.rakjsu.unburden;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;

@Mod(value = "unburden", dist = Dist.CLIENT)
public final class UnburdenClient {
    public UnburdenClient(IEventBus bus) { bus.addListener(ModelEvent.BakingCompleted.class, e -> QuadPool.done()); }
}
