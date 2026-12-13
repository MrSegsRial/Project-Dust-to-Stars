package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.items.*;

public final class Quarry extends Electrical {
    enum Spec {
        O1(32, 80, 2400),
        K1(24, 40, 3200),
        S1(16, 20, 4800);
        final int width, ticks, watts, depth, bits;

        Spec(int width, int ticks, int watts) {
            this(width, ticks, watts, 64, 16);
        }

        Spec(int width, int ticks, int watts, int depth, int bits) {
            this.width = width;
            this.ticks = ticks;
            this.watts = watts;
            this.depth = depth;
            this.bits = bits;
        }

        int limit(BlockPos p) {
            return width * width * Math.min(p.getY(), depth);
        }

        // Snake across each layer behind the controller, starting at its left corner.
        BlockPos target(BlockPos p, EnumFacing back, int index) {
            int row = index / width % width, col = index % width;
            return p.down(1 + index / (width * width))
                    .offset(back, row + 1)
                    .offset(back.rotateYCCW(), (row % 2 == 0 ? col : width - 1 - col) - width / 2);
        }
    }

    final Spec spec;

    Quarry(String id) {
        super(id, PowerGrid.Role.LOAD);
        spec =
                Spec.valueOf(
                        id.substring("star_quarry_".length()).toUpperCase(java.util.Locale.ROOT));
    }

