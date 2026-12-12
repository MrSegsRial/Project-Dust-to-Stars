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
import net.minecraft.world.WorldServer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;

public class SteamMachine extends BlockHorizontal {
    final MachineKind kind;
    private static final PropertyBool LIT = PropertyBool.create("lit");

    SteamMachine(MachineKind kind) {
        super(Material.IRON);
        this.kind = kind;
        setRegistryName(DustToStars.ID, kind.id);
        setTranslationKey(DustToStars.ID + "." + kind.id);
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
        return new MachineTile();
    }

    @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing face, float x, float y, float z) {
        if (!world.isRemote) player.openGui(DustToStars.instance, 1, world, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof MachineTile) {
            ItemStackHandler inventory = ((MachineTile) tile).inventory;
            for (int i = 0; i < inventory.getSlots(); i++)
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), inventory.getStackInSlot(i));
        }
        super.breakBlock(world, pos, state);
    }

    public static class MachineTile extends TileEntity implements ITickable {
        final MachineCycle cycle = new MachineCycle();
        MachineCycle.State status = MachineCycle.State.IDLE;
        private int cooldown;
        final ItemStackHandler inventory = new ItemStackHandler(2) {
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return slot == 0 && MachineParts.recipe(kind(), stack) != null;
            }

            @Override protected void onContentsChanged(int slot) { MachineTile.this.markDirty(); }
        };

        MachineKind kind() { return ((SteamMachine) getBlockType()).kind; }

        @Override public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
            return oldState.getBlock() != newState.getBlock();
        }

        private void workSound(MachineKind kind) {
            SoundEvent sound;
            switch (kind) {
                case PRESS:
                    world.playSound(null, pos, DustToStars.STRIKE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    return;
                case CRUSHER: sound = SoundEvents.BLOCK_STONE_BREAK; break;
                case ROLLER: sound = SoundEvents.BLOCK_PISTON_EXTEND; break;
                case CUTTER: sound = SoundEvents.ENTITY_SHEEP_SHEAR; break;
                default: return;
            }
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 0.38F, 0.9F + world.rand.nextFloat() * 0.15F);
        }

        private void vent(EnumFacing front) {
            world.playSound(null, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.32F, 1.45F);
            if (world instanceof WorldServer) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.CLOUD,
                        pos.getX() + 0.5 + front.getXOffset() * 0.62, pos.getY() + 0.72,
                        pos.getZ() + 0.5 + front.getZOffset() * 0.62, 9, 0.10, 0.05, 0.10, 0.025);
            }
        }

        @Override public void update() {
            if (world.isRemote) return;

            IBlockState state = world.getBlockState(pos);
            if (!(state.getBlock() instanceof SteamMachine)) return;
            MachineKind kind = ((SteamMachine) state.getBlock()).kind;
            ItemStack in = inventory.getStackInSlot(0), out = inventory.getStackInSlot(1);
            MachineKind.Product product = MachineParts.recipe(kind, in);
            ItemStack result = product == null ? ItemStack.EMPTY : MachineParts.output(product);
            boolean fits = out.isEmpty() || (ItemStack.areItemsEqual(out, result)
                    && ItemStack.areItemStackTagsEqual(out, result)
                    && out.getCount() + result.getCount() <= out.getMaxStackSize());
            String key = product == null ? "" : in.getItem().getRegistryName().toString();
            int previous = cycle.progress, stored = cycle.steam;
            if (--cooldown <= 0) {
                cooldown = 20;
                cycle.refill(amount -> BronzePipe.draw(world, pos, amount));
            }
            status = cycle.tick(kind, key, fits);
            if (status == MachineCycle.State.RUNNING && cycle.progress % 20 == 1) workSound(kind);
            if (status == MachineCycle.State.FINISHED) {
                inventory.extractItem(0, 1, false);
                result.grow(out.getCount());
                inventory.setStackInSlot(1, result);
                vent(state.getValue(FACING));
            }
            if (previous != cycle.progress || stored != cycle.steam) markDirty();
            boolean active = status == MachineCycle.State.RUNNING || status == MachineCycle.State.FINISHED;
            if (state.getValue(LIT) != active) world.setBlockState(pos, state.withProperty(LIT, active), 3);
        }

        @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setTag("Items", inventory.serializeNBT());
            tag.setString("Input", cycle.input);
            tag.setInteger("Progress", cycle.progress);
            tag.setInteger("Steam", cycle.steam);
            return tag;
        }

        @Override public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            inventory.deserializeNBT(tag.getCompoundTag("Items"));
            cycle.input = tag.getString("Input");
            cycle.progress = tag.getInteger("Progress");
            cycle.steam = Math.max(0, Math.min(MachineCycle.BUFFER, tag.getInteger("Steam")));
        }
    }
}
