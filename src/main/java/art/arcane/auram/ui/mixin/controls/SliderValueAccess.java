package art.arcane.auram.ui.mixin.controls;

import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSliderButton.class)
public interface SliderValueAccess {
    @Accessor("value")
    double auram$position();
}
