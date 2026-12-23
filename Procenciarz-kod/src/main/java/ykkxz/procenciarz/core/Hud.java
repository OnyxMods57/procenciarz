package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import ykkxz.procenciarz.core.Settings.Show;

/** Uklada linie HUD-u z opisu przedmiotu wedlug ustawien. */
public final class Hud {
    private static final int GRAY = 0xAEAEB2, GREEN = 0x30D158, YELLOW = 0xFFD60A, RED = 0xFF453A;

    private Hud() {}

    /** Czy przedmiot ma dosc procentow, zeby go pokazac. */
    public static boolean strongEnough(Item item, Settings s) {
        if (s.minPercent.get() == 0) return true;
        OptionalDouble damage = Percents.strongest(Percents.damage(item.lore()));
        return damage.isPresent() && damage.getAsDouble() >= s.minPercent.get();
    }

    /** Pusta lista, gdy nie ma nic do pokazania. Przedmioty i wlasny miecz moga byc null. */
    public static List<Line> build(String nick, Item main, Item off, Item mine, Settings s) {
        List<Line> lines = new ArrayList<>();
        if (main != null) add(lines, main, s);
        if (off != null && s.offhand.on) add(lines, off, s);
        if (lines.isEmpty()) return lines;
        if (main != null && s.compare.on) lines.add(compare(main, mine));
        if (s.nick.on) lines.add(0, paint(Line.of(nick, 0xFFFFFF), s));
        return lines.size() > s.maxLines.get() ? List.copyOf(lines.subList(0, s.maxLines.get())) : lines;
    }

    private static void add(List<Line> lines, Item item, Settings s) {
        if (s.itemName.on) lines.add(paint(item.name(), s));
        if (s.enchants.on) item.enchants().forEach(line -> lines.add(paint(line, s)));
        List<Line> damage = Percents.damage(item.lore());
        switch (s.show.value) {
            case NUMBER -> damage.forEach(line -> lines.add(paint(number(line), s)));
            case DAMAGE -> damage.forEach(line -> lines.add(paint(line, s)));
            case PERCENTS -> item.lore().stream().filter(line -> Percents.of(line.text()).isPresent()).forEach(line -> lines.add(paint(line, s)));
            case ALL -> item.lore().stream().filter(line -> !line.text().isBlank()).forEach(line -> lines.add(paint(line, s)));
        }
        if (damage.isEmpty() && s.none.on && s.show.value != Show.ALL) lines.add(Line.of("Brak dodatkowych obrażeń", GRAY));
        if (item.vanishing() && s.vanishing.on) lines.add(Line.of("Klątwa znikania", RED));
    }

    /** Sam procent, w kolorze, ktory mial w opisie. */
    private static Line number(Line line) {
        int color = Span.NONE;
        for (Span span : line.spans()) {
            if (span.text().chars().anyMatch(Character::isDigit)) {
                color = span.color();
                break;
            }
        }
        return new Line(List.of(new Span(Percents.format(Percents.of(line.text()).orElse(0)), color)), true);
    }

    private static Line compare(Item theirs, Item mine) {
        OptionalDouble my = mine == null ? OptionalDouble.empty() : Percents.strongest(Percents.damage(mine.lore()));
        double difference = my.orElse(0) - Percents.strongest(Percents.damage(theirs.lore())).orElse(0);
        return Line.of("Twój miecz " + (my.isPresent() ? Percents.format(my.getAsDouble()) : "bez %"), difference > 0 ? GREEN : difference < 0 ? RED : GRAY);
    }

    private static Line paint(Line line, Settings s) {
        line = line.strip();
        OptionalDouble percent = Percents.of(line.text());
        if (s.percentColor.on && percent.isPresent()) return line.recolor(strength(percent.getAsDouble()));
        return s.color.get() == 0 ? line : line.recolor(Settings.COLORS[s.color.get()]);
    }

    /** Od zielonego przy 0%, przez zolty przy 25%, do czerwonego od 50%. */
    static int strength(double percent) {
        double t = Math.clamp(percent / 25, 0, 2);
        return t < 1 ? mix(GREEN, YELLOW, t) : mix(YELLOW, RED, t - 1);
    }

    private static int mix(int from, int to, double t) {
        int color = 0;
        for (int shift = 0; shift < 24; shift += 8) {
            int a = from >> shift & 255, b = to >> shift & 255;
            color |= (int) Math.round(a + (b - a) * t) << shift;
        }
        return color;
    }
}
