package art.arcane.auram.client.menu;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

public interface MenuMap {
    boolean available(LocalPlayer player);
    boolean restricted(Screen screen, LocalPlayer player);
    boolean matches(Screen screen);
    void open();
    boolean exitClaimMode(Screen screen);
    Snapshot snapshot(LocalPlayer player, double x, double z, int width, int height);

    record Snapshot(MapMenuView view, int columns, int rows, int[] pixels) {}
}
