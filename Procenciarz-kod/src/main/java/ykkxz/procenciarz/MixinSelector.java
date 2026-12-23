package ykkxz.procenciarz;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import ykkxz.procenciarz.core.GameVersion;

/** Wlacza tylko te mixiny, ktore pasuja do uruchomionej wersji gry. */
public final class MixinSelector implements IMixinConfigPlugin {
    @Override
    public List<String> getMixins() {
        return GameVersion.mixins(RunningGame.patch());
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
