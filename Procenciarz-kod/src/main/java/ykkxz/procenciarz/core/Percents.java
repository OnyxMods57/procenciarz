package ykkxz.procenciarz.core;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Szuka procentow i linii z obrazeniami, niezaleznie od polskich znakow i ozdobnych liter. */
public final class Percents {
    private static final Pattern NUMBER = Pattern.compile("(\\d{1,5}(?:[.,]\\d+)?)\\s*[%\uff05]");
    private static final String FANCY = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21\u028f\u1d22";
    private static final String PLAIN = "abcdefghijklmnopqrstuvwyz";
    private static final List<String> DAMAGE = List.of("obraz", "damage", "dmg");
    private static final List<String> BONUS = List.of("dodatk", "zwieksz", "wieksz", "bonus", "extra", "additional", "increas");
    private static final List<String> DEFENSE = List.of("redukc", "mniej", "zmniejsz", "ochron", "odporn", "reduc", "less", "resist", "protect");

    private Percents() {}

    /** Pierwszy procent w tekscie. */
    public static OptionalDouble of(String text) {
        Matcher m = NUMBER.matcher(text);
        return m.find() ? OptionalDouble.of(Double.parseDouble(m.group(1).replace(',', '.'))) : OptionalDouble.empty();
    }

    /** Ktore znaki naleza do procentow, razem ze znakiem plus lub minus. */
    static boolean[] marks(String text) {
        boolean[] marks = new boolean[text.length()];
        Matcher m = NUMBER.matcher(text);
        while (m.find()) {
            boolean sign = m.start() > 0 && "+-".indexOf(text.charAt(m.start() - 1)) >= 0;
            Arrays.fill(marks, m.start() - (sign ? 1 : 0), m.end(), true);
        }
        return marks;
    }

    /** Linie z procentem obrazen. Jesli sa wsrod nich dodatkowe obrazenia, to tylko one. */
    public static List<Line> damage(List<Line> lore) {
        List<Line> all = lore.stream().filter(line -> of(line.text()).isPresent()).filter(line -> {
            String text = simplify(line.text());
            return has(text, DAMAGE) && !has(text, DEFENSE);
        }).toList();
        List<Line> bonus = all.stream().filter(line -> has(simplify(line.text()), BONUS)).toList();
        return bonus.isEmpty() ? all : bonus;
    }

    public static OptionalDouble strongest(List<Line> lines) {
        return lines.stream().map(line -> of(line.text())).filter(OptionalDouble::isPresent).mapToDouble(OptionalDouble::getAsDouble).max();
    }

    public static String format(double percent) {
        String text = String.format(Locale.ROOT, "%.2f", percent).replaceAll("\\.?0+$", "");
        return text.replace('.', ',') + "%";
    }

    static String simplify(String text) {
        StringBuilder plain = new StringBuilder();
        for (char c : Normalizer.normalize(text, Normalizer.Form.NFKD).toCharArray()) {
            int fancy = FANCY.indexOf(c);
            if (fancy >= 0) plain.append(PLAIN.charAt(fancy));
            else if (c == '\u0142' || c == '\u0141' || c == '\u1d0c') plain.append('l');
            else if (Character.getType(c) != Character.NON_SPACING_MARK) plain.append(Character.toLowerCase(c));
        }
        return plain.toString();
    }

    private static boolean has(String text, List<String> words) {
        return words.stream().anyMatch(text::contains);
    }
}
