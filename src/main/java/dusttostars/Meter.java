package dusttostars;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class Meter extends Block {
    static Meter electric, data;

    static class Grid extends Meter implements PowerGrid.Connector {
        Grid(String id) {
            super(id);
        }
    }

    Meter(String id) {
        super(Material.IRON);
        setHardness(3);
        setTranslationKey("dusttostars." + id);
        setRegistryName(DustToStars.ID, id);
        setCreativeTab(DustToStars.TAB);
    }

    @Override
    public boolean onBlockActivated(
            World w,
            BlockPos p,
            IBlockState s,
            EntityPlayer user,
            EnumHand h,
            EnumFacing side,
            float x,
            float y,
            float z) {
        if (!w.isRemote) user.openGui(DustToStars.instance, 14, w, p.getX(), p.getY(), p.getZ());
        return true;
    }

    static class Menu extends TelemetryMenu {
        final World w;
        final BlockPos p;
        final boolean compute;
        long next = Long.MIN_VALUE;

        Menu(World w, BlockPos p) {
            this.w = w;
            this.p = p;
            compute = w.getBlockState(p).getBlock() == data;
        }

        public boolean canInteractWith(EntityPlayer user) {
            return user.world == w
                    && w.isBlockLoaded(p)
                    && user.getDistanceSqToCenter(p) <= 64
                    && w.getBlockState(p).getBlock() == (compute ? data : electric);
        }

        public void detectAndSendChanges() {
            if (w.isRemote || !w.isBlockLoaded(p) || w.getTotalWorldTime() < next) return;
            next = w.getTotalWorldTime() + 10;
            if (compute) FactoryWorld.bus(w).inspect(w, p, this);
            else FactoryWorld.grid(w).inspect(w, p, this);
        }
    }
}
