package ykkxz.procenciarz.game.mixin;

import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ykkxz.procenciarz.game.Names;

@Mixin(ClientLanguage.class)
abstract class ClientLanguageMixin {
    @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
    private void procenciarz$name(String key, String fallback, CallbackInfoReturnable<String> cir) {
        String name = Names.of(key);
        if (name != null) cir.setReturnValue(name);
    }

    @Inject(method = "has", at = @At("HEAD"), cancellable = true)
    private void procenciarz$has(String key, CallbackInfoReturnable<Boolean> cir) {
        if (Names.of(key) != null) cir.setReturnValue(true);
    }
}
