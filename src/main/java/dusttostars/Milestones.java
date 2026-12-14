package dusttostars;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class Milestones {
    static void award(Player player, String id) {
        if (player instanceof ServerPlayer owner) {
            var advancement = owner.server.getAdvancements().getAdvancement(DustToStars.id(id));
            if (advancement != null) owner.getAdvancements().award(advancement, "done");
        }
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getCrafting().is(DustToStars.item("steam_revolution_assembly")))
            award(event.getEntity(), "steam_revolution");
    }
}
