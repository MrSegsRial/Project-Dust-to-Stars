package dusttostars;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.math.BlockPos;

public class Kiln extends BlockHorizontal {
    final boolean steel;
    private static final PropertyBool LIT = PropertyBool.create("lit");

    Kiln(boolean steel) { this(steel,steel ? "steel_smelter" : "coke_oven"); }
    Kiln(boolean steel, String name) {
        super(Material.IRON);
        this.steel = steel;
        setRegistryName(DustToStars.ID, name);
        setTranslationKey(DustToStars.ID + "." + name);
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
        return new KilnTile();
    }

    @Override public void onBlockPlacedBy(World w, BlockPos p, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        Milestones.operate(w,p,placer);
    }

    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing face, float x, float y, float z) {
        Milestones.operate(world,pos,player);
        if (!world.isRemote) player.openGui(DustToStars.instance, 2, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof KilnTile) {
            ItemStackHandler inventory = ((KilnTile) tile).inventory;
            for (int i = 0; i < inventory.getSlots(); i++)
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), inventory.getStackInSlot(i));
        }
        super.breakBlock(world, pos, state);
    }

    public static class KilnTile extends Milestones.Station implements ITickable {
        final KilnCycle cycle = new KilnCycle();
        KilnCycle.State status = KilnCycle.State.INCOMPLETE;
        final ItemStackHandler inventory = new ItemStackHandler(4) {
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                if (stack.isEmpty()) return false;
                if (slot == 1) return steel() && stack.getItem() == DustToStars.COKE;
                return slot == 0 && stack.getMetadata() == 0 &&
                        stack.getItem() == (steel() ? Items.IRON_INGOT : Items.COAL);
            }
            @Override protected void onContentsChanged(int slot) { KilnTile.this.markDirty(); }
        };

        private long revision = -1, nextCheck;
        private boolean formed;

        boolean checkShell(IBlockState state) {
            long current = FactoryWorld.revision(world,pos);
            if (revision != current || world.getTotalWorldTime() >= nextCheck) {
                revision = current;
                nextCheck = world.getTotalWorldTime() + 40;
                net.minecraft.block.Block material = state.getBlock() == Factory.IMPROVED ? Factory.REINFORCED :
                        steel() ? DustToStars.REFRACTORY : Blocks.BRICK_BLOCK;
                formed = KilnCycle.formed(pos,state.getValue(FACING),
                    p -> world.isBlockLoaded(p) && world.isAirBlock(p),
                    p -> world.isBlockLoaded(p) && world.getBlockState(p).getBlock() == material);
            }
            return formed;
        }
        boolean steel() { return ((Kiln)getBlockType()).steel; }

        @Override public boolean shouldRefresh(World w, BlockPos p, IBlockState before, IBlockState after) {
            return before.getBlock() != after.getBlock();
        }

        @Override public void update() {
            if (world.isRemote) return;
            IBlockState state = world.getBlockState(pos);
            if (!(state.getBlock() instanceof Kiln)) return;
            boolean steel = steel();
            boolean formed = checkShell(state);
            int batch = state.getBlock() == Factory.IMPROVED ? 4 : 1;
            ItemStack out = inventory.getStackInSlot(2);
            net.minecraft.item.Item product = steel ? DustToStars.ITEMS[5] : DustToStars.COKE;
            boolean room = out.isEmpty() || (out.getItem() == product && out.getCount() + batch <= out.getMaxStackSize());
            ItemStack residue = inventory.getStackInSlot(3);
            if (!steel && residue.getCount() >= 64) room = false;
            status = cycle.tick(steel, formed, inventory.getStackInSlot(0).getCount() >= batch,
                    inventory.getStackInSlot(1).getCount() >= batch, room);
            if (status == KilnCycle.State.DONE) {
                inventory.extractItem(0, batch, false);
                if (steel) {
                    inventory.extractItem(1,batch,false);
                    complete("heart_of_steel",1);
                } else {
                    ItemStack extra = MachineParts.output(new MachineKind.Product("coke_residue",1));
                    extra.grow(residue.getCount());
                    inventory.setStackInSlot(3,extra);
                }
                inventory.setStackInSlot(2, new ItemStack(product, out.getCount() + batch));
            }
            boolean active = status == KilnCycle.State.WORKING || status == KilnCycle.State.DONE;
            if (active) markDirty();
            if (state.getValue(LIT) != active) world.setBlockState(pos, state.withProperty(LIT, active), 3);
        }

        @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setTag("Items", inventory.serializeNBT());
            tag.setInteger("Progress", cycle.progress);
            return tag;
        }

        @Override public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            NBTTagCompound items = tag.getCompoundTag("Items");
            items.setInteger("Size",4);
            inventory.deserializeNBT(items);
            cycle.progress = tag.getInteger("Progress");
        }
    }
}
