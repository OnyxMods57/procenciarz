package ykkxz.procenciarz.game;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Znajduje gracza, na ktorego wskazuje celownik. */
final class Aim {
    /** Gracz trafiony dokladnie zawsze wygrywa z trafionym obok. */
    private static final double BESIDE = 1000;

    private record Hit(Player player, Vec3 point, double order) {}

    private Aim() {}

    static Player find(Minecraft mc, double range, boolean easy) {
        Player me = mc.player;
        Vec3 eye = me.getEyePosition(), end = eye.add(me.getViewVector(1f).scale(range));
        List<Hit> hits = mc.level.players().stream().filter(p -> p != me && p.isAlive() && !p.isSpectator() && !p.isInvisibleTo(me))
            .map(p -> hit(p, eye, end, easy)).filter(Objects::nonNull).sorted(Comparator.comparingDouble(Hit::order)).toList();
        for (Hit hit : hits) {
            if (mc.level.clip(new ClipContext(eye, hit.point(), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, me)).getType() == HitResult.Type.MISS) return hit.player();
        }
        return null;
    }

    private static Hit hit(Player player, Vec3 eye, Vec3 end, boolean easy) {
        AABB box = player.getBoundingBox();
        if (box.contains(eye)) return new Hit(player, eye, 0);
        Vec3 point = box.clip(eye, end).orElse(null);
        if (point != null) return new Hit(player, point, point.distanceTo(eye));
        if (!easy) return null;
        // Z daleka gracz jest maly, wiec margines rosnie z odlegloscia.
        AABB wide = box.inflate(0.2 + 0.025 * player.position().distanceTo(eye));
        if (wide.contains(eye)) return null;
        point = wide.clip(eye, end).orElse(null);
        return point == null ? null : new Hit(player, point, BESIDE + point.distanceTo(eye));
    }
}
