package ykkxz.procenciarz.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class Settings {
    public enum Show { NUMBER, DAMAGE, PERCENTS, ALL }
    public enum Font { MODERN, GAME }
    public enum Shadow { NONE, SOFT, OUTLINE }
    public enum Align { LEFT, CENTER, RIGHT }

    /** Kolory do wyboru. Pierwszy to kolor z opisu przedmiotu. */
    public static final int[] COLORS = {Span.NONE, 0xFFFFFF, 0xFF453A, 0xFF9F0A, 0xFFD60A, 0x30D158, 0x64D2FF, 0xBF5AF2};
    /** Pozycja jest zapisana w ulamkach ekranu: 0 do tej liczby. */
    public static final int FULL = 10000;
    /** Tuz pod celownikiem. */
    public static final int DEFAULT_Y = 5550;

    private final Map<String, Option> options = new LinkedHashMap<>();

    public final Toggle enabled = new Toggle("enabled", true);
    public final Choice<Show> show = new Choice<>("show", Show.DAMAGE);
    public final Toggle itemName = new Toggle("itemName", false);
    public final Toggle nick = new Toggle("nick", false);
    public final Toggle enchants = new Toggle("enchants", false);
    public final Toggle vanishing = new Toggle("vanishing", false);
    public final Toggle offhand = new Toggle("offhand", false);
    public final Toggle onlySwords = new Toggle("onlySwords", false);
    public final Toggle compare = new Toggle("compare", false);
    public final Toggle none = new Toggle("none", false);

    public final Number size = new Number("size", 100, 50, 250);
    public final Choice<Font> font = new Choice<>("font", Font.MODERN);
    public final Choice<Shadow> shadow = new Choice<>("shadow", Shadow.SOFT);
    public final Number color = new Number("color", 0, 0, COLORS.length - 1);
    public final Toggle percentColor = new Toggle("percentColor", false);
    public final Toggle smooth = new Toggle("smooth", true);
    public final Number opacity = new Number("opacity", 100, 20, 100);

    public final Number range = new Number("range", 24, 3, 64);
    /** W dziesiatych czesciach sekundy. */
    public final Number hold = new Number("hold", 5, 0, 50);
    public final Number minPercent = new Number("minPercent", 0, 0, 100);
    public final Number maxLines = new Number("maxLines", 12, 1, 20);
    public final Toggle easyAim = new Toggle("easyAim", true);

    public final Number x = new Number("x", FULL / 2, 0, FULL);
    public final Number y = new Number("y", DEFAULT_Y, 0, FULL);
    public final Choice<Align> align = new Choice<>("align", Align.CENTER);

    public static Settings load(Path file) {
        Settings s = new Settings();
        if (!Files.isRegularFile(file)) return s;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return s;
        }
        s.options.forEach((name, option) -> {
            if (p.getProperty(name) != null) option.read(p.getProperty(name));
        });
        return s;
    }

    public void save(Path file) throws IOException {
        Properties p = new Properties();
        options.forEach((name, option) -> p.setProperty(name, option.write()));
        Files.createDirectories(file.getParent());
        try (Writer out = Files.newBufferedWriter(file)) {
            p.store(out, "Procenciarz");
        }
    }

    public void reset() {
        options.values().forEach(Option::reset);
    }

    public void place(Align side, int left, int top) {
        align.value = side;
        x.set(left);
        y.set(top);
    }

    private interface Option {
        String write();
        void read(String text);
        void reset();
    }

    public final class Toggle implements Option {
        private final boolean initial;
        public boolean on;

        private Toggle(String name, boolean initial) {
            this.initial = initial;
            on = initial;
            options.put(name, this);
        }

        public void flip() {
            on = !on;
        }

        @Override public String write() { return Boolean.toString(on); }
        @Override public void read(String text) { on = text.equals("true") || !text.equals("false") && initial; }
        @Override public void reset() { on = initial; }
    }

    public final class Number implements Option {
        private final int initial;
        public final int min, max;
        private int value;

        private Number(String name, int initial, int min, int max) {
            this.initial = initial;
            this.min = min;
            this.max = max;
            value = initial;
            options.put(name, this);
        }

        public int get() {
            return value;
        }

        public void set(int wanted) {
            value = Math.clamp(wanted, min, max);
        }

        @Override public String write() { return Integer.toString(value); }
        @Override public void reset() { value = initial; }

        @Override
        public void read(String text) {
            try {
                set(Integer.parseInt(text));
            } catch (NumberFormatException e) {
                value = initial;
            }
        }
    }

    public final class Choice<E extends Enum<E>> implements Option {
        private final E initial;
        public E value;

        private Choice(String name, E initial) {
            this.initial = initial;
            value = initial;
            options.put(name, this);
        }

        @Override public String write() { return value.name(); }
        @Override public void reset() { value = initial; }

        @Override
        public void read(String text) {
            try {
                value = Enum.valueOf(initial.getDeclaringClass(), text);
            } catch (IllegalArgumentException e) {
                value = initial;
            }
        }
    }
}
