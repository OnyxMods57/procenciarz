package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** Tlo okna: szlif kamienia jak na ikonie moda. Najjasniejszy jest za postacia, dalej tylko lekko przebija. */
public final class Backdrop {
    /** Wymiary w jednostkach okna. Side to szerokosc paska z boku (0: brak), stage to wysokosc sceny. */
    public record Shape(double w, double h, double side, double stage) {}

    private record Corner(double x, double y, double light) {}

    private record Facet(Corner a, Corner b, Corner c, double area) {
        Facet(Corner a, Corner b, Corner c) {
            this(a, b, c, (b.x - a.x) * (c.y - a.y) - (c.x - a.x) * (b.y - a.y));
        }

        /** Jasnosc w punkcie albo -1 poza trojkatem. */
        double light(double x, double y) {
            double u = ((b.x - x) * (c.y - y) - (c.x - x) * (b.y - y)) / area;
            double v = ((c.x - x) * (a.y - y) - (a.x - x) * (c.y - y)) / area;
            double t = 1 - u - v;
            return u < -1e-9 || v < -1e-9 || t < -1e-9 ? -1 : u * a.light + v * b.light + t * c.light;
        }

        void fill(double[] row, double y, double pixel) {
            double from = Double.MAX_VALUE, to = -Double.MAX_VALUE;
            Corner[] all = {a, b, c, a};
            for (int i = 0; i < 3; i++) {
                Corner p = all[i], q = all[i + 1];
                if (p.y == q.y || y < Math.min(p.y, q.y) || y > Math.max(p.y, q.y)) continue;
                double x = p.x + (q.x - p.x) * (y - p.y) / (q.y - p.y);
                from = Math.min(from, x);
                to = Math.max(to, x);
            }
            for (int i = first(from, pixel); i < last(to, pixel, row.length); i++) row[i] = Math.max(row[i], light((i + 0.5) * pixel, y));
        }
    }

    private record Edge(Corner a, Corner b, double strength) {
        double glow(double x, double y, double pixel) {
            double dx = b.x - a.x, dy = b.y - a.y;
            double t = Math.clamp(((x - a.x) * dx + (y - a.y) * dy) / (dx * dx + dy * dy), 0, 1);
            double away = Math.hypot(x - a.x - dx * t, y - a.y - dy * t);
            return away > SOFT ? 0 : strength * (1 - 0.75 * t) * (Math.max(0, 1 - away / (0.8 * pixel)) + 0.2 * Math.max(0, 1 - away / SOFT));
        }

        void fill(double[] row, double y, double pixel) {
            if (y < Math.min(a.y, b.y) - SOFT || y > Math.max(a.y, b.y) + SOFT) return;
            double from = Math.min(a.x, b.x), to = Math.max(a.x, b.x), dy = b.y - a.y;
            if (Math.abs(dy) > 1e-6) {
                double x = a.x + (b.x - a.x) * (y - a.y) / dy, reach = SOFT * Math.hypot(b.x - a.x, dy) / Math.abs(dy);
                from = Math.max(from, x - reach);
                to = Math.min(to, x + reach);
            }
            for (int i = first(from - SOFT, pixel); i < last(to + SOFT, pixel, row.length); i++) row[i] += glow((i + 0.5) * pixel, y, pixel);
        }
    }

    private static final double RADIUS = 12, SOFT = 1.8;
    /** Jasnosc szlifow po kolei, dobrana jak na ikonie: ciemny srodek, srebrne boki, jeden cieply odblask. */
    private static final double[] STAR = {0.16, 0.50, 0.20, 0.14, 0.10, 0.30, 0.22, 0.40};
    private static final double[] KITE = {0.30, 0.66, 0.34, 0.22, 0.16, 0.24, 0.16, 0.38};

    private final Shape shape;
    private final List<Facet> facets = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final double cx, cy;

    private Backdrop(Shape shape) {
        this.shape = shape;
        cx = shape.side + (shape.w - shape.side) / 2;
        cy = shape.stage * 0.52;
        Corner[] table = new Corner[8], girdle = new Corner[8], far = new Corner[8];
        for (int i = 0; i < 8; i++) {
            table[i] = corner(45 * i + 22.5, 36, 0.03 + 0.05 * STAR[i]);
            girdle[i] = corner(45 * i, 80, STAR[i]);
            far[i] = corner(45 * i + 22.5, 420, KITE[i] * 0.35);
        }
        Corner middle = new Corner(cx, cy, 0.015);
        for (int i = 0; i < 8; i++) {
            int next = (i + 1) % 8;
            facets.add(new Facet(middle, table[i], table[next]));
            facets.add(new Facet(lit(table[i], KITE[i] * 0.5), lit(girdle[next], STAR[next]), lit(table[next], STAR[next] * 0.35)));
            facets.add(new Facet(lit(table[i], KITE[i] * 0.9), lit(girdle[i], KITE[i] * 0.45), far[i]));
            facets.add(new Facet(lit(table[i], KITE[i] * 0.55), far[i], lit(girdle[next], KITE[i] * 0.25)));
            facets.add(new Facet(lit(girdle[next], STAR[next] * 0.5), far[i], lit(far[next], KITE[next] * 0.2)));
            edges.add(new Edge(table[i], table[next], 0.20 + 0.5 * STAR[next]));
            edges.add(new Edge(table[i], girdle[next], 0.10 + 0.5 * STAR[next]));
            edges.add(new Edge(table[i], girdle[i], 0.10 + 0.5 * STAR[i]));
            edges.add(new Edge(table[i], far[i], 0.10 + 0.4 * KITE[i]));
            edges.add(new Edge(girdle[i], far[i], 0.06 + 0.2 * KITE[i]));
            edges.add(new Edge(girdle[next], far[i], 0.06 + 0.2 * KITE[i]));
        }
    }

