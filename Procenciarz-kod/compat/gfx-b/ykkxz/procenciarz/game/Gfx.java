package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

final class Gfx {
    private Gfx() {}

    /** Tlo pod oknem. Do 1.21.5 kazde okno musi narysowac je samo. */
    static void background(Screen screen, GuiGraphics g, int mouseX, int mouseY, float delta) {
        screen.renderBackground(g, mouseX, mouseY, delta);
    }

    static void image(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int u, int v, int uw, int vh, int sheetW, int sheetH, int color) {
        g.blit(RenderType::guiTextured, id, x, y, u, v, w, h, uw, vh, sheetW, sheetH, color);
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
        image.setPixel(x, y, argb);
    }

    static void pop(GuiGraphics g) {
        g.pose().popPose();
    }
}
