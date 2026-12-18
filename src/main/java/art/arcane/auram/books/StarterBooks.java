package art.arcane.auram.books;

import art.arcane.auram.ui.AuramInterface;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AuramInterface.MODID)
public final class StarterBooks {
    private static final ResourceLocation LOGICRAFT_GUIDE = new ResourceLocation("ggunz", "recipe/recipe");

    private StarterBooks() {}

    @SubscribeEvent
    public static void suppressLogicraftTickGrant(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.server.getFunctions().get(LOGICRAFT_GUIDE).isPresent()) {
            player.addTag("recipeggiven");
        }
    }
}
