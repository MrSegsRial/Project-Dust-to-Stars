package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;

final class Warehouse extends Container {
    final FactoryBlock.Large crate;
    int page;

    Warehouse(InventoryPlayer inv, FactoryBlock.Large c) {
        crate = c;
        for (int i = 0; i < 54; i++) addSlotToContainer(slot(i));
        for (int i = 0; i < 36; i++)
            addSlotToContainer(
                    new Slot(
                            inv,
                            i < 27 ? i + 9 : i - 27,
                            8 + i % 9 * 18,
                            i < 27 ? 136 + i / 9 * 18 : 194));
    }

    Slot slot(int i) {
        return new Slot(crate, page * 54 + i, 8 + i % 9 * 18, 24 + i / 9 * 18);
    }

    void change(int p) {
        page = p;
        for (int i = 0; i < 54; i++) {
            Slot s = slot(i);
            s.slotNumber = i;
            inventorySlots.set(i, s);
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return p.world == crate.getWorld()
                && !crate.isInvalid()
                && p.world.isBlockLoaded(crate.getPos())
                && crate.isUsableByPlayer(p);
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (!canInteractWith(p)
                || !p.inventory.getItemStack().isEmpty()
                || id < 0
                || id > 1
                || id == page) return false;
        change(id);
        for (IContainerListener l : listeners) l.sendWindowProperty(this, 0, page);
        for (int i = 0; i < 54; i++) {
            ItemStack s = getSlot(i).getStack().copy();
            inventoryItemStacks.set(i, s);
            for (IContainerListener l : listeners) l.sendSlotContents(this, i, s);
        }
        return true;
    }

    @Override
    public void updateProgressBar(int id, int v) {
        if (id == 0 && (v == 0 || v == 1)) change(v);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int i) {
        if (!canInteractWith(p) || i < 0 || i >= 90) return ItemStack.EMPTY;
        Slot s = getSlot(i);
        ItemStack stack = s.getStack(), copy = stack.copy();
        if (stack.isEmpty()
                || !(i < 54
                        ? mergeItemStack(stack, 54, 90, true)
                        : mergeItemStack(stack, 0, 54, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) s.putStack(ItemStack.EMPTY);
        else s.onSlotChanged();
        s.onTake(p, stack);
        return copy;
    }
}
