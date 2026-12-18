package art.arcane.auram.client.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

import java.util.function.Predicate;

public final class MenuServices {
    private static Predicate<Level> zero = level -> false;
    private static Predicate<Minecraft> resume = client -> false;
    private static MenuMap map;

    private MenuServices() {}

    public static void install(Predicate<Level> inZero, Predicate<Minecraft> resumePicker, MenuMap provider) {
        zero = inZero;
        resume = resumePicker;
        map = provider;
    }

    static boolean inZero(Level level) {
        return zero.test(level);
    }

    static boolean resumePicker(Minecraft client) {
        return resume.test(client);
    }

    static MenuMap map() {
        return map;
    }
}
