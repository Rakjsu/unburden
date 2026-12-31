package io.github.rakjsu.unburden;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

@Mod("unburden")
public final class Unburden {
    public Unburden() {
        NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, e -> { RecipeIndex.forget(); Heat.forget(); });
    }
}
