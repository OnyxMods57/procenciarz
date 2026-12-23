package ykkxz.procenciarz.core;

import java.util.List;

/** To, co widac w opisie przedmiotu. */
public record Item(Line name, List<Line> enchants, List<Line> lore, boolean vanishing) {}
