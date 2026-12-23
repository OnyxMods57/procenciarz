package ykkxz.procenciarz;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import ykkxz.procenciarz.core.GameVersion;

/** Przycisk ustawien na liscie Mod Menu. */
public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        String name = "ykkxz.procenciarz.game." + GameVersion.module(RunningGame.patch()) + ".SettingsFactory";
        try {
            return (ConfigScreenFactory<?>) Class.forName(name).getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
