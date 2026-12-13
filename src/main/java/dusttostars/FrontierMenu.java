package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.*;

import java.util.Arrays;

final class FrontierMenu extends TelemetryMenu {
    static final String[] quarryStates = {
        "Waiting",
        "Research required",
        "Powered 16-bit host required",
        "Storage full",
        "Chunk unloaded",
        "Chunk edge",
        "Insufficient power",
        "Extract items",
        "Blocked",
        "Mining",
        "Finished",
        "Seeking"
    };
    static final String[] states = {
        "Processing",
        "Supply inputs",
        "Research locked",
        "Invalid wafer",
        "Clear outputs",
        "Waiting for power",
        "Supply water",
        "Check structure",
        "Idle"
    };
    private int seen = -1;
    final ElectricTile tile;
    final Quarry.Tile quarry;
    final Plant plant;
    final int count;
    final String id;

    FrontierMenu(InventoryPlayer inv, ElectricTile t) {
        tile = t;
        quarry = t instanceof Quarry.Tile ? (Quarry.Tile) t : null;
        plant = t instanceof Plant ? (Plant) t : null;
        id = t.getBlockType().getRegistryName().getPath();
        if (quarry != null) {
            for (int i = 0; i < 20; i++)
                machineSlot(quarry.output, i, 19 + 20 * (i % 10), 79 + 19 * (i / 10), false);
        } else if (Fabrication.fab(id)) {
            int inputs = id.equals(Fabrication.DICE) ? 2 : 3;
            for (int i = 0; i < inputs; i++) machineSlot(plant.slots, i, 13 + 21 * i, 47, true);
            for (int i = 0; i < (inputs == 2 ? 4 : 1); i++)
                machineSlot(plant.slots, 8 - i, 202 - i * 20, 47, false);
        }
        count = inventorySlots.size();
        for (int i = 0; i < 36; i++)
            addSlotToContainer(
                    new Slot(
                            inv,
                            i < 27 ? i + 9 : i - 27,
                            35 + 18 * (i % 9),
                            i < 27 ? 124 + 18 * (i / 9) : 182));
    }

    void machineSlot(ItemStackHandler h, int index, int x, int y, boolean input) {
        addSlotToContainer(
                new SlotItemHandler(h, index, x, y) {
                    @Override
                    public boolean isItemValid(ItemStack s) {
                        return input && h.isItemValid(index, s);
                    }
                });
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return !tile.isInvalid()
                && tile.getWorld() == p.world
                && p.world.isBlockLoaded(tile.getPos())
                && p.world.getTileEntity(tile.getPos()) == tile
                && p.getDistanceSqToCenter(tile.getPos()) <= 64;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int i) {
        Slot slot = getSlot(i);
        ItemStack in = slot.getStack(), old = in.copy();
        if (in.isEmpty()) return ItemStack.EMPTY;
        if (i < count) {
            if (!mergeItemStack(in, count, count + 36, true)) return ItemStack.EMPTY;
        } else {
            if (!Fabrication.fab(id)) return ItemStack.EMPTY;
            int j = 0;
            while (j < count && !getSlot(j).isItemValid(in)) j++;
            if (j >= count || !mergeItemStack(in, j, j + 1, false)) return ItemStack.EMPTY;
        }
        if (in.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(p, in);
        tile.markDirty();
        tile.wake();
        return old;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int n) {
        if (plant != null
                && plant.tank()
                && canInteractWith(p)
                && !p.world.isRemote
                && n == 5
                && plant.storageReady()) {
            FluidBank bank = plant.bank();
            bank.export = !bank.export;
            bank.changed();
            plant.wake();
            return true;
        }
        if (!canInteractWith(p)
                || !id.equals(Fabrication.PHOTO)
                || n < 0
                || n >= 4
                || plant.progress != 0
                || p.world.isRemote) return false;
        plant.selected = n;
        plant.markDirty();
        plant.wake();
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (tile.getWorld().isRemote) return;
        sync(0, tile.progress);
        sync(1, tile.power().energy / 20);
        sync(2, tile.running() ? tile.power().limit : 0);
        if (quarry != null) {
            sync(3, quarry.cursor);
            sync(4, Math.max(0, Arrays.asList(quarryStates).indexOf(quarry.status)));
            sync(6, quarry.power().actual);
            sync(5, Quarry.computing.ready(quarry, 16) ? 1 : 0);
            return;
        }
        sync(3, plant.selected);
        sync(
                4,
                !plant.allowed(id)
                        ? 2
                        : plant.getBlockType() instanceof Heavy && !plant.complete
                                ? 7
                                : plant.stop == 0 && !plant.running() ? 8 : plant.stop);
        if (plant.tank()) {
            FluidBank bank = plant.bank();
            if (bank.revision != seen
                    && !listeners.isEmpty()
                    && (seen < 0 || plant.getWorld().getTotalWorldTime() % 5 == 0)) {
                seen = bank.revision;
                net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
                tag.setTag("Compartments", bank.save());
                for (IContainerListener l : listeners)
                    if (l instanceof EntityPlayerMP)
                        ((EntityPlayerMP) l)
                                .connection.sendPacket(
                                        new net.minecraft.network.play.server
                                                .SPacketUpdateTileEntity(plant.getPos(), 0, tag));
            }
            return;
        }
        sync(5, plant.water);
        for (int i = 0; i < Petroleum.COUNT; i++) sync(6 + i, plant.fluids[i]);
        sync(15, Fabrication.ticks(plant));
        sync(16, Fabrication.density(plant));
    }
}
