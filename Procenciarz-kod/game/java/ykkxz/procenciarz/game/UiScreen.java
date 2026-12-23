package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import ykkxz.procenciarz.core.Backdrop;
import ykkxz.procenciarz.game.Atlas.Type;

/**
 * Okno rysowane we wlasnych jednostkach i skalowane o calkowita liczbe pikseli,
 * wiec wyglada tak samo przy kazdym ustawieniu GUI Scale.
 */
abstract class UiScreen extends InputScreen {
    static final int LABEL = 0xFFFFFFFF, SECOND = 0xFFA6A9B2;
    static final int GREEN = 0xFF30D158, BLUE = 0xFF0A84FF, ORANGE = 0xFFFF9F0A, PURPLE = 0xFFBF5AF2;

    record Hit(String key, float x, float y, float w, float h, Runnable action) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private static final ResourceLocation STONE = ResourceLocation.fromNamespaceAndPath("procenciarz", "tlo");
    private static Object painted;

    private final Screen parent;
    private final Backdrop.Shape shape;
    private final Map<String, Float> motion = new HashMap<>();
    private final long openedAt = System.currentTimeMillis();
    private long lastFrame = openedAt;
    private float frameSeconds;
    private String dragged;
    final List<Hit> hits = new ArrayList<>();
    final int w, h;
    int scale = 1, originX, originY;
    double mx, my;
    Ui ui;

    UiScreen(String name, Backdrop.Shape shape, Screen parent) {
        super(Component.literal(name));
        this.shape = shape;
        this.w = (int) shape.w();
        this.h = (int) shape.h();
        this.parent = parent;
    }

    abstract void content(GuiGraphics g);

    /** Postac na scenie, jeszcze pod ustawieniami. Rysuje sie w ukladzie gry, a nie okna. */
    void figure(GuiGraphics g, int mouseX, int mouseY) {}

    abstract void save();

    /** Rysowane pod oknem, w pikselach ekranu. */
    void behind(GuiGraphics g, int width, int height) {}

