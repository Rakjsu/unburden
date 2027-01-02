package io.github.rakjsu.unburden;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** One improvement, with its line in the file. Read before the game loads, so a change only counts after restarting. */
public enum Part {
    RECIPES("recipes", "RecipeManagerMixin", "fastsuite"),
    STRUCTURES("structures", "Jigsaw", "structure_layout_optimizer"),
    BUFFERS("buffers", "client.Buffers", "sodium", "embeddium"),
    RELIGHT("relight", "client.RelightMixin"),
    SKY("sky", "client.Sky"),
    HIDDEN("hidden", "client.Veil", "entityculling"),
    STATES("states", "StateHolderMixin", "ferritecore"),
    SHAPES("shapes", "BlockStateCacheMixin", "ferritecore"),
    FACELISTS("facelists", "client.FaceListsMixin"),
    MIPMAPS("mipmaps", "client.MipmapsMixin"),
    STARTUP("startup", "client.StartupFontMixin"),
    MODELS("models", "client.Model", "ferritecore"),
    ITEMS("items", "ItemComponentsMixin", "ferritecore"),
    EXPERIENCE("experience", "ExperienceOrbMixin", "clumps"),
    FOOTING("footing", "FootingMixin"),
    VILLAGE("village", "Village"),
    HEAT("heat", "HeatMixin"),
    ROUTEPOS("routepos", "RoutePosMixin"),
    ROUTES("routes", "RouteTypeMixin"),
    PERCEPTION("perception", "PerceptionMixin"),
    SITES("sites", "SecondarySitesMixin"),
    WIRE("wire", "WireStrengthMixin"),
    HOPPERS("hoppers", "HopperOutputMixin"),
    POIREAD("poiread", "mixin.PoiRead"),
    AUTOSAVE("autosave", "mixin.Autosave"),
    WINDOW("window", "ChunkWindowMixin"),
    INFLATE("inflate", null),
    IOREAD("ioread", "IoReadMixin"),
    ASSEMBLY("assembly", "mixin.Assembly"),
    NBTREAD("nbtread", "NbtReadMixin"),
    REBUILD("rebuild", "RebuildMixin"),
    BIOMELOAD("biomeload", "BiomeLoadMixin"),
    DEFLATE("deflate", "DeflateMixin"),
    SECTORS("sectors", "mixin.Sector"),
    DRAIN("drain", "DrainMixin"),
    ASYNC("async", "AsyncSorterMixin"),
    TICKS("ticks", "TickScheduleMixin"),
    PACKING("packing", "PackingMixin"),
    GUARDS("guards", "PaletteGuardMixin", "lithium", "c2me", "moonrise"),
    PARTIAL("partial", "mixin.Partial"),
    TASKS("tasks", "TaskQueueMixin"),
    RESIDENT("resident", "Resident"),
    LIGHTSTORE("lightstore", "LightStore"),
    SCRATCH("scratch", "DensityScratchMixin"),
    RULES("rules", "mixin.Rule"),
    SURFACE("surface", "SurfaceBiomeMixin", "modernfix"),
    TUNNELS("tunnels", "TunnelRandomMixin"),
    AQUIFERS("aquifers", "AquiferMixin"),
    NOISE("noise", "Noise"),
    REGION("region", "RegionCenterMixin"),
    PACING("pacing", "SavePacingMixin"),
    HEIGHTS("heights", "ChunkHeightsMixin"),
    PALETTES("palettes", "ChunkPaletteMixin"),
    SWEEP("sweep", "BlockSweepMixin"),
    LOCALITY("locality", "LocalSectionMixin"),
    NEARBY("nearby", "Nearby"),
    COLLISIONS("collisions", "CollisionsMixin"),
    NOTICES("notices", "Notice"),
    UNLOADS("unloads", "UnloadsMixin", "c2me", "moonrise"),
    LAYERS("layers", "LayersMixin"),
    ISLANDS("islands", "IslandsMixin", "c2me"),
    BIOMES("biomes", "BiomeManagerMixin"),
    TINT("tint", "Tint"),
    AMBIENCE("ambience", "ClientLevelAmbientMixin");

    private static final Logger LOG = LoggerFactory.getLogger("Unburden");
    private static final String FILE = "unburden.properties";
    private static final Set<Part> OFF = EnumSet.noneOf(Part.class);

    public final String key;
    private final String mixins;
    private final List<String> rivals;

    Part(String key, String mixins, String... rivals) {
        this.key = key;
        this.mixins = mixins;
        this.rivals = List.of(rivals);
    }

    /** The id of an installed mod that already does this, or null. Then ours stays out. */
    public String rival() { return rivals.stream().filter(id -> LoadingModList.get().getModFileById(id) != null).findFirst().orElse(null); }

    /** What the file asks for, even if another mod does the job. */
    public boolean wanted() { return !OFF.contains(this); }

    /** Reads the file again: it may have been saved since the game started. */
    public static boolean savedOn(Part p) { return !"false".equalsIgnoreCase(read().getProperty(p.key, "true").trim()); }

    static boolean allows(String mixin) {
        for (Part p : values()) if (p.mixins != null && mixin.contains(p.mixins)) return p.wanted() && p.rival() == null;
        return true;
    }

    private static Path file() { return FMLPaths.CONFIGDIR.get().resolve(FILE); }

    private static Properties read() {
        Properties saved = new Properties();
        try (Reader in = Files.newBufferedReader(file())) {
            saved.load(in);
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("Could not read {}: everything stays on", FILE, e);
        }
        return saved;
    }

    static void load() {
        if (!Files.exists(file())) save(List.of());
        Properties saved = read();
        for (Part p : values()) {
            if ("false".equalsIgnoreCase(saved.getProperty(p.key, "true").trim())) OFF.add(p);
            String rival = p.rival();
            LOG.info("{}: {}", p.key, !p.wanted() ? "off" : rival == null ? "on" : "off, " + rival + " already does it");
        }
    }

    /** Writes the file with these parts off. The running game does not change. */
    public static boolean save(Collection<Part> off) {
        StringBuilder text = new StringBuilder("# true = on, false = off. Takes effect after restarting the game.\n");
        for (Part p : values()) text.append(p.key).append('=').append(!off.contains(p)).append('\n');
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), text);
            return true;
        } catch (IOException e) {
            LOG.warn("Could not write {}", FILE, e);
            return false;
        }
    }
}
