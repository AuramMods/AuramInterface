package art.arcane.auram.ui.mixin.darkmodeeverywhere;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.buuz135.darkmodeeverywhere.ClientProxy", remap = false)
abstract class HideThemeButtonMixin {
    @Inject(method = "openGui(Lnet/minecraftforge/client/event/ScreenEvent$Init;)V", at = @At("HEAD"), cancellable = true)
    private void auram$skipThemeButton(CallbackInfo callback) {
        callback.cancel();
    }
}
