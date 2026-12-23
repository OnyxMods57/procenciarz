package ykkxz.procenciarz.game.mixin;

import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ykkxz.procenciarz.game.Keys;

@Mixin(Options.class)
abstract class OptionsMixin {
    @Shadow @Final @Mutable public KeyMapping[] keyMappings;

    // Przed wczytaniem options.txt, zeby zapisany klawisz zostal zapamietany.
    @Inject(method = "load", at = @At("HEAD"))
    private void procenciarz$addKey(CallbackInfo ci) {
        if (Arrays.asList(keyMappings).contains(Keys.OPEN)) return;
        KeyMapping[] all = Arrays.copyOf(keyMappings, keyMappings.length + 1);
        all[all.length - 1] = Keys.OPEN;
        keyMappings = all;
    }
}
