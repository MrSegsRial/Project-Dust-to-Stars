package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.*;
import net.minecraft.block.state.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.*;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.*;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;

public class FactoryBlock extends Block {
    static final PropertyDirection FACE = PropertyDirection.create("facing");
    static final PropertyBool OPEN = PropertyBool.create("open");
    private static final AxisAlignedBB BELT_BOX = new AxisAlignedBB(0, 0, 0, 1, .375, 1);

    // Block queries opacity during construction, before the registry field is assigned.
    static final class Conveyor extends FactoryBlock {
        Conveyor() {
            super("mechanical_conveyor");
        }

        @Override
        public boolean isFullCube(IBlockState s) {
            return false;
        }

        @Override
        public boolean isOpaqueCube(IBlockState s) {
            return false;
        }
    }

    static final class Nozzle extends FactoryBlock {
        static final PropertyBool[] links = new PropertyBool[6];

        static {
            for (EnumFacing f : EnumFacing.values())
                links[f.getIndex()] = PropertyBool.create(f.getName());
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(
                    this, FACE, OPEN, links[0], links[1], links[2], links[3], links[4], links[5]);
        }

        @Override
        public IBlockState getActualState(IBlockState s, IBlockAccess w, BlockPos p) {
            for (EnumFacing f : EnumFacing.values())
                s =
                        s.withProperty(
                                links[f.getIndex()],
                                f.getAxis() != s.getValue(FACE).getAxis()
                                        && (!(w instanceof World)
                                                || ((World) w).isBlockLoaded(p.offset(f)))
                                        && Factory.pipe(w.getBlockState(p.offset(f)).getBlock()));
            return s;
        }

        Nozzle(String id) {
            super(id);
        }

        @Override
        public boolean isOpaqueCube(IBlockState s) {
            return false;
        }

        @Override
        public boolean isFullCube(IBlockState s) {
            return false;
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
            IBlockState actual = getActualState(s, w, p);
            double[] edge = {.1875, .8125, .1875, .8125, .1875, .8125};
            for (EnumFacing f : EnumFacing.values())
                if (f.getAxis() == s.getValue(FACE).getAxis()
                        || actual.getValue(links[f.getIndex()]))
                    edge[f.getIndex()] = f.getIndex() % 2;
            return new AxisAlignedBB(edge[4], edge[0], edge[2], edge[5], edge[1], edge[3]);
        }
    }

