package ykkxz.procenciarz.game;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import net.minecraft.client.gui.screens.Screen;

/** Otwiera ustawienia z listy Mod Menu. */
public final class SettingsFactory implements ConfigScreenFactory<Screen> {
    public Screen create(Screen parent) {
        return new SettingsScreen(parent);
    }
}
