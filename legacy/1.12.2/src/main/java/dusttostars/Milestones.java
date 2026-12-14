package dusttostars;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class Milestones {
    static void grant(EntityPlayer player, String name) {
        if (!(player instanceof EntityPlayerMP)) return;
        EntityPlayerMP owner = (EntityPlayerMP) player;
        Advancement a =
                owner.getServerWorld()
                        .getAdvancementManager()
                        .getAdvancement(new ResourceLocation(DustToStars.ID, name));
        if (a != null) owner.getAdvancements().grantCriterion(a, "done");
    }

    @SubscribeEvent
    public static void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (new ResourceLocation(DustToStars.ID, "steam_revolution_assembly")
                .equals(event.crafting.getItem().getRegistryName()))
            grant(event.player, "steam_revolution");
    }

    static void operate(World w, BlockPos p, EntityLivingBase user) {
        if (w.isRemote || !(user instanceof EntityPlayerMP)) return;
        TileEntity t = w.getTileEntity(p);
        if (t instanceof Station) {
            Station station = (Station) t;
            if (!user.getUniqueID().equals(station.operator)) {
                station.operator = user.getUniqueID();
                station.awarded = 0;
                station.markDirty();
            }
        }
    }

    public abstract static class Station extends TileEntity {
        private UUID operator;
        private int awarded;

        void complete(String name, int flag) {
            if (operator == null || (awarded & flag) != 0) return;
            EntityPlayer player = world.getPlayerEntityByUUID(operator);
            if (player == null) return;
            grant(player, name);
            awarded |= flag;
            markDirty();
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            if (operator != null) tag.setUniqueId("Operator", operator);
            return super.writeToNBT(tag);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            if (tag.hasUniqueId("Operator")) operator = tag.getUniqueId("Operator");
        }
    }
}
