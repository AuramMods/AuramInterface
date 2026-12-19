package art.arcane.auram.ui.mixin.controls;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MacCursorFocusMixin {
    @Unique private boolean auram$refreshCapturedCursor;

    @Inject(method = "setWindowActive", at = @At("TAIL"))
    private void auram$onWindowFocus(boolean active, CallbackInfo callback) {
        Minecraft client = (Minecraft) (Object) this;
        auram$refreshCapturedCursor = Minecraft.ON_OSX && active && client.player != null;
    }

    @Inject(method = "runTick", at = @At("HEAD"))
    private void auram$refreshCursorAfterFocus(CallbackInfo callback) {
        if (!auram$refreshCapturedCursor) return;
        Minecraft client = (Minecraft) (Object) this;
        if (client.player == null) {
            auram$refreshCapturedCursor = false;
            return;
        }
        if (client.screen != null || client.getOverlay() != null || !client.mouseHandler.isMouseGrabbed()) return;

        auram$refreshCapturedCursor = false;
        long window = client.getWindow().getWindow();
        if (GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR) != GLFW.GLFW_CURSOR_DISABLED) return;
        client.mouseHandler.setIgnoreFirstMove();
        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
        GLFW.glfwSetInputMode(window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_DISABLED);
    }
}
