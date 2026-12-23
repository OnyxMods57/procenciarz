package ykkxz.procenciarz.core;

/** Kawalek tekstu w jednym kolorze. Styl z gry jest potrzebny tylko do rysowania jej czcionka. */
public record Span(String text, int color, Object style) {
    /** Bez wlasnego koloru. */
    public static final int NONE = -1;

    public Span(String text, int color) {
        this(text, color, null);
    }

    Span with(String other) {
        return new Span(other, color, style);
    }
}
