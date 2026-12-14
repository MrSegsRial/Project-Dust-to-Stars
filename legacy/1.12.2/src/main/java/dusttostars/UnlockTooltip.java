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
        String rate =
                transfer(
                        id.getPath(),
                        net.minecraft.block.Block.getBlockFromItem(event.getItemStack().getItem()));
        if (rate != null) event.getToolTip().add("§7Transfer: " + rate);
        if (id.getPath().equals("oil_reserve_sensor"))
            event.getToolTip().add("§7Survey buried oil from the surface • 64 blocks");
        Research.Job tech = Technology.required(id.getPath());
        if (tech != null) event.getToolTip().add("§bRequires research: " + tech.title);
    }

    static String transfer(String path, net.minecraft.block.Block block) {

        String rate = null;
        if (block instanceof PowerGrid.Cable)
            rate = ((PowerGrid.Cable) block).watts() + " W per segment";
        else if (path.equals("mechanical_conveyor")) rate = "16 items/s";
        else if (path.equals("primitive_data_cable")) rate = "Drive-limited (B/s), no cable cap";
        else if (path.equals("steel_fluid_pipe") || path.equals("bronze_pipe"))
            rate = "Endpoint-limited (mB/s), no pipe cap";
        else if (path.endsWith("item_pipe")
                || path.endsWith("insertion_pipe")
                || path.endsWith("extraction_pipe")
                || path.equals("item_filter")
                || path.equals("industrial_filter_pipe")) {
            boolean industrial = path.startsWith("industrial_");
            rate =
                    path.endsWith("extraction_pipe")
                                    || path.equals("item_filter")
                                    || path.equals("industrial_filter_pipe")
                            ? (industrial ? 32 : 16) + " items/s extracting"
                            : "Per extractor: 16 primitive / 32 industrial items/s";
        }
        return rate;
    }
}
