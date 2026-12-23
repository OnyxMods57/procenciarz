package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import ykkxz.procenciarz.core.Block;
import ykkxz.procenciarz.core.Block.GameText;
import ykkxz.procenciarz.core.Line;
import ykkxz.procenciarz.core.Settings;
import ykkxz.procenciarz.core.Settings.Shadow;
import ykkxz.procenciarz.core.Span;

/** Rysuje napis w pikselach ekranu. Obrazek powstaje od nowa tylko wtedy, gdy cos sie zmieni. */
final class HudView {
    private static final Block.GameFont GAME = new Block.GameFont() {
        @Override
        public int width(Span span) {
            return font().width(component(span, span.color()));
        }

        @Override
        public boolean custom(Span span) {
            return span.style() instanceof Style style && !style.getFont().equals(Style.EMPTY.getFont());
        }
    };

    private final String name;
    private final ResourceLocation texture;
    private Object key;
    private Block block, uploaded;

    HudView(String name) {
        this.name = name;
        this.texture = ResourceLocation.fromNamespaceAndPath("procenciarz", name);
    }

    /** Wielkosc liter w pikselach: tyle samo ekranu przy kazdym GUI Scale. */
    static double letterSize(Settings s) {
        return Math.max(14, 24 * Minecraft.getInstance().getWindow().getHeight() / 1080.0) * s.size.get() / 100;
    }

    Block layout(List<Line> lines, Settings s, double px) {
        return layout(lines, s, px, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    /** Uklada napis, a za duzy zmniejsza, az sie zmiesci. */
    Block layout(List<Line> lines, Settings s, double px, int maxW, int maxH) {
        Object wanted = List.of(List.copyOf(lines), px, s.font.value, s.shadow.value, s.align.value, maxW, maxH);
        if (wanted.equals(key)) return block;
        block = new Block(lines, s, px, GAME);
        // Litery gry maja tylko calkowite skale, wiec jeden krok moze nie wystarczyc.
        for (int i = 0; i < 20 && (block.width > maxW || block.height > maxH); i++) {
            px *= Math.min(0.96, Math.min((double) maxW / block.width, (double) maxH / block.height));
            block = new Block(lines, s, px, GAME);
        }
        key = wanted;
        return block;
    }

    private void upload() {
        int w = block.width + 2 * block.pad, h = block.height + 2 * block.pad;
        NativeImage image = new NativeImage(w, h, false);
        for (int i = 0; i < block.pixels.length; i++) Gfx.pixel(image, i % w, i / w, block.pixels[i]);
        Minecraft.getInstance().getTextureManager().register(texture, Textures.create(name, image));
        uploaded = block;
    }

    void draw(GuiGraphics g, Settings s, int left, int top, float opacity) {
        int alpha = Math.round(Math.clamp(opacity, 0f, 1f) * 255);
        // Gra traktuje prawie zerowe krycie tekstu jak pelne.
        if (alpha < 8) return;
        if (block.pixels != null) {
            if (uploaded != block) upload();
            int w = block.width + 2 * block.pad, h = block.height + 2 * block.pad;
            Gfx.image(g, texture, left - block.pad, top - block.pad, w, h, 0, 0, w, h, w, h, alpha << 24 | 0xFFFFFF);
        }
        for (GameText text : block.gameTexts) {
            Gfx.push(g, left + text.x(), top + text.y(), text.scale());
            if (s.shadow.value == Shadow.OUTLINE) {
                Component dark = component(text.span(), 0);
                for (int i = 0; i < 9; i++) if (i != 4) g.drawString(font(), dark, i % 3 - 1, i / 3 - 1, alpha << 24, false);
                Gfx.above(g, 1);
            }
            g.drawString(font(), component(text.span(), text.span().color()), 0, 0, alpha << 24 | 0xFFFFFF, s.shadow.value == Shadow.SOFT);
            Gfx.pop(g);
        }
    }

    private static Font font() {
        return Minecraft.getInstance().font;
    }

    private static Component component(Span span, int color) {
        Style style = span.style() instanceof Style own ? own : Style.EMPTY;
        return Component.literal(span.text()).withStyle(style.withColor(color == Span.NONE ? 0xFFFFFF : color));
    }
}