    @Override
    public boolean rotateBlock(World w, BlockPos p, EnumFacing axis) {
        return false;
    }

    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        return new Tile();
    }

    @Override
    public boolean onBlockActivated(
            World w,
            BlockPos p,
            IBlockState s,
            EntityPlayer player,
            EnumHand hand,
            EnumFacing f,
            float x,
            float y,
            float z) {
        if (!w.isRemote && w.getTileEntity(p) instanceof Tile) {
            Tile t = (Tile) w.getTileEntity(p);
            player.sendStatusMessage(
                    new TextComponentString(
                            spec
                                    + " | "
                                    + t.status
                                    + " | "
                                    + t.cursor
                                    + " / "
                                    + spec.limit(p)
                                    + " | "
                                    + t.progress
                                    + "/"
                                    + spec.ticks
                                    + " ticks | Extract via item pipe"),
                    true);
        }
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos p, IBlockState s) {
        if (!w.isRemote && w.getTileEntity(p) instanceof Tile) {
            ItemStackHandler h = ((Tile) w.getTileEntity(p)).output;
            for (int i = 0; i < h.getSlots(); i++)
                InventoryHelper.spawnItemStack(
                        w, p.getX(), p.getY(), p.getZ(), h.getStackInSlot(i));
        }
        super.breakBlock(w, p, s);
    }

    interface Computing {
        boolean ready(Tile t, int bits);
    }

    // Internal checkpoint only. Replace with the computer network admission check.
    static Computing computing = (tile, bits) -> true;

    public static final class Tile extends ElectricTile {
        static final int SLOTS = 20, SCAN = 32;
        int cursor, targetState = -1, sent = -1;
        EnumFacing back;
        String status = "Waiting";
        final ItemStackHandler output =
                new ItemStackHandler(SLOTS) {
                    @Override
                    protected void onContentsChanged(int slot) {
                        if (world != null && !world.isRemote && !isInvalid()) {
                            markDirty();
                            wake();
                        }
                    }
                };
        final Ports extraction = new Ports(output, 0, (1 << SLOTS) - 1);

        @Override
        public <T> T getCapability(Capability<T> cap, EnumFacing side) {
            if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
                return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(extraction);
            return super.getCapability(cap, side);
        }

        private boolean pause(PowerGrid grid, String why) {
            status = why;
            active(false);
            grid.retry(pos);
            return false;
        }

        private void advance() {
            cursor++;
            progress = 0;
            targetState = -1;
        }

        private void sync() {
            if (sent == cursor) return;
            sent = cursor;
            IBlockState s = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, s, s, 2);
        }

        private boolean hasRoom() {
            for (int i = 0; i < SLOTS; i++) {
                ItemStack s = output.getStackInSlot(i);
                if (s.isEmpty() || s.getCount() < s.getMaxStackSize()) return true;
            }
            return false;
        }

        @Override
        boolean run(PowerGrid grid) {
            Quarry block = (Quarry) getBlockType();
            Spec spec = block.spec;
            if (back == null) {
                back = world.getBlockState(pos).getValue(FACING).getOpposite();
                markDirty();
            }
            if (!allowed(block.getRegistryName().getPath()))
                return pause(grid, "Research required");
            if (!computing.ready(this, spec.bits)) return pause(grid, "Computer required");
            if (!hasRoom()) return pause(grid, "Storage full");
            int limit = spec.limit(pos);
            int before = cursor;
            try {
                return mine(grid, spec, limit);
            } finally {
                if (cursor != before) world.markChunkDirty(pos, this);
            }
        }

        private boolean mine(PowerGrid grid, Spec spec, int limit) {
            for (int n = 0; n < SCAN && cursor < limit; n++) {
                BlockPos p = spec.target(pos, back, cursor);
                if (!world.isBlockLoaded(p)) return pause(grid, "Chunk unloaded");
                IBlockState s = world.getBlockState(p);
                Block b = s.getBlock();
                if (b.isAir(s, world, p)
                        || s.getMaterial().isLiquid()
                        || b.hasTileEntity(s)
                        || s.getBlockHardness(world, p) < 0
                        || b == Plant.deposit
                        || b == Reservoir.seep
                        || b instanceof Heavy.Cell) {
                    advance();
                    continue;
                }
                sync();
                // Leave a loaded neighborhood for drops and block removal notifications.
                if (!world.isAreaLoaded(p, 1)) return pause(grid, "Chunk edge");
                int key = Block.getStateId(s);
                if (key != targetState) {
                    targetState = key;
                    progress = 0;
                    markDirty();
                }
                if (progress < spec.ticks) {
                    if (!grid.supply(world, pos, power(), spec.watts))
                        return pause(grid, "Insufficient power");
                    progress++;
                    world.markChunkDirty(pos, this);
                    status = "Mining";
                    active(true);
                    if (progress < spec.ticks) return true;
                }
                if (world instanceof WorldServer
                        && MinecraftForge.EVENT_BUS.post(
                                new BlockEvent.BreakEvent(
                                        world,
                                        p,
                                        s,
                                        FakePlayerFactory.getMinecraft((WorldServer) world)))) {
                    advance();
                    return true;
                }
                NonNullList<ItemStack> drops = NonNullList.create();
                b.getDrops(drops, world, p, s, 0);
                ItemStackHandler plan = new ItemStackHandler(SLOTS);
                for (int i = 0; i < SLOTS; i++)
                    plan.setStackInSlot(i, output.getStackInSlot(i).copy());
                for (ItemStack drop : drops)
                    if (!ItemHandlerHelper.insertItemStacked(plan, drop.copy(), false).isEmpty())
                        return pause(grid, "Extract items");
                if (world.getBlockState(p) != s || !world.setBlockToAir(p))
                    return pause(grid, "Blocked");
                for (int i = 0; i < SLOTS; i++)
                    if (!ItemStack.areItemStacksEqual(
                            output.getStackInSlot(i), plan.getStackInSlot(i)))
                        output.setStackInSlot(i, plan.getStackInSlot(i));
                advance();
                return true;
            }
            active(false);
            status = cursor >= limit ? "Finished" : "Seeking";
            if (cursor >= limit || world.getTotalWorldTime() % 10 == 0) sync();
            return cursor < limit;
        }

        private NBTTagCompound location(NBTTagCompound tag) {
            tag.setInteger("Cursor", cursor);
            if (back != null) tag.setInteger("Back", back.getHorizontalIndex());
            return tag;
        }

        @Override
        public NBTTagCompound getUpdateTag() {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("id", DustToStars.ID + ":quarry");
            tag.setInteger("x", pos.getX());
            tag.setInteger("y", pos.getY());
            tag.setInteger("z", pos.getZ());
            return location(tag);
        }

        @Override
        public void handleUpdateTag(NBTTagCompound tag) {
            cursor = Math.max(0, tag.getInteger("Cursor"));
            back = tag.hasKey("Back") ? EnumFacing.byHorizontalIndex(tag.getInteger("Back")) : null;
        }

        @Override
        public SPacketUpdateTileEntity getUpdatePacket() {
            return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
        }

        @Override
        public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
            handleUpdateTag(packet.getNbtCompound());
        }

        @Override
        public AxisAlignedBB getRenderBoundingBox() {
            return new AxisAlignedBB(pos).grow(33, 65, 33);
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound tag) {
            tag.setTag("Mined", output.serializeNBT());
            tag.setInteger("Target", targetState);
            return location(super.writeToNBT(tag));
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
            super.readFromNBT(tag);
            handleUpdateTag(tag);
            targetState = tag.getInteger("Target");
            NBTTagCompound data = tag.getCompoundTag("Mined");
            data.setInteger("Size", SLOTS);
            output.deserializeNBT(data);
        }
    }
}
