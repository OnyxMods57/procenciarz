package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;

/** Stare kody kolorow ze znakiem paragrafu, ktorych niektore serwery dalej uzywaja w opisach. */
public final class Legacy {
    private static final int[] COLORS = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    private Legacy() {}

    public static List<Span> split(String text, int color, Object style) {
        List<Span> spans = new ArrayList<>();
        StringBuilder part = new StringBuilder();
        int now = color;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != '\u00a7' || i + 1 == text.length()) {
                part.append(c);
                continue;
            }
            char code = Character.toLowerCase(text.charAt(++i));
            int next = now, digit = Character.digit(code, 16);
            if (code == 'x' && hex(text, i + 1) >= 0) {
                next = hex(text, i + 1);
                i += 12;
            } else if (digit >= 0) {
                next = COLORS[digit];
            } else if (code == 'r') {
                next = color;
            }
            if (next == now) continue;
            if (!part.isEmpty()) spans.add(new Span(part.toString(), now, style));
            part.setLength(0);
            now = next;
        }
        if (!part.isEmpty()) spans.add(new Span(part.toString(), now, style));
        return spans;
    }

    /** Kolor zapisany jako szesc par: paragraf i cyfra. */
    private static int hex(String text, int from) {
        if (from + 12 > text.length()) return -1;
        int color = 0;
        for (int i = from; i < from + 12; i += 2) {
            int digit = Character.digit(text.charAt(i + 1), 16);
            if (text.charAt(i) != '\u00a7' || digit < 0) return -1;
            color = color << 4 | digit;
        }
        return color;
    }
}
