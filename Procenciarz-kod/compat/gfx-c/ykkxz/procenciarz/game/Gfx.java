package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;

final class Gfx {
    private Gfx() {}

    /** Tlo pod oknem. Tu gra rysuje je sama przed oknem. */
    static void background(Screen screen, GuiGraphics g, int mouseX, int mouseY, float delta) {}

    static void image(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h, int u, int v, int uw, int vh, int sheetW, int sheetH, int color) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, w, h, uw, vh, sheetW, sheetH, color);
    }

    static void push(GuiGraphics g, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
    }

    /** Reszta rysuje sie nad tym, co juz jest. Tu kolejnosc rysowania wystarcza. */
    static void above(GuiGraphics g, float z) {}

    static void pixel(NativeImage image, int x, int y, int argb) {
        image.setPixel(x, y, argb);
    }

    static void pop(GuiGraphics g) {
        g.pose().popMatrix();
    }
}
