package ykkxz.procenciarz.game;

/** Nazwy w menu sterowania. */
public final class Names {
    public static final String KEY = "key.procenciarz.open";
    public static final String CATEGORY = "key.category.procenciarz.main";

    private Names() {}

    public static String of(String key) {
        return switch (key) {
            case KEY -> "Ustawienia Procenciarza";
            case CATEGORY -> "Procenciarz";
            default -> null;
        };
    }
}
