package ykkxz.procenciarz.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ykkxz.procenciarz.core.Settings.Align;
import ykkxz.procenciarz.core.Settings.Show;

class CoreTest {
    private static final Item SWORD = item("Anarchiczny miecz", "", "Dodatkowe obrażenia 41%", "Szansa na wampiryzm 5%", "Ułaskawienie");
    private static final Item PLAIN = item("Miecz");

    @TempDir Path dir;

    private final Settings s = new Settings();

    private static Item item(String name, String... lore) {
        return new Item(Line.of(name, 0xFF5555), List.of(Line.of("Sharpness VI", 0xAAAAAA)),
            List.of(lore).stream().map(text -> Line.of(text, 0xFFFF55)).toList(), true);
    }

    private List<String> texts(Item main) {
        return Hud.build("Gracz", main, null, null, s).stream().map(Line::text).toList();
    }

    @Test void domyslnieSameObrazenia() {
        assertEquals(List.of("Dodatkowe obrażenia 41%"), texts(SWORD));
        assertEquals(List.of(), texts(PLAIN));
        assertEquals(List.of(), Hud.build("Gracz", null, null, null, s));
    }

    @Test void trybyPokazywania() {
        s.show.value = Show.NUMBER;
        assertEquals(List.of("41%"), texts(SWORD));
        assertTrue(Hud.build("Gracz", SWORD, null, null, s).get(0).big());
        assertEquals(0xFFFF55, Hud.build("Gracz", SWORD, null, null, s).get(0).spans().get(0).color());
        s.show.value = Show.PERCENTS;
        assertEquals(List.of("Dodatkowe obrażenia 41%", "Szansa na wampiryzm 5%"), texts(SWORD));
        s.show.value = Show.ALL;
        assertEquals(List.of("Dodatkowe obrażenia 41%", "Szansa na wampiryzm 5%", "Ułaskawienie"), texts(SWORD));
    }

    @Test void dodatkoweLinie() {
        s.nick.on = s.itemName.on = s.enchants.on = s.vanishing.on = true;
        assertEquals(List.of("Gracz", "Anarchiczny miecz", "Sharpness VI", "Dodatkowe obrażenia 41%", "Klątwa znikania"), texts(SWORD));
        s.maxLines.set(2);
        assertEquals(List.of("Gracz", "Anarchiczny miecz"), texts(SWORD));
    }

    @Test void samNickNicNieZnaczy() {
        s.nick.on = true;
        assertEquals(List.of(), texts(PLAIN));
        s.none.on = true;
        assertEquals(List.of("Gracz", "Brak dodatkowych obrażeń"), texts(PLAIN));
    }

    @Test void drugaReka() {
        assertEquals(List.of(), Hud.build("Gracz", PLAIN, SWORD, null, s));
        s.offhand.on = true;
        assertEquals(1, Hud.build("Gracz", PLAIN, SWORD, null, s).size());
        assertEquals(1, Hud.build("Gracz", null, SWORD, null, s).size());
    }

    @Test void porownanie() {
        s.compare.on = true;
        assertEquals("Twój miecz 50%", last(SWORD, item("Moj", "Dodatkowe obrażenia: +50%")).text());
        assertEquals(0x30D158, last(SWORD, item("Moj", "Dodatkowe obrażenia: +50%")).spans().get(0).color());
        assertEquals(0xFF453A, last(SWORD, item("Moj", "Dodatkowe obrażenia 7,5%")).spans().get(0).color());
        assertEquals("Twój miecz 7,5%", last(SWORD, item("Moj", "Dodatkowe obrażenia 7,5%")).text());
        assertEquals("Twój miecz bez %", last(SWORD, null).text());
    }

    private Line last(Item theirs, Item mine) {
        List<Line> lines = Hud.build("Gracz", theirs, null, mine, s);
        return lines.get(lines.size() - 1);
    }

