package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import ykkxz.procenciarz.game.mixin.KeyMappingAccessor;

public final class Keys {
    public static final KeyMapping OPEN = create();

    private Keys() {}

    private static KeyMapping create() {
        Map<String, Integer> order = KeyMappingAccessor.procenciarz$categories();
        order.putIfAbsent(Names.CATEGORY, Collections.max(order.values()) + 1);
        return new KeyMapping(Names.KEY, InputConstants.KEY_U, Names.CATEGORY);
    }
}
