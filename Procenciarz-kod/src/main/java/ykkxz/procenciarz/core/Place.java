package ykkxz.procenciarz.core;

import ykkxz.procenciarz.core.Settings.Align;

/** Przelicza zapisana pozycje na piksele ekranu i z powrotem. */
public final class Place {
    private Place() {}

    /** Lewa krawedz bloku o podanej szerokosci. Blok zawsze miesci sie na ekranie. */
    public static int left(Settings s, int screen, int width) {
        double anchor = (double) s.x.get() / Settings.FULL * screen;
        return fit((int) Math.round(anchor - width * share(s.align.value)), screen, width);
    }

    public static int top(Settings s, int screen, int height) {
        return fit((int) Math.round((double) s.y.get() / Settings.FULL * screen), screen, height);
    }

    public static void move(Settings s, int left, int top, int screenW, int screenH, int width, int height) {
        double anchor = fit(left, screenW, width) + width * share(s.align.value);
        s.x.set((int) Math.round(anchor / screenW * Settings.FULL));
        s.y.set((int) Math.round((double) fit(top, screenH, height) / screenH * Settings.FULL));
    }

    /** Przyciaga srodek bloku do srodka ekranu, jesli jest blisko. */
    public static int snap(int start, int screen, int length, int reach) {
        int centered = (screen - length) / 2;
        return Math.abs(start - centered) <= reach ? centered : start;
    }

    public static double share(Align align) {
        return switch (align) {
            case LEFT -> 0;
            case CENTER -> 0.5;
            case RIGHT -> 1;
        };
    }

    private static int fit(int start, int screen, int length) {
        return Math.max(0, Math.min(start, screen - length));
    }
}
