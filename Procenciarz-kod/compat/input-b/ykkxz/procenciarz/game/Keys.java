package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;

public final class Keys {
    public static final KeyMapping OPEN = new KeyMapping(Names.KEY, InputConstants.KEY_U,
        KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("procenciarz", "main")));

    private Keys() {}
}
