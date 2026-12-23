package ykkxz.procenciarz.core;

import ykkxz.procenciarz.core.Letters.Letter;

/** Rysuje litery w pamieci: napis i cien trafiaja potem do gry jako jeden obrazek. */
final class Picture {
    private final int w, h;
    private final float[] cover;
    private final int[] colors;

    Picture(int w, int h) {
        this.w = w;
        this.h = h;
        cover = new float[w * h];
        colors = new int[w * h];
    }

    void text(Letters letters, String text, boolean strong, double x, double baseline, double px, int color) {
        double scale = px / letters.size;
        for (int i = 0; i < text.length(); i++) {
            Letter letter = letters.of(text.charAt(i), strong);
            if (letter.w() > 0) letter(letter, x + letter.dx() * scale, baseline + letter.dy() * scale, scale, color);
            x += letter.advance() * scale;
        }
    }

    /** Kazdy piksel to srednia z kawalka duzej litery, ktory pod nim lezy. */
    private void letter(Letter letter, double left, double top, double scale, int color) {
        int x1 = Math.min(w, (int) Math.ceil(left + letter.w() * scale)), y1 = Math.min(h, (int) Math.ceil(top + letter.h() * scale));
        for (int y = Math.max(0, (int) Math.floor(top)); y < y1; y++) {
            for (int x = Math.max(0, (int) Math.floor(left)); x < x1; x++) {
                float value = average(letter, (x - left) / scale, (y - top) / scale, 1 / scale);
                if (value <= 0) continue;
                int at = y * w + x;
                if (value > cover[at]) colors[at] = color;
                cover[at] = Math.min(1, cover[at] + value);
            }
        }
    }

    private static float average(Letter letter, double u, double v, double step) {
        double sum = 0;
        int u1 = (int) Math.min(letter.w(), Math.ceil(u + step)), v1 = (int) Math.min(letter.h(), Math.ceil(v + step));
        for (int y = Math.max(0, (int) Math.floor(v)); y < v1; y++) {
            double tall = Math.min(v + step, y + 1) - Math.max(v, y);
            for (int x = Math.max(0, (int) Math.floor(u)); x < u1; x++) {
                sum += (letter.pixels()[y * letter.w() + x] & 255) * tall * (Math.min(u + step, x + 1) - Math.max(u, x));
            }
        }
        return (float) (sum / (step * step * 255));
    }

    /** Gotowe piksele ARGB z cieniem pod literami. */
    int[] pixels(Settings.Shadow shadow, double px) {
        float[] dark = new float[w * h];
        int down = 0;
        if (shadow != Settings.Shadow.NONE) {
            boolean outline = shadow == Settings.Shadow.OUTLINE;
            int radius = Math.max(1, (int) Math.round(px * (outline ? 0.035 : 0.06)));
            float gain = outline ? 7f : 2.3f, most = outline ? 0.95f : 0.8f;
            dark = blur(blur(cover, radius), radius);
            for (int i = 0; i < dark.length; i++) dark[i] = Math.min(1, dark[i] * gain) * most;
            if (!outline) down = Math.max(1, (int) Math.round(px * 0.04));
        }
        int[] out = new int[w * h];
        for (int i = 0; i < out.length; i++) {
            float text = cover[i], under = i >= down * w ? dark[i - down * w] : 0, all = text + under * (1 - text);
            if (all < 0.004f) continue;
            int color = Math.round(all * 255) << 24;
            for (int shift = 0; shift < 24; shift += 8) color |= Math.round((colors[i] >> shift & 255) * text / all) << shift;
            out[i] = color;
        }
        return out;
    }

    private float[] blur(float[] from, int radius) {
        float[] wide = new float[from.length], out = new float[from.length];
        for (int y = 0; y < h; y++) slide(from, wide, y * w, 1, w, radius);
        for (int x = 0; x < w; x++) slide(wide, out, x, w, h, radius);
        return out;
    }

    private static void slide(float[] from, float[] to, int start, int step, int count, int radius) {
        double sum = 0;
        for (int i = 0; i < Math.min(radius, count); i++) sum += from[start + i * step];
        for (int i = 0; i < count; i++) {
            if (i + radius < count) sum += from[start + (i + radius) * step];
            if (i - radius - 1 >= 0) sum -= from[start + (i - radius - 1) * step];
            to[start + i * step] = (float) Math.max(0, sum / (2 * radius + 1));
        }
    }
}
