package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/** Ksztalty, ikony i litery dla jednej skali okna. Pliki robi narzedzia/grafiki.py. */
final class Atlas {
    static final int MAX_SCALE = 7;

    enum Type { TITLE, TEXT, STRONG, SMALL }

    record Sprite(int x, int y, int w, int h) {}

    record Glyph(Sprite image, int dx, int dy, float advance) {}

    private static final Map<Integer, Atlas> LOADED = new HashMap<>();

    final ResourceLocation texture;
    final int width, height;
    private final Map<String, Sprite> sprites = new HashMap<>();
    private final Map<Type, Map<Integer, Glyph>> glyphs = new EnumMap<>(Type.class);
    private final Map<Type, Integer> capHeights = new EnumMap<>(Type.class);

    static Atlas of(int scale) {
        return LOADED.computeIfAbsent(scale, Atlas::new);
    }

    private Atlas(int scale) {
        String name = "ui_" + scale;
        try (InputStream image = open(name + ".png");
             BufferedReader table = new BufferedReader(new InputStreamReader(open(name + ".txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = table.readLine()) != null; ) read(line.split(" "));
            NativeImage pixels = NativeImage.read(image);
            width = pixels.getWidth();
            height = pixels.getHeight();
            texture = ResourceLocation.fromNamespaceAndPath("procenciarz", name);
            Minecraft.getInstance().getTextureManager().register(texture, Textures.create(name, pixels));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    Sprite sprite(String name) {
        return sprites.get(name);
    }

    Glyph glyph(Type type, char c) {
        Map<Integer, Glyph> all = glyphs.get(type);
        Glyph glyph = all.get((int) c);
        return glyph != null ? glyph : all.get((int) '?');
    }

    int capHeight(Type type) {
        return capHeights.get(type);
    }

    private void read(String[] p) {
        switch (p[0]) {
            case "sprite" -> sprites.put(p[1], area(p, 2));
            case "style" -> capHeights.put(Type.valueOf(p[1]), Integer.parseInt(p[2]));
            case "glyph" -> glyphs.computeIfAbsent(Type.valueOf(p[1]), t -> new HashMap<>()).put(Integer.parseInt(p[2]),
                new Glyph(area(p, 3), Integer.parseInt(p[7]), Integer.parseInt(p[8]), Float.parseFloat(p[9])));
            default -> throw new IllegalArgumentException(p[0]);
        }
    }

    private static Sprite area(String[] p, int i) {
        return new Sprite(Integer.parseInt(p[i]), Integer.parseInt(p[i + 1]), Integer.parseInt(p[i + 2]), Integer.parseInt(p[i + 3]));
    }

    private static InputStream open(String file) throws IOException {
        InputStream in = Atlas.class.getResourceAsStream("/assets/procenciarz/" + file);
        if (in == null) throw new IOException("Brak pliku " + file);
        return in;
    }
}
