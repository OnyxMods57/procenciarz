package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;
import ykkxz.procenciarz.core.Settings.Font;

/** Napis ulozony w liniach: obrazek z liter moda i kawalki, ktore ma narysowac czcionka gry. */
public final class Block {
    /** Czcionka gry. Szerokosc przy skali 1. */
    public interface GameFont {
        int width(Span span);
        /** Znaki z paczki serwera, ktore maja sens tylko w swojej czcionce. */
        boolean custom(Span span);
    }

    public record GameText(Span span, int x, int y, int scale) {}

    private record Piece(Span span, boolean game, boolean strong, double width) {}

    /** Wysokosc duzych liter w czcionce gry. */
    private static final int GAME_CAP = 7;

    public final int width, height;
    /** Miejsce na cien dookola obrazka. */
    public final int pad;
    /** Null, gdy wszystko rysuje czcionka gry. */
    public final int[] pixels;
    public final List<GameText> gameTexts = new ArrayList<>();

    public Block(List<Line> lines, Settings s, double px, GameFont game) {
        Letters letters = Letters.get();
        boolean modern = s.font.value == Font.MODERN;
        double capShare = letters.cap / letters.size;
        List<List<Piece>> rows = new ArrayList<>();
        double widest = 0;
        for (Line line : lines) {
            double size = size(line, px);
            List<Piece> row = split(line, modern, size, gameScale(size * capShare), letters, game);
            rows.add(row);
            widest = Math.max(widest, width(row));
        }
        width = (int) Math.ceil(widest);
        pad = (int) Math.ceil(px * 0.3) + 1;
        int[] baselines = new int[rows.size()];
        double top = 0;
        for (int i = 0; i < baselines.length; i++) {
            double size = size(lines.get(i), px), cap = size * capShare;
            double tall = size * 1.32;
            if (!modern) {
                cap = GAME_CAP * gameScale(cap);
                tall = cap * 10 / GAME_CAP;
            }
            baselines[i] = (int) Math.round(top + (tall + cap) / 2);
            top += tall;
        }
        height = (int) Math.ceil(top);

        Picture picture = null;
        for (int i = 0; i < baselines.length; i++) {
            double size = size(lines.get(i), px);
            int scale = gameScale(size * capShare);
            double x = Math.round((width - width(rows.get(i))) * Place.share(s.align.value));
            for (Piece piece : rows.get(i)) {
                if (piece.game()) {
                    gameTexts.add(new GameText(piece.span(), (int) Math.round(x), baselines[i] - GAME_CAP * scale, scale));
                } else {
                    if (picture == null) picture = new Picture(width + 2 * pad, height + 2 * pad);
                    int color = piece.span().color() == Span.NONE ? 0xFFFFFF : piece.span().color();
                    picture.text(letters, piece.span().text(), piece.strong(), x + pad, baselines[i] + pad, size, color);
                }
                x += piece.width();
            }
        }
        pixels = picture == null ? null : picture.pixels(s.shadow.value, px);
    }

    private static double size(Line line, double px) {
        return line.big() ? px * 1.7 : px;
    }

    private static int gameScale(double cap) {
        return Math.max(1, (int) Math.round(cap / GAME_CAP));
    }

    private static double width(List<Piece> row) {
        return row.stream().mapToDouble(Piece::width).sum();
    }

    private static List<Piece> split(Line line, boolean modern, double size, int scale, Letters letters, GameFont game) {
        List<Piece> row = new ArrayList<>();
        String all = line.text();
        // Slowo z liter dwoch czcionek wygladaloby zle, wiec wtedy cala linia idzie do gry. Ozdobniki moga isc osobno.
        boolean gameLine = !modern || all.chars().anyMatch(c -> Character.isLetter(c) && !letters.has((char) c));
        boolean[] strong = Percents.marks(all);
        int offset = 0;
        for (Span span : line.spans()) {
            String text = span.text();
            if (gameLine || game.custom(span)) {
                row.add(new Piece(span, true, false, game.width(span) * scale));
            } else {
                for (int from = 0, to; from < text.length(); from = to) {
                    boolean has = letters.has(text.charAt(from)), bold = has && (line.big() || strong[offset + from]);
                    for (to = from + 1; to < text.length(); to++) {
                        boolean next = letters.has(text.charAt(to));
                        if (next != has || (next && (line.big() || strong[offset + to])) != bold) break;
                    }
                    Span part = span.with(text.substring(from, to));
                    row.add(new Piece(part, !has, bold, has ? letters.width(part.text(), bold, size) : game.width(part) * scale));
                }
            }
            offset += text.length();
        }
        return row;
    }
}
