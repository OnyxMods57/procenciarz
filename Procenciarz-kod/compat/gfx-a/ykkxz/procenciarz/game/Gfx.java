package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

final class Gfx {
    private Gfx() {}

    /** Tlo pod oknem. Do 1.21.5 kazde okno musi narysowac je samo. */
    static void background(Screen screen, GuiGraphics g, int mouseX, int mouseY, float delta) {
        screen.renderBackground(g, mouseX, mouseY, delta);
    }

    static void image(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int u, int v, int uw, int vh, int sheetW, int sheetH, int color) {
        RenderSystem.enableBlend();
        g.setColor((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
        g.blit(id, x, y, w, h, u, v, uw, vh, sheetW, sheetH);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
    }

    /** Reszta rysuje sie nad tym, co juz jest. */
    static void above(GuiGraphics g, float z) {
        g.pose().translate(0f, 0f, z);
    }

    static void pixel(NativeImage image, int x, int y, int argb) {
        image.setPixelRGBA(x, y, argb & 0xFF00FF00 | argb >> 16 & 255 | (argb & 255) << 16);
    }

    static void pop(GuiGraphics g) {
        g.pose().popPose();
    }
}
