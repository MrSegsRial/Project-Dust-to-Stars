package dusttostars;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

public class PrimitiveSteamBoiler extends BlockHorizontal {
    static final String NAME = "primitive_steam_boiler";
    static final PropertyBool LIT = PropertyBool.create("lit");

    PrimitiveSteamBoiler() {
        super(Material.IRON);
        setRegistryName(DustToStars.ID, NAME);
        setTranslationKey(DustToStars.ID + "." + NAME);
        setCreativeTab(DustToStars.TAB);
        setHardness(3.5F);
        setHarvestLevel("pickaxe", 1);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(LIT, false));
    }

    @Override protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, LIT);
    }

    @Override public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(LIT) ? 4 : 0);
    }

    @Override public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                                .withProperty(LIT, (meta & 4) != 0);
    }

    @Override public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side,
            float x, float y, float z, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }

    @Override public TileEntity createTileEntity(World world, IBlockState state) {
        return new BoilerTile();
    }

    static void registerSteam() {
        Petroleum.register();
        if (!FluidRegistry.isFluidRegistered("steam")) {
            FluidRegistry.registerFluid(new Fluid("steam", new ResourceLocation("blocks/water_still"),
                    new ResourceLocation("blocks/water_flow")).setGaseous(true).setDensity(-100)
                    .setTemperature(373).setColor(0xCCEEEEEE));
        }
    }

    @Override public void onBlockPlacedBy(World w, BlockPos p, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        Milestones.operate(w,p,placer);
    }

    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing face, float x, float y, float z) {
        Milestones.operate(world,pos,player);
        if (world.isRemote) return true;
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof BoilerTile)) return false;
        BoilerTile boiler = (BoilerTile) tile;
        ItemStack held = player.getHeldItem(hand);
        if (held.getItem() == Items.WATER_BUCKET && boiler.cycle.addBucket()) {
            if (!player.capabilities.isCreativeMode) player.setHeldItem(hand, new ItemStack(Items.BUCKET));
            boiler.markDirty();
            world.playSound(null, pos, SoundEvents.ENTITY_GENERIC_SPLASH, SoundCategory.BLOCKS, 0.7F, 1.0F);
        } else if (held.isEmpty() && player.isSneaking()) {
            boiler.steam.drain(1000, true);
        } else {
            player.openGui(DustToStars.instance, 0, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof BoilerTile) {
            ItemStackHandler fuel = ((BoilerTile) tile).inventory;
            for (int i = 0; i < fuel.getSlots(); i++)
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), fuel.getStackInSlot(i));
        }
        super.breakBlock(world, pos, state);
    }

    public static class BoilerTile extends Milestones.Station implements ITickable {
        final BoilerCycle cycle = new BoilerCycle();
        final ItemStackHandler inventory = new ItemStackHandler(4) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return slot < 3 && isFuel(stack); }
            @Override protected void onContentsChanged(int slot) { markDirty(); }
        };
        final FluidTank steam = new FluidTank(BoilerCycle.STEAM_CAPACITY) {
            @Override protected void onContentsChanged() { BoilerTile.this.markDirty(); }
        };
        private final Ports ports = new Ports(inventory,7,8);

        public BoilerTile() { steam.setCanFill(false); }

        // Switching the lit texture must preserve the inventory and tanks.
        @Override public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
            return oldState.getBlock() != newState.getBlock();
        }

        static boolean isFuel(ItemStack stack) {
            return TileEntityFurnace.isItemFuel(stack) && !stack.getItem().hasContainerItem(stack);
        }

        private int consumeFuel(int slot) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!isFuel(stack)) return 0;
            int seconds = Math.max(1, TileEntityFurnace.getItemBurnTime(stack) / 20);
            inventory.extractItem(slot, 1, false);
            return seconds;
        }

        private void addAsh() {
            inventory.setStackInSlot(3, new ItemStack(DustToStars.ASH, inventory.getStackInSlot(3).getCount() + 1));
        }

        @Override public void update() {
            if (world.isRemote || (world.getTotalWorldTime()+pos.hashCode()) % 20 != 0) return;
            IBlockState state = world.getBlockState(pos);
            if (state.getBlock() != DustToStars.BOILER) return;
            if (steam.getFluidAmount() > 0) BronzePipe.transfer(world, pos, steam);
            int oldHeat = cycle.heat;
            int ashSpace = DustToStars.ASH.getItemStackLimit() - inventory.getStackInSlot(3).getCount();
            boolean active = cycle.advance(steam.getFluidAmount(), ashSpace, this::consumeFuel, this::addAsh);
            if (active && cycle.heat >= BoilerCycle.BOILING) {
                complete("under_pressure",1);
                steam.fillInternal(new FluidStack(FluidRegistry.getFluid("steam"), BoilerCycle.STEAM_PER_BATCH), true);
            }
            if (active || oldHeat != cycle.heat) markDirty();
            if (state.getValue(LIT) != active) world.setBlockState(pos, state.withProperty(LIT, active), 3);
        }

        @Override public boolean hasCapability(Capability<?> capability, EnumFacing side) {
            return capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, side);
        }

        @Override public <T> T getCapability(Capability<T> capability, EnumFacing side) {
            if (capability == net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
                return net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(ports);
            if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY.cast(steam);
            return super.getCapability(capability, side);
        }

        @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setInteger("Water", cycle.water);
            tag.setInteger("Heat", cycle.heat);
            tag.setInteger("HalfDegree", cycle.halfDegree);
            tag.setIntArray("Burn", cycle.burn.clone());
            tag.setTag("Fuel", inventory.serializeNBT());
            tag.setTag("Steam", steam.writeToNBT(new NBTTagCompound()));
            return tag;
        }

        @Override public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            cycle.water = tag.getInteger("Water");
            cycle.heat = tag.getInteger("Heat");
            cycle.halfDegree = tag.getInteger("HalfDegree");
            int[] burn = tag.getIntArray("Burn");
            System.arraycopy(burn, 0, cycle.burn, 0, Math.min(burn.length, cycle.burn.length));
            inventory.deserializeNBT(tag.getCompoundTag("Fuel"));
            steam.readFromNBT(tag.getCompoundTag("Steam"));
        }
    }
}
