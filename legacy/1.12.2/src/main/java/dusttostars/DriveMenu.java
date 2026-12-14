package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.SlotItemHandler;

final class DriveMenu extends TelemetryMenu {
    final DiskHost host;
    final ComputerTile remote;
    final World world;
    final BlockPos anchor;
    final EntityPlayer user;
    final int count;
    private ResearchTile target;
    private ItemStack disk = ItemStack.EMPTY;
    private int operation, credit;

    DriveMenu(InventoryPlayer player, DiskHost host, ComputerTile remote) {
        this.host = host;
        this.remote = remote;
        user = player.player;
        DiskHost access = remote == null ? host : remote;
        world = access.getWorld();
        anchor = access.getPos();
        count = host.bays();
        for (int i = 0; i < count; i++)
            addSlotToContainer(
                    new SlotItemHandler(host.disks, i, 112 - count * 16 + i * 32, 31) {
                        @Override
                        public boolean isItemValid(ItemStack s) {
                            return HardDisk.valid(s);
                        }

                        @Override
                        public int getSlotStackLimit() {
                            return 1;
                        }
                    });
        for (int i = 0; i < 27; i++)
            addSlotToContainer(new Slot(player, i + 9, 39 + i % 9 * 18, 148 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 39 + i * 18, 206));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        if (p.world != world
                || !world.isBlockLoaded(anchor)
                || p.getDistanceSq(anchor.getX() + .5, anchor.getY() + .5, anchor.getZ() + .5) > 64)
            return false;
        if (remote == null) return !host.isInvalid() && world.getTileEntity(anchor) == host;
        return world.getTileEntity(anchor) == remote
                && (world.isRemote || FactoryWorld.bus(world).linked(remote, (ResearchTile) host));
    }

    @Override
    public ItemStack slotClick(int id, int button, ClickType type, EntityPlayer p) {
        return canInteractWith(p) ? super.slotClick(id, button, type, p) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int i) {
        if (i < 0 || i >= count + 36 || !canInteractWith(p)) return ItemStack.EMPTY;
        Slot slot = getSlot(i);
        ItemStack stack = slot.getStack();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack copy = stack.copy();
        if (i < count) {
            if (!mergeItemStack(stack, count, count + 36, true)) return ItemStack.EMPTY;
        } else if (!HardDisk.valid(stack) || !mergeItemStack(stack, 0, count, false))
            return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(p, stack);
        return copy;
    }

    private ResearchTile lab() {
        if (host instanceof ResearchTile) return (ResearchTile) host;
        return FactoryWorld.bus(world).storageTarget((ComputerTile) host);
    }

    void stop() {
        operation = credit = 0;
        disk = ItemStack.EMPTY;
        target = null;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (world.isRemote || !canInteractWith(p) || !p.inventory.getItemStack().isEmpty())
            return false;
        if (id == 0) {
            stop();
            return true;
        }
        if (id == 50) {
            stop();
            p.openGui(
                    DustToStars.instance,
                    remote != null ? 9 : host instanceof ResearchTile ? 8 : 7,
                    world,
                    anchor.getX(),
                    anchor.getY(),
                    anchor.getZ());
            return true;
        }
        if (id < 1 || id > count * 6 || operation != 0) return false;
        ResearchTile lab = lab();
        ItemStack stack = host.disks.getStackInSlot((id - 1) / 6);
        if (lab == null || lab.watts == 0 || !HardDisk.valid(stack)) return false;
        operation = id;
        disk = stack;
        target = lab;
        return true;
    }

    // Only run while a menu is open. Closing the screen leaves every moved byte in its new home.
    private void transfer(ResearchTile lab) {
        if (operation == 0) return;
        int slot = (operation - 1) / 6, field = (operation - 1) % 6 / 2;
        boolean write = (operation & 1) == 1;
        if (lab != target
                || lab.watts == 0
                || host.disks.getStackInSlot(slot) != disk
                || !HardDisk.valid(disk)) {
            stop();
            return;
        }
        long now = world.getTotalWorldTime();
        if (host.lastIO == now) return;
        host.lastIO = now;
        HardDisk h = (HardDisk) disk.getItem();
        credit += write ? h.write : h.read;
        if (credit < 20) return;
        int before = h.free(disk);
        int bytes = h.move(disk, lab.sd, field, write, credit / 20);
        credit %= 20;
        if (bytes > 0) {
            if (host instanceof ComputerTile)
                FactoryWorld.bus(world).spaceChanged((ComputerTile) host, h, before, h.free(disk));
            world.markChunkDirty(host.getPos(), host);
            if (lab != host) world.markChunkDirty(lab.getPos(), lab);
        }
        if (bytes == 0
                || (write
                        ? (lab.sd[field] == 0 || h.free(disk) == 0)
                        : HardDisk.data(disk, field) == 0)) stop();
    }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        stop();
        super.onContainerClosed(p);
    }

    @Override
    public void detectAndSendChanges() {
        if (!world.isRemote) {
            if (!canInteractWith(user)) {
                stop();
                return;
            }
            ResearchTile lab = lab();
            transfer(lab);
            sync(0, lab == null ? 0 : lab.watts == 0 ? 1 : 2);
            for (int i = 0; i < 3; i++) sync(i + 1, lab == null ? 0 : lab.sd[i]);
            sync(4, operation);
            if (lab != null) {
                sync(5, lab.getPos().getX());
                sync(6, lab.getPos().getY());
                sync(7, lab.getPos().getZ());
            }
        }
        super.detectAndSendChanges();
    }
}
