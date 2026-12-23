package ykkxz.procenciarz.game;

import java.util.List;
import ykkxz.procenciarz.core.Hud;
import ykkxz.procenciarz.core.Item;
import ykkxz.procenciarz.core.Line;
import ykkxz.procenciarz.core.Settings;

/** Przykladowy napis do ustawien. */
final class Sample {
    private static final Item MAIN = new Item(Line.of("Anarchiczny miecz", 0xFF5555),
        List.of(Line.of("Sharpness VI", 0xAAAAAA), Line.of("Fire Aspect II", 0xAAAAAA)),
        List.of(Line.of("Dodatkowe obrażenia 41%", 0xFFFF55), Line.of("Szansa na krwawienie 10%", 0xFFFF55), Line.of("Spowolnienie", 0xFFFF55)), true);
    private static final Item OFF = new Item(Line.of("Anarchiczny topór", 0xFF5555), List.of(), List.of(Line.of("Dodatkowe obrażenia 15%", 0xFFFF55)), false);
    private static final Item MINE = new Item(Line.of("", 0), List.of(), List.of(Line.of("Dodatkowe obrażenia 50%", 0)), false);

    private Sample() {}

    static List<Line> lines(Settings s) {
        return Hud.build("Gracz123", MAIN, OFF, MINE, s);
    }
}