    int top(int screen) {
        return (screen - h * scale) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        save();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // W grze bez rozmycia, w menu zwykle tlo.
        if (minecraft.level == null) super.renderBackground(g, mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Gfx.background(this, g, mouseX, mouseY, delta);
        Window window = minecraft.getWindow();
        int sw = window.getWidth(), sh = window.getHeight();
        layout(sw, sh);
        double gui = window.getGuiScale();
        mx = (mouseX * gui - originX) / scale;
        my = (mouseY * gui - originY) / scale;
        hits.clear();
        long now = System.currentTimeMillis();
        frameSeconds = Math.clamp((now - lastFrame) / 1000f, 0f, 0.1f);
        lastFrame = now;
        if (dragged != null && !minecraft.mouseHandler.isLeftPressed()) {
            dragged = null;
            save();
        }

        Gfx.push(g, 0, 0, (float) (1 / gui));
        behind(g, sw, sh);
        Gfx.pop(g);
        // Okno lekko rosnie i nabiera krycia.
        float open = ease((now - openedAt) / 190f), size = 0.96f + 0.04f * open;
        ui = new Ui(g, scale);
        ui.alpha = open;
        float left = originX + w * scale * (1 - size) / 2, top = originY + h * scale * (1 - size) / 2;
        Gfx.push(g, (float) (left / gui), (float) (top / gui), (float) (size / gui));
        Gfx.above(g, 10);
        ui.shadow(w, h, 8, 0xA0000000);
        stone(g, open);
        Gfx.pop(g);
        // Postac nie umie sie skalowac z oknem, wiec czeka, az stanie ono na miejscu.
        if (now - openedAt > 120) figure(g, mouseX, mouseY);
        Gfx.push(g, (float) (left / gui), (float) (top / gui), (float) (size / gui));
        Gfx.above(g, 200);
        content(g);
        Gfx.pop(g);
    }

    private void layout(int sw, int sh) {
        scale = Math.clamp((int) Math.min(sw * 0.67 / 420, sh * 0.72 / 240), 1, Atlas.MAX_SCALE);
        // Na malym ekranie skala 1 bylaby nieczytelna.
        if (scale == 1 && w * 2 <= sw && h * 2 <= sh) scale = 2;
        originX = (sw - w * scale) / 2;
        originY = top(sh);
    }

    private void stone(GuiGraphics g, float open) {
        int width = w * scale, height = h * scale;
        Object wanted = List.of(shape, scale);
        if (!wanted.equals(painted)) {
            int[] pixels = Backdrop.paint(shape, scale);
            NativeImage image = new NativeImage(width, height, false);
            for (int i = 0; i < pixels.length; i++) Gfx.pixel(image, i % width, i / width, pixels[i]);
            minecraft.getTextureManager().register(STONE, Textures.create("tlo", image));
            painted = wanted;
        }
        Gfx.image(g, STONE, 0, 0, width, height, 0, 0, width, height, width, height, Math.round(open * 255) << 24 | 0xFFFFFF);
    }

    /** Kladzie kamien z powrotem na postac, coraz mocniej ku dolowi, zeby nogi w nim znikaly. */
    final void melt(GuiGraphics g, int left, int right, int from, int to) {
        for (int y = from; y < to; y++) {
            int cover = Math.round(255 * ui.alpha * (y + 1 - from) / (to - from));
            Gfx.image(g, STONE, left * scale, y * scale, (right - left) * scale, scale, left * scale, y * scale, (right - left) * scale, scale, w * scale, h * scale, cover << 24 | 0xFFFFFF);
        }
    }

    final void lights() {
        boolean over = hit("zamknij", 5, 4, 38, 14, this::onClose);
        ui.round(8, 8, 7, 7, 3.5f, 0xFFFF5F57);
        ui.round(19, 8, 7, 7, 3.5f, 0xFFFEBC2E);
        ui.round(30, 8, 7, 7, 3.5f, 0xFF28C840);
        if (over) ui.icon("close", 11.5f, 11.5f, 0xB0000000);
    }

    /** Dodaje klikalne pole i mowi, czy kursor jest nad nim. */
    final boolean hit(String key, float x, float y, float w, float h, Runnable action) {
        Hit hit = new Hit(key, x, y, w, h, action);
        hits.add(hit);
        return dragged == null && hit.contains(mx, my);
    }

    /** Jak hit, ale zwraca plynne podswietlenie 0..1. */
    final float glow(String key, float x, float y, float w, float h, Runnable action) {
        return move("nad " + key, hit(key, x, y, w, h, action) ? 1 : 0);
    }

    /** Kafelek z przedmiotem i przelacznikiem. */
    final void tile(ItemStack item, String label, float x, float y, float w, float h, boolean on, Runnable flip) {
        float lit = glow(label, x, y, w, h, flip), at = move(label, on ? 1 : 0), middle = y + h / 2;
        ui.card(x, y, w, h, lit + at * 0.6f);
        ui.item(item, x + 7, middle - 8, 1);
        // Wylaczony przedmiot jest przygaszony.
        if (at < 1) ui.over(() -> ui.round(x + 6, middle - 9, 18, 18, 4, Math.round((1 - at) * 150) << 24 | 0x1C1D21));
        ui.text(Type.TEXT, label, x + 29, middle, mix(0xFFC4C6CE, LABEL, at));
        toggle(x + w - 29, middle - 6.5f, at);
    }

    /** Sam wyglad przelacznika, at to polozenie galki 0..1. */
    final void toggle(float x, float y, float at) {
        ui.round(x, y, 22, 13, 6.5f, mix(0xFF45474E, GREEN, at));
        ui.icon("knob11", x + 6.5f + at * 9, y + 6.5f, LABEL);
    }

    /** Karta z suwakiem. */
    final void slider(String label, String text, float x, float y, float w, float h, int value, int min, int max, IntConsumer set) {
        float from = x + 14, length = w - 28, line = y + h - 11;
        Runnable follow = () -> set.accept(min + (int) Math.round(Math.clamp((mx - from) / length, 0, 1) * (max - min)));
        float lit = glow(label, x + 5, y + h - 21, w - 10, 20, () -> {
            dragged = label;
            follow.run();
        });
        boolean held = label.equals(dragged);
        if (held) follow.run();
        float grip = move("chwyt " + label, held ? 1 : 0);
        ui.card(x, y, w, h, grip + lit * 0.5f);
        ui.text(Type.TEXT, label, x + 10, y + 12, LABEL);
        ui.right(Type.STRONG, text, x + w - 10, y + 12, mix(SECOND, LABEL, Math.max(lit, grip)));
        float at = (float) (value - min) / (max - min) * length;
        ui.round(from - 4, line - 1.5f, length + 8, 3, 1.5f, 0x30FFFFFF);
        ui.round(from - 4, line - 1.5f, at + 4, 3, 1.5f, BLUE);
        ui.icon("knob13", from + at, line, LABEL);
    }

    /** Przelacznik z kilkoma polami i przesuwanym tlem. */
    final void segments(String key, float x, float y, float w, float h, int selected, IntConsumer pick, String... names) {
        float part = (w - 3) / names.length, at = move(key, selected);
        ui.round(x, y, w, h, 5, 0x50000000);
        ui.outline(x, y, w, h, 5, 0x12FFFFFF);
        ui.round(x + 1.5f + at * part, y + 1.5f, part, h - 3, 4, 0xFF585B64);
        ui.outline(x + 1.5f + at * part, y + 1.5f, part, h - 3, 4, 0x20FFFFFF);
        for (int i = 0; i < names.length; i++) {
            int index = i;
            float left = x + 1.5f + i * part, lit = glow(names[i], left, y, part, h, () -> pick.accept(index));
            float near = Math.max(lit, 1 - Math.min(1, Math.abs(at - i)));
            ui.centered(Type.SMALL, names[i], left + part / 2, y + h / 2, mix(0xFFB4B7C0, LABEL, near));
        }
    }

    final void button(String text, float x, float y, float w, float h, int fill, int color, Runnable action) {
        float lit = glow(text, x, y, w, h, action);
        ui.round(x, y, w, h, 5, mix(fill, 0xFFFFFFFF, lit * 0.12f));
        ui.outline(x, y, w, h, 5, Ui.white(0.10f + 0.08f * lit));
        ui.centered(Type.SMALL, text, x + w / 2, y + h / 2, color);
    }

    final boolean held(String key) {
        return key.equals(dragged);
    }

    final void hold(String key) {
        dragged = key;
    }

    /** Plynne dojscie do celu. Pierwsze wywolanie ustawia wartosc od razu. */
    final float move(String key, float target) {
        float value = motion.getOrDefault(key, target);
        value += (target - value) * (1 - (float) Math.exp(-frameSeconds * 18));
        if (Math.abs(target - value) < 0.005f) value = target;
        motion.put(key, value);
        return value;
    }

    /** Szybki start i miekkie zatrzymanie. */
    static float ease(float t) {
        t = 1 - Math.clamp(t, 0f, 1f);
        return 1 - t * t * t;
    }

    static int mix(int from, int to, float t) {
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 255, b = to >>> shift & 255;
            color |= Math.round(a + (b - a) * Math.clamp(t, 0f, 1f)) << shift;
        }
        return color;
    }

    @Override
    boolean click(double x, double y, int button) {
        if (button != 0) return false;
        double gui = minecraft.getWindow().getGuiScale();
        mx = (x * gui - originX) / scale;
        my = (y * gui - originY) / scale;
        for (Hit hit : hits) {
            if (!hit.contains(mx, my)) continue;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
            hit.action().run();
            // Kolejny klik dopiero po narysowaniu nowej klatki.
            hits.clear();
            return true;
        }
        return false;
    }
}
