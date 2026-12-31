package io.github.rakjsu.unburden;

import io.github.rakjsu.unburden.core.Sight;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.slf4j.LoggerFactory;

/**
 * Doesn't draw mobs or special blocks that are behind opaque blocks. Another thread does the looking, with the list of what the game wanted to draw.
 * Only what was recently reported as hidden and seen from almost the same point is left out; if there is any doubt, it gets drawn.
 */
public final class Veil {
    private static final double MOVED = 0.3 * 0.3, BIGGEST = 8;
    private static final long OLD = 250_000_000L;
    /** The rest between two passes: standing still, only something moving or an opened door changes what you see. */
    private static final long STILL = 40_000_000L, WALKING = 12_000_000L;

    /** A finished pass. */
    private record Pass(int number, WeakReference<ClientLevel> level, double x, double y, double z, long when, long done) {}

    private record Asked(Veiled who, double x0, double y0, double z0, double x1, double y1, double z1) {}

    private static final ExecutorService EYES = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "unburden-sight");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY - 1);
        return t;
    });
    private static final Sight SIGHT = new Sight();
    private static final BooleanSupplier SHADOWS = shadows();
    private static volatile Pass last;
    private static volatile boolean looking;
    private static int number;
    private static List<Asked> asked;
    /** Only while the world is being drawn; null when nothing can be left out. */
    private static Pass now;
    private static boolean drawing;
    private static ClientLevel level;

    private Veil() {}

    public static void start(Vec3 eye) {
        level = Minecraft.getInstance().level;
        drawing = level != null;
        long time = System.nanoTime();
        Pass p = last;
        if (!drawing || p != null && !p.level.refersTo(level)) p = null;
        now = p != null && time - p.when < OLD && eye.distanceToSqr(p.x, p.y, p.z) < MOVED ? p : null;
        boolean still = p != null && eye.distanceToSqr(p.x, p.y, p.z) < 1e-4;
        asked = !looking && (p == null || time - p.done > (still ? STILL : WALKING)) ? new ArrayList<>() : null;
    }

    public static void end(Vec3 eye) {
        drawing = false;
        now = null;
        List<Asked> list = asked;
        asked = null;
        ClientLevel in = level;
        level = null;
        if (in == null || list == null || list.isEmpty()) return;
        looking = true;
        int n = ++number;
        EYES.execute(() -> {
            try {
                look(list, in, eye, n);
            } catch (Throwable t) {      // the world may change midway: with no answer, everything gets drawn
                LoggerFactory.getLogger("Unburden").debug("sight pass dropped", t);
            } finally {
                SIGHT.finish();
                looking = false;
            }
        });
    }

    private static void look(List<Asked> list, ClientLevel in, Vec3 eye, int n) {
        long when = System.nanoTime();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        SIGHT.from((x, y, z) -> {
            BlockState s = in.getBlockState(at.set(x, y, z));
            return s.canOcclude() && s.isSolidRender(in, at);
        }, eye.x, eye.y, eye.z);
        for (Asked a : list) a.who.unburden$hiddenIn(SIGHT.hidden(a.x0, a.y0, a.z0, a.x1, a.y1, a.z1) ? n : 0);
        last = new Pass(n, new WeakReference<>(in), eye.x, eye.y, eye.z, when, System.nanoTime());
    }

    public static boolean hides(Entity e) {
        if (!drawing || SHADOWS.getAsBoolean() || !plain(e)) return false;
        AABB b = e.getBoundingBoxForCulling();
        if (b.hasNaN() || b.getSize() == 0) return false;
        return hides((Veiled) e, b.inflate(0.25));
    }

    /** Anything that shows something outside its own body, or through walls, is always drawn. */
    private static boolean plain(Entity e) {
        return !(e.noCulling || e instanceof Player || e.hasCustomName() || e instanceof Guardian || e instanceof EndCrystal || e instanceof FishingHook
            || e.hasIndirectPassenger(Minecraft.getInstance().player) || Minecraft.getInstance().shouldEntityAppearGlowing(e) || e.hasCustomOutlineRendering(Minecraft.getInstance().player)
            || e instanceof Leashable l && l.getLeashHolder() != null);
    }

    public static <E extends BlockEntity> boolean hides(E e, BlockEntityRenderer<E> renderer) {
        if (!drawing || e.getLevel() != level || SHADOWS.getAsBoolean() || renderer.shouldRenderOffScreen(e) || e.hasCustomOutlineRendering(Minecraft.getInstance().player)) return false;
        if (asked == null) return now != null && ((Veiled) e).unburden$hiddenIn() >= now.number;
        return hides((Veiled) e, renderer.getRenderBoundingBox(e));
    }

    private static boolean hides(Veiled who, AABB b) {
        if (!(b.getXsize() <= BIGGEST && b.getYsize() <= BIGGEST && b.getZsize() <= BIGGEST)) return false;
        if (asked != null) asked.add(new Asked(who, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ));
        return now != null && who.unburden$hiddenIn() >= now.number;
    }

    /** With shaders, the world is also drawn from the sun's point of view: there, what's hidden from the eyes still casts a shadow. */
    private static BooleanSupplier shadows() {
        if (ModList.get().isLoaded("iris")) try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object it = api.getMethod("getInstance").invoke(null);
            var ask = java.lang.invoke.MethodHandles.publicLookup().unreflect(api.getMethod("isRenderingShadowPass")).bindTo(it);
            return () -> {
                try {
                    return (boolean) ask.invoke();
                } catch (Throwable t) {
                    return true;      // when unsure, draw
                }
            };
        } catch (ReflectiveOperationException e) {
            LoggerFactory.getLogger("Unburden").warn("Iris changed: hidden things will be drawn", e);
            return () -> true;
        }
        return () -> false;
    }
}