    @Test void rozpoznawanieObrazen() {
        for (String text : List.of("Dodatkowe Obrażenia 50%", "DODATKOWE OBRAZENIA: +50 %", "» Obrażenia +50%", "Bonus damage 50%", "+50% DMG",
            "ᴅᴏᴅᴀᴛᴋᴏᴡᴇ ᴏʙʀᴀżᴇɴɪᴀ 50%", "Zwiększa obrażenia o 50%")) {
            assertEquals(1, Percents.damage(List.of(Line.of(text, 0))).size(), text);
            assertEquals(50, Percents.of(text).orElseThrow(), text);
        }
        for (String text : List.of("Redukcja obrażeń 50%", "Szansa na unik 50%", "Dodatkowe obrażenia", "Obrażenia 50", "")) {
            assertEquals(0, Percents.damage(List.of(Line.of(text, 0))).size(), text);
        }
        // Obok dodatkowych obrazen inne procenty obrazen sa tylko szumem.
        assertEquals(List.of("Dodatkowe obrażenia 41%"), texts(item("M", "Obrażenia krytyczne 15%", "Dodatkowe obrażenia 41%")));
        assertEquals(List.of("Obrażenia krytyczne 15%"), texts(item("M", "Obrażenia krytyczne 15%")));
    }

    @Test void minimalnyProcent() {
        assertTrue(Hud.strongEnough(PLAIN, s));
        s.minPercent.set(41);
        assertTrue(Hud.strongEnough(SWORD, s));
        assertFalse(Hud.strongEnough(PLAIN, s));
        s.minPercent.set(42);
        assertFalse(Hud.strongEnough(SWORD, s));
    }

    @Test void kolory() {
        s.color.set(1);
        assertEquals(0xFFFFFF, Hud.build("G", SWORD, null, null, s).get(0).spans().get(0).color());
        s.percentColor.on = true;
        assertEquals(Hud.strength(41), Hud.build("G", SWORD, null, null, s).get(0).spans().get(0).color());
        assertEquals(0x30D158, Hud.strength(0));
        assertEquals(0xFFD60A, Hud.strength(25));
        assertEquals(0xFF453A, Hud.strength(50));
        assertEquals(0xFF453A, Hud.strength(300));
    }

    @Test void kodyKolorow() {
        assertEquals(List.of(new Span("Moc ", 0xFF5555), new Span("41%", 0xFFFF55)), Legacy.split("§cMoc §e§l41%", Span.NONE, null));
        assertEquals(List.of(new Span("a", 0x12AB34), new Span("b", 7)), Legacy.split("§x§1§2§a§b§3§4a§rb", 7, null));
        assertEquals(List.of(new Span("50§", 7)), Legacy.split("50§", 7, null));
        assertEquals(List.of(), Legacy.split("§a", 7, null));
    }

    @Test void pozycja() {
        assertEquals(860, Place.left(s, 1920, 200));
        s.place(Align.LEFT, 0, 0);
        assertEquals(0, Place.left(s, 1920, 200));
        s.place(Align.RIGHT, Settings.FULL, Settings.FULL);
        assertEquals(1720, Place.left(s, 1920, 200));
        assertEquals(1030, Place.top(s, 1080, 50));
        for (Align align : Align.values()) {
            s.align.value = align;
            Place.move(s, 300, 400, 1920, 1080, 200, 50);
            assertEquals(300, Place.left(s, 1920, 200), 1);
            assertEquals(400, Place.top(s, 1080, 50), 1);
            Place.move(s, -500, 5000, 1920, 1080, 200, 50);
            assertEquals(0, Place.left(s, 1920, 200));
            assertEquals(1030, Place.top(s, 1080, 50));
        }
        assertEquals(860, Place.snap(866, 1920, 200, 8));
        assertEquals(870, Place.snap(870, 1920, 200, 8));
    }

    private static final Block.GameFont GAME = new Block.GameFont() {
        @Override public int width(Span span) { return span.text().length() * 6; }
        @Override public boolean custom(Span span) { return "wlasna".equals(span.style()); }
    };

    private static int[] opaque(Block b) {
        return java.util.Arrays.stream(b.pixels).filter(p -> p >>> 24 > 250).toArray();
    }

    @Test void napisLiteramiModa() {
        Block b = new Block(List.of(Line.of("Dodatkowe obrażenia 41%", 0xFFFF55)), s, 24, GAME);
        assertTrue(b.gameTexts.isEmpty());
        assertEquals((b.width + 2 * b.pad) * (b.height + 2 * b.pad), b.pixels.length);
        assertTrue(b.width > 200 && b.width < 330, "szerokosc " + b.width);
        assertTrue(opaque(b).length > 300);
        s.shadow.value = Settings.Shadow.NONE;
        Block bare = new Block(List.of(Line.of("I", 0x123456)), s, 60, GAME);
        for (int p : opaque(bare)) assertEquals(0xFF123456, p | 0xFF000000);
        // Nic nie dotyka krawedzi obrazka, wiec cien i litery nie sa uciete.
        for (Settings.Shadow shadow : Settings.Shadow.values()) {
            s.shadow.value = shadow;
            for (double px : new double[] {8, 14, 24, 60, 120}) {
                Block full = new Block(List.of(new Line(Line.of("ĄjŚ41%", 0xFFFFFF).spans(), true), Line.of("Ągjy", 0xFFFFFF)), s, px, GAME);
                int w = full.width + 2 * full.pad, h = full.height + 2 * full.pad;
                for (int i = 0; i < full.pixels.length; i++) {
                    if (i % w == 0 || i % w == w - 1 || i / w == 0 || i / w == h - 1) assertTrue(full.pixels[i] >>> 24 < 12, shadow + " " + px + " " + i % w + "," + i / w);
                }
            }
        }
    }

