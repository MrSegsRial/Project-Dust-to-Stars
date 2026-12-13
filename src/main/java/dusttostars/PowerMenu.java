package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

class PowerMenu extends Container {
    final ElectricTile tile;
    final PowerGrid.Role role;
    final long[] data = new long[6];

    PowerMenu(InventoryPlayer player, ElectricTile tile) {
        this.tile = tile;
        role = tile.power().role;
        if (role == PowerGrid.Role.LOAD) {
            addSlotToContainer(new SlotItemHandler(tile.inventory, 0, 18, 54));
            addSlotToContainer(
                    new SlotItemHandler(tile.inventory, 1, 142, 54) {
                        @Override
                        public boolean isItemValid(ItemStack stack) {
                            return false;
                        }
                    });
            for (int i = 0; i < 27; i++)
                addSlotToContainer(new Slot(player, i + 9, 8 + i % 9 * 18, 99 + i / 9 * 18));
            for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 8 + i * 18, 157));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return p.world == tile.getWorld()
                && !tile.isInvalid()
                && p.getDistanceSq(
                                tile.getPos().getX() + .5,
                                tile.getPos().getY() + .5,
                                tile.getPos().getZ() + .5)
                        <= 64;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = inventorySlots.get(index);
        ItemStack s = slot.getStack(), copy = s.copy();
        if (s.isEmpty()) return ItemStack.EMPTY;
        if (index < 2
                ? !mergeItemStack(s, 2, 38, true)
                : !tile.inventory.isItemValid(0, s) || !mergeItemStack(s, 0, 1, false))
            return ItemStack.EMPTY;
        if (s.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(p, s);
        if (!p.world.isRemote) {
            tile.markDirty();
            tile.wake();
        }
        return copy;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (tile.getWorld().isRemote) return;
        PowerGrid.Port p = tile.power();
        sync(0, p.energy);
        sync(1, p.capacity);
        sync(2, p.limit);
        sync(3, role == PowerGrid.Role.LOAD ? tile.progress : tile.steam);
        if (role == PowerGrid.Role.LOAD) sync(5, tile.reason());
        else if (role == PowerGrid.Role.SOURCE)
            sync(5, tile.running() ? 1 : p.capacity - p.energy < p.limit ? 2 : 0);
        sync(4, role == PowerGrid.Role.LOAD ? tile.duration() : Electrical.tank);
    }

    private void sync(int i, long value) {
        long delta = data[i] ^ value;
        data[i] = value;
        for (int j = 0; j < 4; j++)
            if (((delta >>> (16 * j)) & 65535) != 0)
                for (IContainerListener l : listeners)
                    l.sendWindowProperty(this, 4 * i + j, (int) (value >>> (16 * j)) & 65535);
    }

    @Override
    public void updateProgressBar(int id, int v) {
        int shift = id % 4 * 16;
        data[id / 4] = (data[id / 4] & ~(65535L << shift)) | ((v & 65535L) << shift);
    }
}
