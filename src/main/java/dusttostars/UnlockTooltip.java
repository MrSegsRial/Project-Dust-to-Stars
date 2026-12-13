package dusttostars;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = DustToStars.ID, value = Side.CLIENT)
public final class UnlockTooltip {
    @SubscribeEvent
    public static void describe(ItemTooltipEvent event) {
        ResourceLocation id = event.getItemStack().getItem().getRegistryName();
        if (id == null || !DustToStars.ID.equals(id.getNamespace())) return;
        Research.Job tech = Technology.required(id.getPath());
        if (tech != null) event.getToolTip().add("§bRequires research: " + tech.title);
    }
}
