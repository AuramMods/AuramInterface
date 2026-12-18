package art.arcane.auram.ui.mixin.menu;

import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftblibrary.ui.Widget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BaseScreen.class, remap = false)
public interface FtbScreenFocusAccess {
    @Accessor("focusedWidget")
    Widget auram$getFocusedWidget();
}
