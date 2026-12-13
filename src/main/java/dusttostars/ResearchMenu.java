package dusttostars;

import static dusttostars.Research.*;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.SlotItemHandler;

class ResearchMenu extends TelemetryMenu {
    final ResearchTile tile;
    final ComputerTile terminal;
    final World world;
    final BlockPos anchor;

    ResearchMenu(InventoryPlayer inv, ResearchTile t, ComputerTile remote) {
        tile = t;
        terminal = remote;
        ElectricTile access = remote == null ? t : remote;
        anchor = access.getPos();
        world = access.getWorld();
        for (int i = 0; i < 4; i++)
            addSlotToContainer(
                    new SlotItemHandler(t.samples, i, 12 + 24 * i, 48) {
                        @Override
                        public boolean isItemValid(ItemStack s) {
                            return sample(s);
                        }

                        @Override
                        public void onSlotChanged() {
                            if (!world.isRemote) tile.markDirty();
                        }
                    });
        for (int i = 0; i < 27; i++)
            addSlotToContainer(new Slot(inv, i + 9, 10 + i % 9 * 18, 148 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, 10 + i * 18, 207));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        if (p.world != world
                || !world.isBlockLoaded(anchor)
                || p.getDistanceSq(anchor.getX() + .5, anchor.getY() + .5, anchor.getZ() + .5) > 64)
            return false;
        if (terminal == null) return !tile.isInvalid() && world.getTileEntity(anchor) == tile;
        return world.getTileEntity(anchor) == terminal
                && (world.isRemote || FactoryWorld.bus(world).linked(terminal, tile));
    }

    @Override
    public ItemStack slotClick(int slot, int button, ClickType type, EntityPlayer player) {
        return canInteractWith(player)
                ? super.slotClick(slot, button, type, player)
                : ItemStack.EMPTY;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int i) {
        if (!canInteractWith(p) || i < 0 || i >= 40) return ItemStack.EMPTY;
        Slot s = getSlot(i);
        ItemStack stack = s.getStack(), before = stack.copy();
        if (stack.isEmpty()
                || (i < 4
                        ? !mergeItemStack(stack, 4, 40, true)
                        : !sample(stack) || !mergeItemStack(stack, 0, 4, false)))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) s.putStack(ItemStack.EMPTY);
        else s.onSlotChanged();
        s.onTake(p, stack);
        return before;
    }

    static int encode(Job j) {
        return j == null ? 0 : j.analysis() ? 1 + analyses.indexOf(j) : 61 + projects.indexOf(j);
    }

    static Job decode(int id) {
        if (id > 0 && id <= analyses.size()) return analyses.get(id - 1);
        return id > 60 && id <= 60 + projects.size() ? projects.get(id - 61) : null;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (world.isRemote || !canInteractWith(p)) return false;
        if (id == 124 && p.inventory.getItemStack().isEmpty()) {
            p.openGui(
                    DustToStars.instance,
                    terminal == null ? 10 : 11,
                    world,
                    anchor.getX(),
                    anchor.getY(),
                    anchor.getZ());
            return true;
        }
        if (id < 0) return tile.reorder(id);
        if (id <= 120) return tile.start(decode(id));
        if (tile.job == null || encode(tile.job) != values[4]) return false;
        if (id == 121 || id == 122) {
            tile.paused = id == 121;
            tile.markDirty();
            return true;
        }
        if (id == 123) {
            tile.clear();
            return true;
        }
        return false;
    }

    @Override
    public void detectAndSendChanges() {
        if (!world.isRemote && terminal != null && !FactoryWorld.bus(world).linked(terminal, tile))
            return;
        super.detectAndSendChanges();
        if (world.isRemote || tile.isInvalid() || !world.isBlockLoaded(tile.getPos())) return;
        DataBus.Pool pool = FactoryWorld.bus(world).totals(world, tile.getPos());
        for (int i = 0; i < 3; i++) sync(i, tile.sd[i]);
        sync(3, FactoryWorld.discoveries(world).flags);
        sync(4, encode(tile.job));
        sync(5, tile.job == null ? 0 : tile.work * 1000 / tile.job.total());
        sync(6, tile.status.ordinal());
        sync(7, tile.watts);
        sync(8, tile.paused ? 1 : 0);
        sync(32, pool.bits);
        sync(9, pool.connected);
        sync(10, pool.online);
        sync(11, pool.cpu);
        sync(12, pool.gpu);
        sync(13, pool.bytes);
        sync(14, pool.latency);
        sync(15, pool.watts);
        sync(16, pool.wired ? 1 : 0);
        sync(17, pool.free);
        sync(18, pool.read);
        sync(19, pool.write);
        for (int i = 0; i < ResearchTile.LIMIT; i++)
            sync(20 + i, i < tile.queue.size() ? encode(tile.queue.get(i)) : 0);
        sync(
                28,
                tile.job == null || tile.status != State.RUN ? 0 : tile.job.speed(pool, tile.work));
        sync(29, tile.job == null ? 0 : tile.job.remaining(pool, tile.work));
        sync(30, tile.diskWatts);
        sync(31, tile.job == null ? 0 : tile.job.stage(tile.work));
    }

    DataBus.Pool snapshot() {
        DataBus.Pool p = new DataBus.Pool();
        p.bits = (int) values[32];
        p.online = values[10];
        p.cpu = values[11];
        p.gpu = values[12];
        p.bytes = values[13];
        p.latency = values[14];
        p.free = values[17];
        p.read = values[18];
        p.write = values[19];
        return p;
    }
}
