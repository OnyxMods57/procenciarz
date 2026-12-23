package ykkxz.procenciarz.core;

import java.util.ArrayList;
import java.util.List;

/** Ktory kod pasuje do wersji 1.21.x. */
public final class GameVersion {
    private GameVersion() {}

    public static String module(int patch) {
        if (patch <= 1) return "mc1_21_1";
        if (patch <= 3) return "mc1_21_3";
        if (patch <= 5) return "mc1_21_" + patch;
        if (patch <= 8) return "mc1_21_8";
        if (patch <= 10) return "mc1_21_10";
        return "mc1_21_11";
    }

    public static List<String> mixins(int patch) {
        List<String> names = new ArrayList<>(List.of("MinecraftMixin", "OptionsMixin", "ClientLanguageMixin", "GuiMixin"));
        // Do 1.21.8 kategorie klawiszy trzeba dopisac recznie.
        if (patch <= 8) names.add("KeyMappingAccessor");
        return names.stream().map(name -> module(patch) + "." + name).toList();
    }
}
