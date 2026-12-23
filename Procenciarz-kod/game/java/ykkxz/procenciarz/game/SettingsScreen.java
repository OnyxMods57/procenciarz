package ykkxz.procenciarz.game;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ykkxz.procenciarz.core.Backdrop;
import ykkxz.procenciarz.core.Block;
import ykkxz.procenciarz.core.Place;
import ykkxz.procenciarz.core.Settings;
import ykkxz.procenciarz.core.Settings.Align;
import ykkxz.procenciarz.core.Settings.Choice;
import ykkxz.procenciarz.core.Settings.Toggle;
import ykkxz.procenciarz.game.Atlas.Type;

final class SettingsScreen extends UiScreen {
    private enum Tab {
        CONTENT("Treść", "list", BLUE), LOOK("Wygląd", "look", PURPLE), AIM("Celowanie", "target", ORANGE), PLACE("Miejsce", "move", GREEN);

        final String label, icon;
        final int color;

        Tab(String label, String icon, int color) {
            this.label = label;
            this.icon = icon;
            this.color = color;
        }
    }

    private static final int WIDTH = 420, HEIGHT = 240, SIDE = 100, STAGE = 98;
    private static final int X = SIDE + 12, W = WIDTH - X - 12, HALF = (W - 6) / 2, X2 = X + HALF + 6;
    private static final int TOP = 102, BOTTOM = HEIGHT - 10;
    private static final float CENTER = SIDE + (WIDTH - SIDE) / 2f, AIM_Y = STAGE * 0.52f;
    private static final HudView VIEW = new HudView("podglad"), SCREEN = new HudView("ekran");
    private static final ItemStack NAME = new ItemStack(Items.NAME_TAG), NICK = new ItemStack(Items.PLAYER_HEAD), ENCHANTS = new ItemStack(Items.ENCHANTED_BOOK),
        CURSE = new ItemStack(Items.WITHER_SKELETON_SKULL), COMPARE = new ItemStack(Items.DIAMOND_SWORD), NONE = new ItemStack(Items.WOODEN_SWORD),
        HEAT = new ItemStack(Items.BLAZE_POWDER), SMOOTH = new ItemStack(Items.FEATHER), EASY = new ItemStack(Items.TARGET),
        SWORDS = new ItemStack(Items.IRON_SWORD), OFFHAND = new ItemStack(Items.TOTEM_OF_UNDYING);

    private static Tab tab = Tab.CONTENT;

    private final Settings s = Procenciarz.SETTINGS;
    private final Doll doll = Doll.create(EquipmentSlot.MAINHAND, sword());
    private long changedAt;
    private boolean sure;

    SettingsScreen(Screen parent) {
        super("Procenciarz", new Backdrop.Shape(WIDTH, HEIGHT, SIDE, STAGE), parent);
    }

    private static ItemStack sword() {
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return sword;
    }

    @Override
    void save() {
        Procenciarz.saveSettings();
    }

    @Override
    void figure(GuiGraphics g, int mouseX, int mouseY) {
        if (doll != null) doll.draw(g, originX + SIDE * scale, originY + scale, originX + (w - 1) * scale, originY + STAGE * scale, 46 * scale, originY + 68 * scale, mouseX, mouseY);
    }

    @Override
    void content(GuiGraphics g) {
        if (doll != null) melt(g, (int) CENTER - 60, (int) CENTER + 60, STAGE - 30, STAGE);
        lights();
        sidebar();
        preview(g);

        // Nowa zakladka wsuwa sie i nabiera krycia.
        float turn = ease((System.currentTimeMillis() - changedAt) / 180f), full = ui.alpha;
        ui.alpha = full * turn;
        Gfx.push(g, 0, (1 - turn) * 7 * scale, 1);
        ui.text(Type.TITLE, tab.label, X, 15, LABEL);
        switch (tab) {
            case CONTENT -> content();
            case LOOK -> look();
            case AIM -> aim();
            case PLACE -> place();
        }
        Gfx.pop(g);
        ui.alpha = full;
    }

    private void sidebar() {
        ui.icon("logo", 23, 37, LABEL);
        ui.text(Type.STRONG, "Procenciarz", 41, 37, LABEL);
        float at = move("zakladka", tab.ordinal());
        ui.round(8, 58 + at * 21, SIDE - 16, 19, 6, Ui.white(0.15f));
        ui.outline(8, 58 + at * 21, SIDE - 16, 19, 6, Ui.white(0.08f));
        for (Tab t : Tab.values()) {
            float y = 58 + t.ordinal() * 21;
            boolean over = hit(t.label, 8, y, SIDE - 16, 19, () -> open(t));
            float lit = move("nad " + t.label, over && t != tab ? 1 : 0);
            ui.round(8, y, SIDE - 16, 19, 6, Ui.white(0.07f * lit));
            ui.round(12, y + 3, 13, 13, 4, t.color);
            ui.outline(12, y + 3, 13, 13, 4, Ui.white(0.22f));
            ui.icon(t.icon, 18.5f, y + 9.5f, LABEL);
            ui.text(Type.TEXT, t.label, 31, y + 9.5f, LABEL);
        }
        float on = move("Napis", s.enabled.on ? 1 : 0);
        hit("Napis", 8, h - 40, SIDE - 16, 18, () -> flip(s.enabled));
        ui.text(Type.TEXT, "Napis", 13, h - 31, mix(SECOND, LABEL, on));
        toggle(SIDE - 35, h - 37.5f, on);
        if (!Keys.OPEN.isUnbound()) ui.text(Type.SMALL, "Otwiera klawisz " + Keys.OPEN.getTranslatedKeyMessage().getString(), 13, h - 14, SECOND);
    }

