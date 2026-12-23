package ykkxz.procenciarz.game;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

abstract class InputScreen extends Screen {
    InputScreen(Component title) {
        super(title);
    }

    abstract boolean click(double x, double y, int button);

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return click(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scancode, int modifiers) {
        if (Keys.OPEN.matches(key, scancode)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scancode, modifiers);
    }
}
