package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;

/** Linia HUD-u. Duza to sam procent. */
public record Line(List<Span> spans, boolean big) {
    public Line(List<Span> spans) {
        this(spans, false);
    }

    public static Line of(String text, int color) {
        return new Line(List.of(new Span(text, color)));
    }

    public String text() {
        StringBuilder all = new StringBuilder();
        for (Span span : spans) all.append(span.text());
        return all.toString();
    }

    /** Bez spacji na poczatku i koncu, zeby linia rowno stala w napisie. */
    public Line strip() {
        List<Span> left = new ArrayList<>(spans);
        while (!left.isEmpty() && left.get(0).text().isBlank()) left.remove(0);
        while (!left.isEmpty() && left.get(left.size() - 1).text().isBlank()) left.remove(left.size() - 1);
        if (left.isEmpty()) return new Line(left, big);
        left.set(0, left.get(0).with(left.get(0).text().stripLeading()));
        int last = left.size() - 1;
        left.set(last, left.get(last).with(left.get(last).text().stripTrailing()));
        return new Line(List.copyOf(left), big);
    }

    Line recolor(int color) {
        return new Line(spans.stream().map(s -> new Span(s.text(), color, s.style())).toList(), big);
    }
}