    private void open(Tab next) {
        if (next == tab) return;
        tab = next;
        sure = false;
        changedAt = System.currentTimeMillis();
    }

    /** Celownik na postaci i napis z obecnymi ustawieniami. Za duzy napis jest zmniejszany, zeby bylo go widac w calosci. */
    private void preview(GuiGraphics g) {
        float on = move("podglad", s.enabled.on ? 1 : 0);
        ui.over(() -> {
            ui.rect(CENTER - 3.5f, AIM_Y - 0.5f, 7, 1, Ui.white(0.85f));
            ui.rect(CENTER - 0.5f, AIM_Y - 3.5f, 1, 7, Ui.white(0.85f));
            if (on < 0.5f) ui.centered(Type.STRONG, "Napis jest wyłączony", CENTER, AIM_Y + 18, LABEL);
        });
        Block block = VIEW.layout(Sample.lines(s), s, HudView.letterSize(s), (W - 8) * scale, (STAGE - 7) * scale);
        int left = Math.round(CENTER * scale) - block.width / 2, top = Math.min(Math.round((AIM_Y + 8) * scale), (STAGE - 3) * scale - block.height);
        Gfx.push(g, 0, 0, 1);
        Gfx.above(g, 400);
        VIEW.draw(g, s, left, top, s.opacity.get() / 100f * on * ui.alpha);
        Gfx.pop(g);
    }

    private void content() {
        segments("Pokazuj", X, TOP, W, 20, s.show.value.ordinal(), i -> choose(s.show, i), "Sam procent", "Obrażenia", "Każdy procent", "Cały opis");
        float h = 32, y = TOP + 26;
        tile(NAME, "Nazwa przedmiotu", X, y, s.itemName, h);
        tile(NICK, "Nick gracza", X2, y, s.nick, h);
        tile(ENCHANTS, "Zaklęcia", X, y + h + 4, s.enchants, h);
        tile(CURSE, "Klątwa znikania", X2, y + h + 4, s.vanishing, h);
        tile(COMPARE, "Porównanie mieczy", X, y + 2 * h + 8, s.compare, h);
        tile(NONE, "Gdy miecz bez %", X2, y + 2 * h + 8, s.none, h);
    }

    private void look() {
        slider("Rozmiar", X, TOP, s.size, s.size.get() + "%");
        slider("Krycie", X2, TOP, s.opacity, s.opacity.get() + "%");
        float y = TOP + 40;
        segments("Czcionka", X, y, HALF, 18, s.font.value.ordinal(), i -> choose(s.font, i), "Nowoczesna", "Z gry");
        segments("Cień", X2, y, HALF, 18, s.shadow.value.ordinal(), i -> choose(s.shadow, i), "Bez cienia", "Miękki", "Obrys");
        y += 22;
        ui.card(X, y, W, 25, 0);
        ui.text(Type.TEXT, "Kolor", X + 10, y + 12.5f, LABEL);
        for (int i = Settings.COLORS.length - 1; i > 0; i--) swatch(i, X + W - 16 - (Settings.COLORS.length - 1 - i) * 21, y + 12.5f);
        int own = s.color.get() == 0 ? 0xFF585B64 : 0x40000000;
        button("Z opisu", X + 42, y + 5, 54, 15, own, LABEL, () -> pick(0));
        y += 29;
        tile(HEAT, "Kolor od siły %", X, y, s.percentColor, BOTTOM - y);
        tile(SMOOTH, "Płynne pojawianie", X2, y, s.smooth, BOTTOM - y);
    }

    private void aim() {
        slider("Zasięg (bloki)", X, TOP, s.range, Integer.toString(s.range.get()));
        slider("Zostaje po odwróceniu", X2, TOP, s.hold, String.format(Locale.ROOT, "%d,%d s", s.hold.get() / 10, s.hold.get() % 10));
        slider("Pokazuj od", X, TOP + 40, s.minPercent, s.minPercent.get() == 0 ? "każdy" : s.minPercent.get() + "%");
        slider("Najwięcej linii", X2, TOP + 40, s.maxLines, Integer.toString(s.maxLines.get()));
        float y = TOP + 80, h = (BOTTOM - y - 4) / 2;
        tile(EASY, "Łatwe celowanie", X, y, s.easyAim, h);
        tile(SWORDS, "Tylko miecze", X2, y, s.onlySwords, h);
        tile(OFFHAND, "Pokazuj też drugą rękę", X, y + h + 4, W, h, s.offhand.on, () -> flip(s.offhand));
    }

