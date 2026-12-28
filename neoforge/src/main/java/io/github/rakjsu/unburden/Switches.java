package io.github.rakjsu.unburden;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Turns each {@link Part} on or off before the game loads. */
public final class Switches implements IMixinConfigPlugin {
    @Override public void onLoad(String mixinPackage) { Part.load(); }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return Part.allows(mixin); }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    /** Changes to other mods, only when they are installed: otherwise the log fills with warnings about missing classes. */
    @Override
    public List<String> getMixins() {
        List<String> out = new ArrayList<>();
        if (LoadingModList.get().getModFileById("aether") != null) out.addAll(List.of("NoticeAetherMixin", "NoticeAetherTravelMixin"));
        if (LoadingModList.get().getModFileById("fallingtree") != null) out.add("NoticeFallingTreeMixin");
        return out;
    }

    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
