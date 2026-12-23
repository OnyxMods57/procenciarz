package ykkxz.procenciarz.game;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

abstract class InputScreen extends Screen {
    InputScreen(Component title) {
        super(title);
    }

    abstract boolean click(double x, double y, int button);

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return click(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (Keys.OPEN.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
}