    private void place() {
        int sw = minecraft.getWindow().getWidth(), sh = minecraft.getWindow().getHeight();
        float cardW = 158, mapW = cardW - 16, mapH = Math.round(mapW * Math.clamp((float) sh / sw, 0.4f, 0.65f)), mapX = X + 8, mapY = TOP + 8;
        ui.card(X, TOP, cardW, BOTTOM - TOP, 0);
        map(sw, sh, mapX, mapY, mapW, mapH);
        button("Przesuń na całym ekranie", mapX, BOTTOM - 25, mapW, 17, BLUE, LABEL, () -> minecraft.setScreen(new MoveScreen(this)));

        float x = X + cardW + 6, w = W - cardW - 6;
        ui.card(x, TOP, w, 46, 0);
        ui.text(Type.TEXT, "Wyrównanie", x + 10, TOP + 12, LABEL);
        segments("Wyrównanie", x + 8, TOP + 22, w - 16, 17, s.align.value.ordinal(), this::align, "Lewo", "Środek", "Prawo");
        ui.card(x, TOP + 50, w, BOTTOM - TOP - 50, 0);
        ui.text(Type.TEXT, "Od nowa", x + 10, TOP + 62, LABEL);
        button("Domyślne miejsce", x + 8, TOP + 73, w - 16, 19, 0xFF44474F, LABEL, () -> s.place(Align.CENTER, Settings.FULL / 2, Settings.DEFAULT_Y));
        button(sure ? "Na pewno przywrócić?" : "Domyślne ustawienia", x + 8, TOP + 97, w - 16, 19, 0xFF3D2528, 0xFFFF7A72, () -> {
            if (sure) s.reset();
            sure = !sure;
        });
    }

    /** Maly ekran, po ktorym mozna przesuwac napis. */
    private void map(int sw, int sh, float x, float y, float w, float h) {
        Block block = SCREEN.layout(Sample.lines(s), s, HudView.letterSize(s));
        double unit = w / sw;
        Runnable follow = () -> Place.move(s, Place.snap((int) ((mx - x) / unit) - block.width / 2, sw, block.width, sw / 40),
            Place.snap((int) ((my - y) / unit) - block.height / 2, sh, block.height, sh / 30), sw, sh, block.width, block.height);
        hit("Mapa", x, y, w, h, () -> {
            hold("Mapa");
            follow.run();
        });
        if (held("Mapa")) follow.run();
        ui.round(x, y, w, h, 5, 0xFF0C0D10);
        ui.rect(x + w / 2 - 3, y + h / 2 - 0.4f, 6, 0.8f, Ui.white(0.45f));
        ui.rect(x + w / 2 - 0.4f, y + h / 2 - 3, 0.8f, 6, Ui.white(0.45f));
        ui.round(x + w / 2 - 22, y + h - 7, 44, 5, 1.5f, Ui.white(0.14f));
        ui.outline(x, y, w, h, 5, Ui.white(0.16f));
        float bw = Math.max(8, (float) (block.width * unit)), bh = Math.max(4, (float) (block.height * unit));
        float bx = x + (float) (Place.left(s, sw, block.width) * unit), by = y + (float) (Place.top(s, sh, block.height) * unit);
        ui.round(Math.min(bx, x + w - bw), Math.min(by, y + h - bh), bw, bh, 2, mix(BLUE, 0xFF7CBCFF, move("mapa", held("Mapa") ? 1 : 0)));
    }

    private void tile(ItemStack item, String label, float x, float y, Toggle value, float h) {
        tile(item, label, x, y, HALF, h, value.on, () -> flip(value));
    }

    private void slider(String label, float x, float y, Settings.Number value, String text) {
        slider(label, text, x, y, HALF, 36, value.get(), value.min, value.max, value::set);
    }

    private void flip(Toggle value) {
        value.flip();
        save();
    }

    private <E extends Enum<E>> void choose(Choice<E> value, int index) {
        value.value = value.value.getDeclaringClass().getEnumConstants()[index];
        save();
    }

    private void swatch(int index, float x, float y) {
        boolean over = hit("Kolor " + index, x - 9, y - 9, 18, 18, () -> pick(index));
        int color = 0xFF000000 | Settings.COLORS[index];
        if (s.color.get() == index) ui.outline(x - 8, y - 8, 16, 16, 8, LABEL);
        float r = over || s.color.get() == index ? 6 : 5;
        ui.round(x - r, y - r, 2 * r, 2 * r, r, color);
        ui.outline(x - r, y - r, 2 * r, 2 * r, r, Ui.white(0.25f));
    }

    private void pick(int color) {
        s.color.set(color);
        save();
    }

    /** Zmienia wyrownanie, ale zostawia napis tam, gdzie jest. */
    private void align(int index) {
        int sw = minecraft.getWindow().getWidth(), sh = minecraft.getWindow().getHeight();
        Block block = SCREEN.layout(Sample.lines(s), s, HudView.letterSize(s));
        int left = Place.left(s, sw, block.width), top = Place.top(s, sh, block.height);
        s.align.value = Align.values()[index];
        Place.move(s, left, top, sw, sh, block.width, block.height);
        save();
    }
}