    FactoryBlock(String id) {
        super(Material.IRON);
        setHardness(2.5F);
        setCreativeTab(DustToStars.TAB);
        setRegistryName(DustToStars.ID, id);
        setTranslationKey("dusttostars." + id);
        setDefaultState(
                blockState
                        .getBaseState()
                        .withProperty(FACE, EnumFacing.NORTH)
                        .withProperty(OPEN, true));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACE, OPEN);
    }

    @Override
    public int getMetaFromState(IBlockState s) {
        return s.getValue(FACE).getIndex() | (s.getValue(OPEN) ? 0 : 8);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACE, EnumFacing.byIndex(meta & 7))
                .withProperty(OPEN, (meta & 8) == 0);
    }

    @Override
    public IBlockState getStateForPlacement(
            World w,
            BlockPos p,
            EnumFacing side,
            float x,
            float y,
            float z,
            int meta,
            EntityLivingBase player,
            EnumHand hand) {
        if (this instanceof Nozzle
                && w.isBlockLoaded(p.offset(side.getOpposite()))
                && Factory.pipe(w.getBlockState(p.offset(side.getOpposite())).getBlock())) {
            // When extending from a pipe, point the socket at an adjacent inventory.
            EnumFacing socket = side;
            for (EnumFacing f : EnumFacing.values()) {
                if (!w.isBlockLoaded(p.offset(f))) continue;
                Block b = w.getBlockState(p.offset(f)).getBlock();
                if (b instanceof Kiln
                        || b == Factory.REINFORCED
                        || b == DustToStars.REFRACTORY
                        || b == Blocks.BRICK_BLOCK
                        || w.getTileEntity(p.offset(f)) != null) {
                    socket = f;
                    if (f == side) break;
                }
            }
            return getDefaultState().withProperty(FACE, socket.getOpposite());
        }
        return getDefaultState()
                .withProperty(FACE, this == Factory.BELT ? player.getHorizontalFacing() : side);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) {
        return this == Factory.BELT ? BELT_BOX : FULL_BLOCK_AABB;
    }

    @Override
    public boolean hasTileEntity(IBlockState s) {
        return this != Factory.VALVE;
    }

    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        if (this == Factory.large) return new Large();
        if (this == Factory.CRATE) return new Crate();
        if (this == Factory.INPUT || this == Factory.OUTPUT) return new Hatch();
        if (this == Factory.VALVE) return null;
        Drive d = new Drive();
        d.receiver = this == Factory.INSERT || this == Factory.push;
        return d;
    }

    @Override
    public boolean onBlockActivated(
            World w,
            BlockPos p,
            IBlockState s,
            EntityPlayer player,
            EnumHand hand,
            EnumFacing side,
            float x,
            float y,
            float z) {
        if (this == Factory.pull
                || this == Factory.push
                || this == Factory.EXTRACT
                || this == Factory.INSERT
                || this == Factory.INPUT
                || this == Factory.OUTPUT
                || this == Factory.BELT) return false;
        if (w.isRemote) return true;
        TileEntity t = w.getTileEntity(p);
        String key;
        if (t instanceof Crate) {
            if (t instanceof Large)
                player.openGui(DustToStars.instance, 13, w, p.getX(), p.getY(), p.getZ());
            else player.displayGUIChest((Crate) t);
            return true;
        } else if (this == Factory.VALVE) {
            boolean open = !s.getValue(OPEN);
            w.setBlockState(p, s.withProperty(OPEN, open), 3);
            key = open ? "open" : "closed";
        } else if (Factory.filter(this) && t instanceof Drive) {
            player.openGui(DustToStars.instance, 3, w, p.getX(), p.getY(), p.getZ());
            return true;
        } else key = "pump";
        player.sendStatusMessage(new TextComponentTranslation("dusttostars." + key), true);
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos p, IBlockState s) {
        TileEntity t = w.getTileEntity(p);
        if (!w.isRemote && t instanceof Crate) InventoryHelper.dropInventoryItems(w, p, (Crate) t);
        if (!w.isRemote && t instanceof Drive) {
            ItemStack cargo = ((Drive) t).cargo.getStackInSlot(0);
            if (!cargo.isEmpty()) spawnAsEntity(w, p, cargo);
        }
        super.breakBlock(w, p, s);
    }

    @Override
    public void onEntityCollision(World w, BlockPos p, IBlockState s, Entity e) {
        if (this != Factory.BELT || w.isRemote || !(e instanceof EntityItem)) return;
        TileEntity t = w.getTileEntity(p);
        if (!(t instanceof Drive) || e.isDead) return;
        EntityItem dropped = (EntityItem) e;
        ItemStack left = ((Drive) t).cargo.insertItem(0, dropped.getItem(), false);
        if (left.isEmpty()) dropped.setDead();
        else dropped.setItem(left);
    }

    public static class Large extends Crate {
        public Large() {
            super(108);
        }
    }

    public static class Crate extends TileEntityLockableLoot {
        private final NonNullList<ItemStack> contents;

        public Crate() {
            this(54);
        }

        Crate(int size) {
            contents = NonNullList.withSize(size, ItemStack.EMPTY);
        }

        @Override
        protected NonNullList<ItemStack> getItems() {
            return contents;
        }

        @Override
        public int getSizeInventory() {
            return contents.size();
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public boolean isEmpty() {
            for (ItemStack s : contents) if (!s.isEmpty()) return false;
            return true;
        }

        @Override
        public String getName() {
            return "tile.dusttostars.storage_crate.name";
        }

        @Override
        public String getGuiID() {
            return "minecraft:chest";
        }

        @Override
        public Container createContainer(InventoryPlayer inv, EntityPlayer player) {
            return new ContainerChest(inv, this, player);
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            return ItemStackHelper.saveAllItems(super.writeToNBT(tag), contents);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            contents.clear();
            ItemStackHelper.loadAllItems(tag, contents);
        }
    }

    public static class Hatch extends TileEntity {
        private Ports ports() {
            IBlockState s = world.getBlockState(pos);
            if (!(s.getBlock() instanceof FactoryBlock)) return null;
            BlockPos target = pos.offset(s.getValue(FACE).getOpposite());
            if (!world.isBlockLoaded(target)) return null;
            BlockPos center = target.offset(s.getValue(FACE).getOpposite());
            return shell(world, center, s.getBlock() == Factory.INPUT);
        }

        static Ports shell(World world, BlockPos center, boolean input) {
            Kiln.KilnTile controller = null;
            for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
                BlockPos p = center.offset(side);
                if (!world.isBlockLoaded(p)) continue;
                IBlockState candidate = world.getBlockState(p);
                if (!(candidate.getBlock() instanceof Kiln)
                        || candidate.getValue(Kiln.FACING) != side) continue;
                TileEntity t = world.getTileEntity(p);
                if (t instanceof Kiln.KilnTile && ((Kiln.KilnTile) t).checkShell(candidate)) {
                    controller = (Kiln.KilnTile) t;
                    break;
                }
            }
            if (controller == null) return null;
            ItemStackHandler inv = controller.inventory;
            return input ? new Ports(inv, 3, 0) : new Ports(inv, 0, 12);
        }

        @Override
        public boolean hasCapability(Capability<?> cap, EnumFacing side) {
            return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                    ? ports() != null
                    : super.hasCapability(cap, side);
        }

        @Override
        public <T> T getCapability(Capability<T> cap, EnumFacing side) {
            if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
                return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(ports());
            return super.getCapability(cap, side);
        }
    }

    public static class Drive extends TileEntity {
        void schedule() {
            FactoryWorld.schedule(world, pos, !receiver || !cargo.getStackInSlot(0).isEmpty());
        }

        @Override
        public void onLoad() {
            super.onLoad();
            schedule();
        }

        @Override
        public void onChunkUnload() {
            FactoryWorld.schedule(world, pos, false);
            super.onChunkUnload();
        }

        @Override
        public void invalidate() {
            FactoryWorld.schedule(world, pos, false);
            super.invalidate();
        }

        @Override
        public boolean shouldRefresh(World w, BlockPos p, IBlockState oldState, IBlockState next) {
            return oldState.getBlock() != next.getBlock();
        }

        ItemStack sample = ItemStack.EMPTY;
        boolean receiver, deny;
        final NonNullList<ItemStack> extra = NonNullList.withSize(8, ItemStack.EMPTY);

        ItemStack rule(int i) {
            return i == 0 ? sample : extra.get(i - 1);
        }

        void set(int i, ItemStack v) {
            if (i == 0) sample = v;
            else extra.set(i - 1, v);
        }

        boolean accepts(ItemStack stack) {
            boolean any = false;
            for (int i = 0; i < 9; i++) {
                ItemStack r = rule(i);
                if (r.isEmpty()) continue;
                any = true;
                if (ItemStack.areItemsEqual(stack, r)) return !deny;
            }
            return !any || deny;
        }

        // Only end pipes may act as a hatch. Plain lines must not bypass filters.
        private IItemHandler socket(boolean input) {
            EnumFacing face = world.getBlockState(pos).getValue(FACE);
            BlockPos p = pos.offset(face.getOpposite());
            if (!world.isBlockLoaded(p)) return null;
            Block b = world.getBlockState(p).getBlock();
            if (b instanceof Kiln
                    || b == Factory.REINFORCED
                    || b == DustToStars.REFRACTORY
                    || b == Blocks.BRICK_BLOCK)
                return Hatch.shell(world, p.offset(face.getOpposite()), input);
            if (b instanceof Nozzle) return null;
            return Ports.at(world, p, face);
        }

        final ItemStackHandler cargo =
                new ItemStackHandler(1) {
                    @Override
                    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                        if (!receiver) return super.insertItem(slot, stack, simulate);
                        if (!accepts(stack) || !getStackInSlot(0).isEmpty() || isInvalid())
                            return stack;
                        IItemHandler dest = socket(true);
                        return dest == null
                                ? stack
                                : ItemHandlerHelper.insertItem(dest, stack, simulate);
                    }

                    @Override
                    public boolean isItemValid(int slot, ItemStack stack) {
                        return !receiver || accepts(stack);
                    }

                    @Override
                    protected void onContentsChanged(int i) {
                        Drive.this.markDirty();
                    }
                };
        private int cursor;
        private final Ports beltInput = new Ports(cargo, 1, 0);

        @Override
        public boolean hasCapability(Capability<?> cap, EnumFacing side) {
            return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                            && (getBlockType() == Factory.BELT || receiver)
                    || super.hasCapability(cap, side);
        }

        @Override
        public <T> T getCapability(Capability<T> cap, EnumFacing side) {
            if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                    && (getBlockType() == Factory.BELT || receiver))
                return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(beltInput);
            return super.getCapability(cap, side);
        }

        public void update() {
            if (world.isRemote || (world.getTotalWorldTime() + pos.hashCode()) % 10 != 0) return;
            IBlockState s = world.getBlockState(pos);
            if (!(s.getBlock() instanceof FactoryBlock)) return;
            EnumFacing direction = s.getValue(FACE);
            if (s.getBlock() == Factory.PUMP) {
                boolean moved = pump();
                if (s.getValue(OPEN) == moved)
                    world.setBlockState(pos, s.withProperty(OPEN, !moved), 2);
                return;
            }
            BlockPos behind = pos.offset(direction.getOpposite());
            boolean belt = s.getBlock() == Factory.BELT;
            ItemStack stack = cargo.getStackInSlot(0);
            if (receiver) {
                if (!stack.isEmpty()) insert(socket(true));
                schedule();
                return;
            }
            if (!stack.isEmpty()) {
                if (belt) {
                    insert(Ports.at(world, pos.offset(direction), direction.getOpposite()));
                } else {
                    for (PipeGraph.Port port :
                            FactoryWorld.routes(world, pos, PipeGraph.Use.ITEMS)) {
                        if (!port.pos.equals(behind)) insert(Ports.at(world, port.pos, port.side));
                        if (cargo.getStackInSlot(0).isEmpty()) break;
                    }
                }
            }
            if (!cargo.getStackInSlot(0).isEmpty()) return;
            IItemHandler from = belt ? Ports.at(world, behind, direction) : socket(false);
            if (from == null || from.getSlots() == 0) return;
            int batch = s.getBlock() == Factory.pull || s.getBlock() == Factory.filter ? 16 : 8;
            int probes = 0;
            for (int i = 0; i < from.getSlots(); i++) {
                int slot = Math.floorMod(cursor++, from.getSlots());
                ItemStack offered = from.extractItem(slot, batch, true);
                if (offered.isEmpty() || !accepts(offered)) continue;
                // Leave unmatched items in the source and keep scanning on the next pulse.
                if (!belt) {
                    if (++probes > 4) {
                        cursor--;
                        break;
                    }
                    boolean space = false;
                    for (PipeGraph.Port port :
                            FactoryWorld.routes(world, pos, PipeGraph.Use.ITEMS)) {
                        if (port.pos.equals(behind)) continue;
                        IItemHandler dest = Ports.at(world, port.pos, port.side);
                        if (dest != null
                                && ItemHandlerHelper.insertItem(dest, offered, true).getCount()
                                        < offered.getCount()) {
                            space = true;
                            break;
                        }
                    }
                    if (!space) continue;
                }
                cargo.setStackInSlot(0, from.extractItem(slot, batch, false));
                break;
            }
        }

        private void insert(IItemHandler dest) {
            if (dest == null) return;
            ItemStack current = cargo.getStackInSlot(0);
            ItemStack left = ItemHandlerHelper.insertItem(dest, current, false);
            if (left.getCount() != current.getCount()) cargo.setStackInSlot(0, left);
        }

        private boolean pump() {
            BlockPos below = pos.down();
            if (!world.isBlockLoaded(below)
                    || world.getBlockState(below).getBlock() != Blocks.WATER
                    || world.getBlockState(below).getValue(net.minecraft.block.BlockLiquid.LEVEL)
                            != 0) return false;
            int left = 250;
            for (PipeGraph.Port port : FactoryWorld.routes(world, pos, PipeGraph.Use.WATER)) {
                if (!world.isBlockLoaded(port.pos)) continue;
                TileEntity t = world.getTileEntity(port.pos);
                int accepted;
                if (t instanceof PrimitiveSteamBoiler.BoilerTile) {
                    BoilerCycle c = ((PrimitiveSteamBoiler.BoilerTile) t).cycle;
                    accepted = Math.min(left, BoilerCycle.WATER_CAPACITY - c.water);
                    c.water += accepted;
                } else if (t instanceof Plant && ((Plant) t).washer()) {
                    Plant washer = (Plant) t;
                    accepted = Math.min(left, 2000 - washer.steam);
                    washer.steam += accepted;
                    if (accepted > 0) washer.wake();
                } else if (t instanceof SteamMachine.MachineTile) {
                    SteamMachine.MachineTile machine = (SteamMachine.MachineTile) t;
                    accepted = Math.min(left, 2000 - machine.water);
                    machine.water += accepted;
                } else continue;
                if (accepted > 0) t.markDirty();
                if ((left -= accepted) == 0) break;
            }
            return left < 250;
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            super.writeToNBT(tag);
            tag.setBoolean("Deny", deny);
            tag.setInteger("Cursor", cursor);
            ItemStackHelper.saveAllItems(tag, extra);
            tag.setBoolean("Receiver", receiver);
            tag.setTag("Cargo", cargo.serializeNBT());
            tag.setTag("Filter", sample.writeToNBT(new NBTTagCompound()));
            return tag;
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            deny = tag.getBoolean("Deny");
            cursor = tag.getInteger("Cursor");
            extra.clear();
            ItemStackHelper.loadAllItems(tag, extra);
            receiver = tag.getBoolean("Receiver");
            cargo.deserializeNBT(tag.getCompoundTag("Cargo"));
            sample = new ItemStack(tag.getCompoundTag("Filter"));
        }
    }
}
