package ykkxz.procenciarz.game;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import ykkxz.procenciarz.core.Backdrop;
import ykkxz.procenciarz.core.Block;
import ykkxz.procenciarz.core.Place;
import ykkxz.procenciarz.core.Settings;
import ykkxz.procenciarz.game.Atlas.Type;

/** Przesuwanie napisu po ekranie. */
final class MoveScreen extends UiScreen {
    private static final HudView VIEW = new HudView("przesuwanie");
    private static final int LINE = 0xFF0A84FF;

    private final Settings s = Procenciarz.SETTINGS;
    private boolean dragging, below;
    private double gripX, gripY;
    private int screenW, screenH;
    private Block block;

    MoveScreen(Screen parent) {
        super("Procenciarz", new Backdrop.Shape(240, 54, 0, 40), parent);
    }

    @Override
    void save() {
        Procenciarz.saveSettings();
    }

    @Override
    int top(int screen) {
        // Panel ucieka na druga polowe ekranu, zeby nie zaslaniac napisu.
        return below ? Math.round(screen * 0.08f) : Math.round(screen * 0.92f) - h * scale;
    }

    @Override
    void behind(GuiGraphics g, int width, int height) {
        screenW = width;
        screenH = height;
        g.fill(0, 0, width, height, 0x50000000);
        block = VIEW.layout(Sample.lines(s), s, HudView.letterSize(s));
        if (dragging) {
            if (minecraft.mouseHandler.isLeftPressed()) dragTo(cursorX() - gripX, cursorY() - gripY);
            else dragging = false;
        }
        int left = Place.left(s, width, block.width), top = Place.top(s, height, block.height);
        if (!dragging) below = top + block.height / 2 > height * 0.6;
        int thick = Math.max(1, scale / 2), gap = 3 * scale;
        if (dragging && Math.abs(left + block.width / 2.0 - width / 2.0) < 1.5) g.fill(width / 2 - thick / 2, 0, width / 2 - thick / 2 + thick, height, LINE);
        if (dragging && Math.abs(top + block.height / 2.0 - height / 2.0) < 1.5) g.fill(0, height / 2 - thick / 2, width, height / 2 - thick / 2 + thick, LINE);
        boolean over = dragging || inside(cursorX(), cursorY());
        g.fill(left - gap, top - gap, left + block.width + gap, top + block.height + gap, over ? 0x40FFFFFF : 0x24FFFFFF);
        Gfx.above(g, 1);
        VIEW.draw(g, s, left, top, s.opacity.get() / 100f);
    }

    /** Ustawia lewy gorny rog napisu. Srodek ekranu lekko przyciaga. */
    void dragTo(double left, double top) {
        int reach = 5 * scale;
        Place.move(s, Place.snap((int) Math.round(left), screenW, block.width, reach), Place.snap((int) Math.round(top), screenH, block.height, reach),
            screenW, screenH, block.width, block.height);
    }

    @Override
    void content(GuiGraphics g) {
        ui.centered(Type.TEXT, "Przeciągnij napis. Kółko myszy zmienia rozmiar.", w / 2f, 15, LABEL);
        button("Domyślne miejsce", 12, 27, 105, 17, 0xFF44474F, LABEL, () -> s.place(Settings.Align.CENTER, Settings.FULL / 2, Settings.DEFAULT_Y));
        button("Gotowe", w - 117, 27, 105, 17, BLUE, LABEL, this::onClose);
    }

    @Override
    boolean click(double x, double y, int button) {
        if (super.click(x, y, button)) return true;
        if (button != 0 || block == null) return false;
        double gui = minecraft.getWindow().getGuiScale(), px = x * gui, py = y * gui;
        if (!inside(px, py)) return false;
        dragging = true;
        gripX = px - Place.left(s, screenW, block.width);
        gripY = py - Place.top(s, screenH, block.height);
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double amount) {
        s.size.set(s.size.get() + (int) Math.signum(amount) * 5);
        return true;
    }

    private boolean inside(double x, double y) {
        int left = Place.left(s, screenW, block.width), top = Place.top(s, screenH, block.height), gap = 6 * scale;
        return x >= left - gap && x < left + block.width + gap && y >= top - gap && y < top + block.height + gap;
    }

    /** Kursor w pikselach obrazu, dokladniej niz podaje gra. */
    private double cursorX() {
        return minecraft.mouseHandler.xpos() * screenW / minecraft.getWindow().getScreenWidth();
    }

    private double cursorY() {
        return minecraft.mouseHandler.ypos() * screenH / minecraft.getWindow().getScreenHeight();
    }
}
