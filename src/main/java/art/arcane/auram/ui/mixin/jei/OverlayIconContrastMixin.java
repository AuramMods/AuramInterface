package art.arcane.auram.ui.mixin.jei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Pseudo
@Mixin(targets = "mezz.jei.common.gui.elements.DrawableSprite", remap = false)
abstract class OverlayIconContrastMixin {
    @Unique private static final Set<ResourceLocation> AURAM$OVERLAY_ICONS = Set.of(
            ResourceLocation.fromNamespaceAndPath("jei", "icons/bookmark_button_disabled"),
            ResourceLocation.fromNamespaceAndPath("jei", "icons/bookmark_button_enabled"),
            ResourceLocation.fromNamespaceAndPath("jei", "icons/history_button_disabled"),
            ResourceLocation.fromNamespaceAndPath("jei", "icons/history_button_enabled"));
    @Unique private static final float AURAM$ICON_BRIGHTNESS = 1.65F;
    @Shadow @Final private ResourceLocation location;

    @WrapOperation(method = "draw(Lnet/minecraft/client/gui/GuiGraphics;IIIIII)V", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/Tesselator;end()V", remap = true))
    private void auram$drawOverlayIcon(Tesselator batch, Operation<Void> draw) {
        ShaderInstance current = RenderSystem.getShader();
        if (!AURAM$OVERLAY_ICONS.contains(location) || current == null
                || !"darkmodeeverywhere:dark_position_tex".equals(current.getName())) {
            draw.call(batch);
            return;
        }
        ShaderInstance vanilla = Minecraft.getInstance().gameRenderer.getShader("position_tex");
        if (vanilla == null) {
            draw.call(batch);
            return;
        }
        float[] tint = RenderSystem.getShaderColor();
        float red = tint[0], green = tint[1], blue = tint[2], alpha = tint[3];
        try {
            RenderSystem.setShader(() -> vanilla);
            RenderSystem.setShaderColor(red * AURAM$ICON_BRIGHTNESS, green * AURAM$ICON_BRIGHTNESS,
                    blue * AURAM$ICON_BRIGHTNESS, alpha);
            draw.call(batch);
        } finally {
            RenderSystem.setShaderColor(red, green, blue, alpha);
            RenderSystem.setShader(() -> current);
        }
    }
}
