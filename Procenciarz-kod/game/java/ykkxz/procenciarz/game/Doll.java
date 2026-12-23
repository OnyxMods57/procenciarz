package ykkxz.procenciarz.game;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;

/** Postac z twoim skinem do podgladu. Nie ma jej w swiecie. */
final class Doll extends RemotePlayer {
    private Doll(ClientLevel level, GameProfile profile) {
        super(level, profile);
    }

    /** Null w menu glownym, bo tam nie ma swiata. */
    static Doll create(EquipmentSlot slot, ItemStack item) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return null;
        Doll doll = new Doll(mc.level, mc.player.getGameProfile());
        doll.setItemSlot(slot, item);
        return doll;
    }

    /** Rysuje w pikselach ekranu, z glowa zwrocona do kursora. Size to wysokosc jednego bloku. */
    void draw(GuiGraphics g, int left, int top, int right, int bottom, double size, double centerY, int mouseX, int mouseY) {
        double gui = Minecraft.getInstance().getWindow().getGuiScale();
        tickCount = Minecraft.getInstance().player.tickCount;
        float down = (float) ((centerY - (top + bottom) / 2.0) / size);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, (int) Math.ceil(left / gui), (int) Math.ceil(top / gui), (int) Math.floor(right / gui), (int) Math.floor(bottom / gui),
            (int) Math.round(size / gui), down, mouseX, mouseY, this);
    }

    /** Dzieki temu gra nie rysuje nicku. */
    @Override
    public boolean isInvisibleTo(Player player) {
        return true;
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return true;
    }
}