    @Test void napisCzcionkaGry() {
        s.font.value = Settings.Font.GAME;
        Block b = new Block(List.of(Line.of("Moc 41%", 1), Line.of("Ab", 2)), s, 24, GAME);
        assertEquals(null, b.pixels);
        assertEquals(List.of(new Block.GameText(new Span("Moc 41%", 1), 0, 5, 3), new Block.GameText(new Span("Ab", 2), 45, 35, 3)), b.gameTexts);
        assertEquals(126, b.width);
        assertEquals(60, b.height);
    }

    @Test void nieznaneZnaki() {
        Block fancy = new Block(List.of(Line.of("ᴏʙʀᴀżᴇɴɪᴀ 41%", 1)), s, 24, GAME);
        assertEquals(1, fancy.gameTexts.size());
        assertEquals(null, fancy.pixels);
        Block symbol = new Block(List.of(Line.of("⚔ Moc 41%", 1)), s, 24, GAME);
        assertEquals(List.of("⚔"), symbol.gameTexts.stream().map(t -> t.span().text()).toList());
        assertTrue(opaque(symbol).length > 50);
        Block custom = new Block(List.of(new Line(List.of(new Span("A", 1, "wlasna"), new Span(" 41%", 1)))), s, 24, GAME);
        assertEquals(1, custom.gameTexts.size());
    }

    @Test void obcinanieSpacji() {
        Line line = new Line(List.of(new Span("  ", 1), new Span(" a", 2), new Span("b  ", 3), new Span(" ", 4)));
        assertEquals(List.of(new Span("a", 2), new Span("b", 3)), line.strip().spans());
        assertEquals("", Line.of("   ", 1).strip().text());
    }

    @Test void zapisIOdczyt() throws Exception {
        Path file = dir.resolve("config/mod.properties");
        s.show.value = Show.ALL;
        s.size.set(170);
        s.enabled.on = false;
        s.place(Align.RIGHT, 9000, 100);
        s.save(file);
        Settings r = Settings.load(file);
        assertEquals(Show.ALL, r.show.value);
        assertEquals(170, r.size.get());
        assertFalse(r.enabled.on);
        assertEquals(Align.RIGHT, r.align.value);
        assertEquals(9000, r.x.get());
        r.reset();
        assertEquals(Show.DAMAGE, r.show.value);
        assertTrue(r.enabled.on);
        assertEquals(5550, r.y.get());
    }

    @Test void zlePliki() throws Exception {
        Path file = dir.resolve("zly.properties");
        Files.writeString(file, "size=9999\nshow=COS\nenabled=moze\nrange=abc");
        Settings r = Settings.load(file);
        assertEquals(250, r.size.get());
        assertEquals(Show.DAMAGE, r.show.value);
        assertTrue(r.enabled.on);
        assertEquals(24, r.range.get());
        Files.writeString(file, "size=\\u00zz");
        assertEquals(100, Settings.load(file).size.get());
        assertEquals(100, Settings.load(dir.resolve("brak")).size.get());
    }

    @Test void wyborKoduDlaWersjiGry() {
        String[] expected = {"mc1_21_1", "mc1_21_1", "mc1_21_3", "mc1_21_3", "mc1_21_4", "mc1_21_5",
            "mc1_21_8", "mc1_21_8", "mc1_21_8", "mc1_21_10", "mc1_21_10", "mc1_21_11"};
        for (int patch = 0; patch < expected.length; patch++) assertEquals(expected[patch], GameVersion.module(patch), "1.21." + patch);
        assertTrue(GameVersion.mixins(8).contains("mc1_21_8.KeyMappingAccessor"));
        assertFalse(GameVersion.mixins(9).contains("mc1_21_10.KeyMappingAccessor"));
    }
}
