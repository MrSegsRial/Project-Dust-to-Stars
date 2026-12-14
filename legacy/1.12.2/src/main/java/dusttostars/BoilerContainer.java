package dusttostars;

import dusttostars.PrimitiveSteamBoiler.BoilerTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

class BoilerContainer extends Container {
    private final BoilerTile tile;
    final int[] values = new int[6]; // Water, steam, degrees, remaining seconds per burner

    BoilerContainer(InventoryPlayer player, BoilerTile tile) {
        this.tile = tile;
        for (int i = 0; i < 3; i++) addSlotToContainer(new SlotItemHandler(tile.inventory, i, 40 + i * 22, 64));
        addSlotToContainer(new SlotItemHandler(tile.inventory, 3, 120, 64));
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
        sync(0, tile.cycle.water);
        sync(1, tile.steam.getFluidAmount());
        sync(2, tile.cycle.heat);
        for (int i = 0; i < 3; i++) sync(i + 3, Math.min(32767, tile.cycle.burn[i]));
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
        if (index < 4) {
            if (!mergeItemStack(stack, 4, 40, true)) return ItemStack.EMPTY;
            tile.markDirty();
        } else if (!BoilerTile.isFuel(stack) || !mergeItemStack(stack, 0, 3, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(player, stack);
        return original;
    }
}
