package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

public class SteamTank extends Block {
    SteamTank() {
        super(Material.IRON);
        setRegistryName(DustToStars.ID, "steam_tank_controller");
        setTranslationKey("dusttostars.steam_tank_controller");
        setHardness(3.5F);
        setCreativeTab(DustToStars.TAB);
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TankTile(); }

    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing face, float x, float y, float z) {
        if (world.isRemote) return true;
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TankTile)) return false;
        TankTile controller = (TankTile) tile;
        int size = controller.validateShell();
        player.sendStatusMessage(size == 0
            ? new TextComponentTranslation("dusttostars.tank.incomplete", controller.tank.getFluidAmount())
            : new net.minecraft.util.text.TextComponentString(size+"x"+size+"x"+size+"  "+(controller.tank.getFluid()==null?"Empty":controller.tank.getFluid().getLocalizedName())+"  "+controller.tank.getFluidAmount()+" / "+controller.tank.getCapacity()+" mB"), true);
        return true;
    }

    public static class TankTile extends TileEntity {
        final FluidTank tank = new FluidTank(0) {
            @Override public boolean canFillFluidType(FluidStack fluid) {
                return fluid != null && FluidRegistry.isFluidRegistered(fluid.getFluid())
                        && validateShell() != 0 && getFluidAmount() < getCapacity();
            }

            @Override public boolean canDrainFluidType(FluidStack fluid) {
                return fluid != null && validateShell() != 0;
            }

            @Override protected void onContentsChanged() { TankTile.this.markDirty(); }
        };

        private TankShape.Part part(BlockPos p) {
            if (p.getY() < 0 || p.getY() >= world.getHeight()) return TankShape.Part.OTHER;
            if (!world.isBlockLoaded(p)) return TankShape.Part.UNLOADED;
            Block block = world.getBlockState(p).getBlock();
            if (block == DustToStars.CASING) return TankShape.Part.CASING;
            if (block == DustToStars.CONTROLLER) return TankShape.Part.CONTROLLER;
            return world.isAirBlock(p) ? TankShape.Part.AIR : TankShape.Part.OTHER;
        }

        private long revision = -1, nextCheck;
        private int cachedSize;
        int validateShell() {
            if (world == null || isInvalid()) return 0;
            long current = world.isRemote ? -1 : FactoryWorld.revision(world,pos);
            if (current == revision && world.getTotalWorldTime() < nextCheck) return cachedSize;
            revision = current;
            nextCheck = world.getTotalWorldTime()+40;
            int size = world == null || isInvalid() ? 0 : TankShape.size(pos, this::part);
            tank.setCapacity(size == 3 ? 256000 : size == 2 ? 64000 : 0);
            return cachedSize = size;
        }

        @Override public boolean hasCapability(Capability<?> cap, EnumFacing side) {
            return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(cap, side);
        }

        @Override public <T> T getCapability(Capability<T> cap, EnumFacing side) {
            if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
                validateShell();
                return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(tank);
            }
            return super.getCapability(cap, side);
        }

        @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setTag("Steam", tank.writeToNBT(new NBTTagCompound()));
            return tag;
        }

        @Override public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            tank.readFromNBT(tag.getCompoundTag("Steam"));
        }
    }
}