    private static Corner lit(Corner at, double light) {
        return new Corner(at.x, at.y, light);
    }

    private Corner corner(double degrees, double away, double light) {
        double a = Math.toRadians(degrees);
        return new Corner(cx + Math.cos(a) * away * 1.35, cy - Math.sin(a) * away, light);
    }

    /** Piksele ARGB okna. Unit to liczba pikseli na jednostke. */
    public static int[] paint(Shape shape, int unit) {
        Backdrop b = new Backdrop(shape);
        int w = (int) Math.round(shape.w * unit), h = (int) Math.round(shape.h * unit);
        int[] out = new int[w * h];
        IntStream.range(0, h).parallel().forEach(y -> {
            double[] light = new double[w], glow = new double[w];
            double pixel = 1.0 / unit;
            for (Facet facet : b.facets) facet.fill(light, (y + 0.5) * pixel, pixel);
            for (Edge edge : b.edges) edge.fill(glow, (y + 0.5) * pixel, pixel);
            for (int x = 0; x < w; x++) out[y * w + x] = b.pixel(x, y, unit, light[x], glow[x]);
        });
        return out;
    }

    private static int first(double x, double pixel) {
        return Math.max(0, (int) Math.floor(x / pixel - 0.5));
    }

    private static int last(double x, double pixel, int count) {
        return Math.min(count, (int) Math.ceil(x / pixel + 0.5));
    }

    private int pixel(int px, int py, double unit, double light, double glow) {
        double x = (px + 0.5) / unit, y = (py + 0.5) / unit, pixel = 1 / unit;
        double inside = inside(x, y);
        double cover = Math.clamp(inside * unit + 0.5, 0, 1);
        if (cover == 0) return 0;

        boolean bar = x < shape.side;
        // Scena jest jasna, a pod ustawieniami kamien tylko przebija, zeby tekst byl czytelny.
        double show = bar ? 0.55 : 0.16 + 0.84 * smooth((shape.stage + 4 - y) / 40);
        double spot = bar ? 0 : Math.exp(-(sq((x - cx) / 62) + sq((y - cy) / 44))) * 0.10;
        double down = y / shape.h;
        double r = mix(0.108, 0.062, down), g = mix(0.112, 0.064, down), l = mix(0.130, 0.076, down);
        if (bar) {
            r += 0.036;
            g += 0.037;
            l += 0.040;
        }
        double shine = (light * 0.72 + Math.min(1, glow) * 0.62) * show + spot;
        // Dolny lewy szlif lapie cieple swiatlo, reszta chlodne.
        double warm = smooth((cx - 30 - x) / 60) * smooth((y - cy + 14) / 30) * smooth((shape.stage + 30 - y) / 40) * (bar ? 0.5 : 1);
        r += shine * mix(0.94, 1.18, warm);
        g += shine * mix(0.97, 0.96, warm);
        l += shine * mix(1.07, 0.66, warm);

        if (shape.side > 0) {
            double line = Math.abs(x - shape.side);
            if (line < pixel * 1.01) {
                double shade = x < shape.side ? -0.05 : 0.05 * (1 - down);
                r += shade;
                g += shade;
                l += shade;
            }
        }
        // Krawedz okna lapie swiatlo od gory.
        double rim = Math.clamp(1.25 - inside * unit / Math.max(1, unit / 3), 0, 1) * mix(0.34, 0.09, smooth(down * 1.4)) + Math.max(0, 1 - inside / 5) * mix(0.035, 0, down);
        r += rim;
        g += rim;
        l += rim;
        double noise = (((px * 73856093 ^ py * 19349663) >>> 8 & 255) / 255.0 - 0.5) / 255;
        return (int) Math.round(cover * 255) << 24 | level(r + noise) << 16 | level(g + noise) << 8 | level(l + noise);
    }

    /** Odleglosc od krawedzi okna, dodatnia w srodku. */
    private double inside(double x, double y) {
        double dx = Math.abs(x - shape.w / 2) - shape.w / 2 + RADIUS, dy = Math.abs(y - shape.h / 2) - shape.h / 2 + RADIUS;
        return RADIUS - Math.min(Math.max(dx, dy), 0) - Math.hypot(Math.max(dx, 0), Math.max(dy, 0));
    }

    private static int level(double value) {
        return (int) Math.round(Math.clamp(value, 0, 1) * 255);
    }

    private static double sq(double v) {
        return v * v;
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double smooth(double t) {
        t = Math.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
