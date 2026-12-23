package ykkxz.procenciarz.game;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ykkxz.procenciarz.core.Block;
import ykkxz.procenciarz.core.Hud;
import ykkxz.procenciarz.core.Item;
import ykkxz.procenciarz.core.Line;
import ykkxz.procenciarz.core.Percents;
import ykkxz.procenciarz.core.Place;
import ykkxz.procenciarz.core.Settings;

public final class Procenciarz {
    private static final Logger LOG = LoggerFactory.getLogger("Procenciarz");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("procenciarz.properties");
    private static final HudView VIEW = new HudView("napis");
    private static final double FADE_MILLIS = 130;

    static final Settings SETTINGS = Settings.load(FILE);

    private static List<Line> lines = List.of();
    private static boolean visible;
    private static long seenAt, frameAt;
    private static double shown;

    private Procenciarz() {}

    public static void tick(Minecraft mc) {
        while (Keys.OPEN.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new SettingsScreen(null));
        }
        long now = System.currentTimeMillis();
        if (mc.level == null || mc.player == null || !SETTINGS.enabled.on) {
            visible = false;
            return;
        }
        Player target = Aim.find(mc, SETTINGS.range.get(), SETTINGS.easyAim.on);
        if (target == null) {
            visible &= now - seenAt < SETTINGS.hold.get() * 100L;
            return;
        }
        List<Line> found = describe(target, mc.player);
        visible = !found.isEmpty();
        if (!visible) return;
        lines = found;
        seenAt = now;
    }

    /** Co ma byc napisane o tym graczu. Pusta lista: nic. */
    static List<Line> describe(Player target, Player me) {
        Item main = item(target.getMainHandItem()), off = SETTINGS.offhand.on ? item(target.getOffhandItem()) : null;
        if (main != null && !Hud.strongEnough(main, SETTINGS)) main = null;
        if (off != null && !Hud.strongEnough(off, SETTINGS)) off = null;
        return Hud.build(target.getScoreboardName(), main, off, SETTINGS.compare.on ? best(me) : null, SETTINGS);
    }

    private static Item item(ItemStack stack) {
        return stack.isEmpty() || SETTINGS.onlySwords.on && !stack.is(ItemTags.SWORDS) ? null : Lore.read(stack);
    }

    /** Przedmiot z procentami trzymany w rece, a jesli go nie ma, to najmocniejszy z paska. */
    private static Item best(Player me) {
        Item held = Lore.read(me.getMainHandItem()), best = null;
        if (!Percents.damage(held.lore()).isEmpty()) return held;
        double most = -1;
        for (int slot = 0; slot < 9; slot++) {
            Item item = Lore.read(me.getInventory().getItem(slot));
            double percent = Percents.strongest(Percents.damage(item.lore())).orElse(-1);
            if (percent <= most) continue;
            most = percent;
            best = item;
        }
        return best;
    }

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        double passed = now - frameAt;
        frameAt = now;
        if (mc.screen != null || mc.options.hideGui || lines.isEmpty()) {
            shown = 0;
            return;
        }
        double step = SETTINGS.smooth.on ? passed / FADE_MILLIS : 1;
        shown = Math.clamp(shown + (visible ? step : -step), 0, 1);
        if (shown == 0) return;
        int width = mc.getWindow().getWidth(), height = mc.getWindow().getHeight();
        Block block = VIEW.layout(lines, SETTINGS, HudView.letterSize(SETTINGS));
        int left = Place.left(SETTINGS, width, block.width), top = Place.top(SETTINGS, height, block.height);
        int slide = (int) Math.round((1 - shown) * (1 - shown) * height / 150);
        Gfx.push(g, 0, 0, (float) (1 / mc.getWindow().getGuiScale()));
        // Nad paskiem, czatem i tablica wynikow.
        Gfx.above(g, 3000);
        VIEW.draw(g, SETTINGS, left, top + slide, (float) shown * SETTINGS.opacity.get() / 100);
        Gfx.pop(g);
    }

    static void saveSettings() {
        try {
            SETTINGS.save(FILE);
        } catch (IOException e) {
            LOG.warn("Nie udalo sie zapisac ustawien", e);
        }
    }
}
