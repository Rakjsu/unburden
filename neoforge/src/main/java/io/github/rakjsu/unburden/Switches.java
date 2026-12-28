package io.github.rakjsu.unburden;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Turns each improvement on and off before the game loads. If another mod already does the same, ours stays out. */
public final class Switches implements IMixinConfigPlugin {
    private static final Logger LOG = LoggerFactory.getLogger("Unburden");
    private static final String FILE = "unburden.properties";

    private enum Part {
        RECIPES("recipes", "RecipeManagerMixin", List.of("fastsuite")),
        EXPERIENCE("experience", "ExperienceOrbMixin", List.of("clumps")),
        BIOMES("biomes", "BiomeManagerMixin", List.of()),
        TINT("tint", "Tint", List.of()),
        STRUCTURES("structures", "Jigsaw", List.of("structure_layout_optimizer")),
        AMBIENCE("ambience", "ClientLevelAmbientMixin", List.of()),
        STATES("states", "StateHolderMixin", List.of("ferritecore")),
        HIDDEN("hidden", "client.Veil", List.of("entityculling")),
        SHAPES("shapes", "BlockStateCacheMixin", List.of("ferritecore")),
        MODELS("models", "client.Model", List.of("ferritecore")),
        ITEMS("items", "ItemComponentsMixin", List.of("ferritecore"));

        final String key, mixins;
        final List<String> rivals;

        Part(String key, String mixins, List<String> rivals) {
            this.key = key;
            this.mixins = mixins;
            this.rivals = rivals;
        }
    }

    private final Map<Part, Boolean> on = new LinkedHashMap<>();

    @Override
    public void onLoad(String mixinPackage) {
        Path file = FMLPaths.CONFIGDIR.get().resolve(FILE);
        Properties saved = new Properties();
        if (Files.exists(file)) {
            try (Reader in = Files.newBufferedReader(file)) {
                saved.load(in);
            } catch (IOException | IllegalArgumentException e) {
                LOG.warn("Could not read {}: everything stays on", FILE, e);
            }
        } else {
            StringBuilder text = new StringBuilder("# true = on, false = off. Takes effect after restarting the game.\n");
            for (Part p : Part.values()) text.append(p.key).append("=true\n");
            try {
                Files.createDirectories(file.getParent());
                Files.writeString(file, text);
            } catch (IOException e) {
                LOG.warn("Could not write {}", FILE, e);
            }
        }
        for (Part p : Part.values()) {
            boolean wanted = !"false".equalsIgnoreCase(saved.getProperty(p.key, "true").trim());
            String rival = p.rivals.stream().filter(id -> LoadingModList.get().getModFileById(id) != null).findFirst().orElse(null);
            on.put(p, wanted && rival == null);
            LOG.info("{}: {}", p.key, !wanted ? "off" : rival == null ? "on" : "off, " + rival + " already does it");
        }
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        for (Map.Entry<Part, Boolean> e : on.entrySet()) if (mixin.contains(e.getKey().mixins)) return e.getValue();
        return true;
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
