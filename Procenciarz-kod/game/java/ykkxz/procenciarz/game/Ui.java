package ykkxz.procenciarz.game;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import ykkxz.procenciarz.game.Atlas.Glyph;
import ykkxz.procenciarz.game.Atlas.Sprite;
import ykkxz.procenciarz.game.Atlas.Type;

/** Rysuje w pikselach ekranu, a wspolrzedne przyjmuje w jednostkach okna. Dla tekstu i ikon y to srodek. */
final class Ui {
    private final GuiGraphics g;
    private final int scale;
    private final Atlas atlas;
    /** Krycie wszystkiego, co jest rysowane. */
    float alpha = 1;

    Ui(GuiGraphics g, int scale) {
        this.g = g;
        this.scale = scale;
        this.atlas = Atlas.of(scale);
    }

    /** Prostokat z zaokraglonymi rogami. */
    void round(float x, float y, float w, float h, float radius, int color) {
        int x0 = px(x), y0 = px(y), x1 = px(x + w), y1 = px(y + h);
        Sprite disc = atlas.sprite("disc" + number(radius));
        int a = disc.w() / 2, b = disc.w() - a;
        box(x0, y0 + a, x1, y1 - b, color);
        box(x0 + a, y0, x1 - b, y0 + a, color);
        box(x0 + a, y1 - b, x1 - b, y1, color);
        corners(disc, x0, y0, x1, y1, color);
    }

    void rect(float x, float y, float w, float h, int color) {
        box(px(x), px(y), px(x + w), px(y + h), color);
    }

    /** Cienka obwodka dookola zaokraglonego prostokata. */
    void outline(float x, float y, float w, float h, float radius, int color) {
        int x0 = px(x), y0 = px(y), x1 = px(x + w), y1 = px(y + h), line = Math.max(1, Math.round(scale / 3f));
        Sprite ring = atlas.sprite("ring" + number(radius));
        int a = ring.w() / 2, b = ring.w() - a;
        corners(ring, x0, y0, x1, y1, color);
        box(x0 + a, y0, x1 - b, y0 + line, color);
        box(x0 + a, y1 - line, x1 - b, y1, color);
        box(x0, y0 + a, x0 + line, y1 - b, color);
        box(x1 - line, y0 + a, x1, y1 - b, color);
    }

    /** Polprzezroczysta karta, przez ktora widac kamien. */
    void card(float x, float y, float w, float h, float lit) {
        round(x, y, w, h, 8, white(0.055f + 0.045f * lit));
        outline(x, y, w, h, 8, white(0.07f + 0.05f * lit));
    }

    static int white(float opacity) {
        return Math.round(opacity * 255) << 24 | 0xFFFFFF;
    }

    /** Miekki cien pod oknem, bez srodka, bo okno lekko przeswituje. */
    void shadow(float w, float h, float down, int color) {
        Sprite s = atlas.sprite("shadow");
        int c = s.w() / 2, m = px(20), y = px(down);
        int x0 = -m, y0 = y - m, x1 = px(w) + m, y1 = px(h) + y + m;
        corners(s, x0, y0, x1, y1, color);
        part(s, x0 + c, y0, x1 - x0 - 2 * c, c, c, 0, 1, c, color);
        part(s, x0 + c, y1 - c, x1 - x0 - 2 * c, c, c, c, 1, c, color);
        part(s, x0, y0 + c, c, y1 - y0 - 2 * c, 0, c, c, 1, color);
        part(s, x1 - c, y0 + c, c, y1 - y0 - 2 * c, c, c, c, 1, color);
    }

    void icon(String name, float cx, float cy, int color) {
        Sprite s = atlas.sprite(name);
        part(s, Math.round(cx * scale - s.w() / 2f), Math.round(cy * scale - s.h() / 2f), s.w(), s.h(), 0, 0, s.w(), s.h(), color);
    }

    void text(Type type, String text, float x, float cy, int color) {
        float pen = Math.round(x * scale);
        int base = Math.round(cy * scale + atlas.capHeight(type) / 2f);
        for (int i = 0; i < text.length(); i++) {
            Glyph glyph = atlas.glyph(type, text.charAt(i));
            Sprite s = glyph.image();
            if (s.w() > 0) part(s, Math.round(pen) + glyph.dx(), base + glyph.dy(), s.w(), s.h(), 0, 0, s.w(), s.h(), color);
            pen += glyph.advance();
        }
    }

    void centered(Type type, String text, float cx, float cy, int color) {
        text(type, text, cx - width(type, text) / 2, cy, color);
    }

    void right(Type type, String text, float x, float cy, int color) {
        text(type, text, x - width(type, text), cy, color);
    }

    float width(Type type, String text) {
        float sum = 0;
        for (int i = 0; i < text.length(); i++) sum += atlas.glyph(type, text.charAt(i)).advance();
        return sum / scale;
    }

    /** Przedmiot z gry, 16 jednostek przy skali 1. */
    void item(ItemStack item, float x, float y, float size) {
        if (alpha < 0.3f) return;
        Gfx.push(g, x * scale, y * scale, size * scale);
        g.renderItem(item, 0, 0);
        Gfx.pop(g);
    }

    /** Reszta rysuje sie nad przedmiotami i postacia. */
    void over(Runnable drawing) {
        Gfx.push(g, 0, 0, 1);
        Gfx.above(g, 400);
        drawing.run();
        Gfx.pop(g);
    }

    private int fade(int color) {
        return Math.round((color >>> 24) * alpha) << 24 | color & 0xFFFFFF;
    }

    private void corners(Sprite s, int x0, int y0, int x1, int y1, int color) {
        int a = s.w() / 2, b = s.w() - a;
        part(s, x0, y0, a, a, 0, 0, a, a, color);
        part(s, x1 - b, y0, b, a, a, 0, b, a, color);
        part(s, x0, y1 - b, a, b, 0, a, a, b, color);
        part(s, x1 - b, y1 - b, b, b, a, a, b, b, color);
    }

    private void part(Sprite s, int x, int y, int w, int h, int u, int v, int uw, int vh, int color) {
        Gfx.image(g, atlas.texture, x, y, w, h, s.x() + u, s.y() + v, uw, vh, atlas.width, atlas.height, fade(color));
    }

    private void box(int x0, int y0, int x1, int y1, int color) {
        if (x1 > x0 && y1 > y0) g.fill(x0, y0, x1, y1, fade(color));
    }

    private int px(float units) {
        return Math.round(units * scale);
    }

    private static String number(float value) {
        return value == (int) value ? Integer.toString((int) value) : Float.toString(value);
    }
}
