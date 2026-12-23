package ykkxz.procenciarz.core;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/** Litery napisu w jednym duzym rozmiarze. Plik robi narzedzia/grafiki.py. */
public final class Letters {
    record Letter(int w, int h, int dx, int dy, float advance, byte[] pixels) {}

    private static Letters loaded;

    final int size;
    final float cap;
    private final List<Map<Character, Letter>> weights = List.of(new HashMap<>(), new HashMap<>());

    public static synchronized Letters get() {
        if (loaded == null) {
            try (InputStream in = Letters.class.getResourceAsStream("/assets/procenciarz/litery.gz")) {
                if (in == null) throw new IOException("Brak pliku litery.gz");
                loaded = new Letters(new DataInputStream(new GZIPInputStream(in, 1 << 16)));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
        return loaded;
    }

    private Letters(DataInputStream in) throws IOException {
        size = in.readUnsignedShort();
        cap = in.readFloat();
        for (int left = in.readInt(); left > 0; left--) {
            Map<Character, Letter> weight = weights.get(in.readUnsignedByte());
            char c = in.readChar();
            int w = in.readUnsignedShort(), h = in.readUnsignedShort(), dx = in.readShort(), dy = in.readShort();
            weight.put(c, new Letter(w, h, dx, dy, in.readFloat(), in.readNBytes(w * h)));
        }
    }

    boolean has(char c) {
        return weights.get(0).containsKey(c);
    }

    Letter of(char c, boolean strong) {
        return weights.get(strong ? 1 : 0).get(c);
    }

    double width(String text, boolean strong, double px) {
        double sum = 0;
        for (int i = 0; i < text.length(); i++) sum += of(text.charAt(i), strong).advance();
        return sum * px / size;
    }
}
