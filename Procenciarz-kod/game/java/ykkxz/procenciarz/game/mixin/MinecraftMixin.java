package ykkxz.procenciarz.game.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ykkxz.procenciarz.game.Procenciarz;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void procenciarz$tick(CallbackInfo ci) {
        Procenciarz.tick((Minecraft) (Object) this);
    }
}
