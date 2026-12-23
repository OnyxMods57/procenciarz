package ykkxz.procenciarz.game;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;

final class Textures {
    private Textures() {}

    static AbstractTexture create(String name, NativeImage image) {
        return new DynamicTexture(() -> name, image);
    }
}
