package art.arcane.auram.ui.motion;

import net.minecraft.client.Minecraft;

public final class ScrollMotion {
    private ScrollMotion() {}

    public static double advance(double current, double target, double smoothness) {
        if (smoothness <= 0 || Math.abs(current - target) < 0.01) return target;
        double elapsedTicks = Math.max(0, Minecraft.getInstance().getDeltaFrameTime());
        return target + (current - target) * Math.pow(smoothness, elapsedTicks);
    }
}
