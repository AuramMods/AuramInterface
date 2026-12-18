package art.arcane.auram.ui.adapt;

import art.arcane.adapt.api.client.AdaptClientApi;
import art.arcane.adapt.api.client.UiAppearance;
import art.arcane.auram.ui.AuramInterface;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Set;

@Mod.EventBusSubscriber(modid = AuramInterface.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BookAppearance {
    private static final Set<String> FLAT_CHROME = Set.of("panel", "button", "button_primary", "button_destructive",
            "tile", "tooltip", "field", "chip", "spine", "check");

    private BookAppearance() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("adapt")) {
            event.enqueueWork(() -> {
                AdaptClientApi.appearance(new UiAppearance(name -> !FLAT_CHROME.contains(name), AdaptDarkPalette::text));
                AdaptClientApi.bookBodyTextScale(0.8);
            });
        }
    }
}
