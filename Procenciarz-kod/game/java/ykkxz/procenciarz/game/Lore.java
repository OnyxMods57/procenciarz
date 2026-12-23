package ykkxz.procenciarz.game;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import ykkxz.procenciarz.core.Item;
import ykkxz.procenciarz.core.Legacy;
import ykkxz.procenciarz.core.Line;
import ykkxz.procenciarz.core.Span;

/** Czyta opis przedmiotu. */
final class Lore {
    private Lore() {}

    static Item read(ItemStack stack) {
        Component name = Component.empty().append(stack.getHoverName()).withStyle(stack.getRarity().color());
        List<Object2IntMap.Entry<Holder<Enchantment>>> found = new ArrayList<>(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet());
        // Klatwa znikania ma osobne ustawienie.
        boolean vanishing = found.removeIf(e -> e.getKey().is(Enchantments.VANISHING_CURSE));
        List<Component> enchants = new ArrayList<>();
        found.stream().sorted(Comparator.comparingInt((Object2IntMap.Entry<Holder<Enchantment>> e) -> -e.getIntValue())
            .thenComparing(e -> e.getKey().getRegisteredName())).forEach(e -> enchants.add(Enchantment.getFullname(e.getKey(), e.getIntValue())));
        return new Item(line(name), lines(enchants), lines(stack.getOrDefault(DataComponents.LORE, ItemLore.EMPTY).styledLines()), vanishing);
    }

    private static List<Line> lines(List<Component> texts) {
        return texts.stream().map(Lore::line).toList();
    }

    private static Line line(Component text) {
        List<Span> spans = new ArrayList<>();
        text.visit((style, part) -> {
            spans.addAll(Legacy.split(part, style.getColor() == null ? Span.NONE : style.getColor().getValue(), style));
            return Optional.empty();
        }, Style.EMPTY);
        return new Line(spans);
    }
}
