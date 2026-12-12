package dusttostars;

import dusttostars.Kiln.KilnTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

class KilnContainer extends Container {
    private final KilnTile tile;
    final int[] values = new int[3];
    final boolean steel, improved;

    KilnContainer(InventoryPlayer player, KilnTile tile) {
        this.tile = tile;
        steel = tile.steel();
        improved = tile.getBlockType() == Factory.IMPROVED;
        addSlotToContainer(new SlotItemHandler(tile.inventory, 0, steel ? 18 : 38, 38));
        if (steel) addSlotToContainer(new SlotItemHandler(tile.inventory, 1, 59, 38));
        addSlotToContainer(new SlotItemHandler(tile.inventory, 2, steel ? 136 : 124, 38));
        if (!steel) addSlotToContainer(new SlotItemHandler(tile.inventory,3,145,38));
        for (int i = 0; i < 27; i++)
            addSlotToContainer(new Slot(player, i + 9, 8 + i % 9 * 18, 100 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 8 + i * 18, 158));
    }

    @Override public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld().getTileEntity(tile.getPos()) == tile &&
                player.getDistanceSq(tile.getPos().getX() + .5, tile.getPos().getY() + .5, tile.getPos().getZ() + .5) <= 64;
    }

    @Override public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (tile.getWorld().isRemote) return;

        sync(1, tile.cycle.progress);
        sync(2, tile.status.ordinal());
    }

    private void sync(int id, int value) {
        if (values[id] == value) return;
        values[id] = value;
        for (IContainerListener listener : listeners) listener.sendWindowProperty(this, id, value);
    }

    @Override public void updateProgressBar(int id, int value) { values[id] = value; }

    @Override public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (!slot.getHasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack(), original = stack.copy();
        int start = 3;
        if (index < start) {
            if (!mergeItemStack(stack, start, start + 36, true)) return ItemStack.EMPTY;
        } else {
            int target = tile.inventory.isItemValid(0, stack) ? 0 : 1;
            if (!tile.inventory.isItemValid(target, stack) || !mergeItemStack(stack, target, target + 1, false))
                return ItemStack.EMPTY;
        }
        tile.markDirty();
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(player, stack);
        return original;
    }
}
