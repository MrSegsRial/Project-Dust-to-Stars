package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

class BenchMenu extends Container {
    final Electronics.Bench bench;
    final EntityPlayer viewer;
    boolean locked;
    int selected = -1, progress = -1;

    BenchMenu(InventoryPlayer player, Electronics.Bench b) {
        bench = b;
        viewer = player.player;
        for (int i = 0; i < 8; i++)
            addSlotToContainer(
                    new SlotItemHandler(b.inv, i, 12 + (i % 4) * 24, 42 + i / 4 * 26) {
                        @Override
                        public boolean isItemValid(ItemStack stack) {
                            return b.inv.isItemValid(getSlotIndex(), stack);
                        }
                    });
        addSlotToContainer(
                new SlotItemHandler(b.inv, 8, 133, 51) {
                    @Override
                    public boolean isItemValid(ItemStack s) {
                        return false;
                    }
                });
        for (int i = 0; i < 27; i++)
            addSlotToContainer(new Slot(player, i + 9, 8 + i % 9 * 18, 120 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 8 + i * 18, 178));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return !bench.isInvalid()
                && p.world == bench.getWorld()
                && p.world.getTileEntity(bench.getPos()) == bench
                && p.getDistanceSq(
                                bench.getPos().getX() + .5,
                                bench.getPos().getY() + .5,
                                bench.getPos().getZ() + .5)
                        <= 64;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (!canInteractWith(p) || p.world.isRemote) return false;
        if (id >= 70) {
            if (!transfer(bench, p.inventory.mainInventory, id - 70, true)) return false;
            p.inventory.markDirty();
            return true;
        }
        if (id >= 10 && id < 10 + Electronics.recipes.length) {
            int next = id - 10;
            if (next != bench.selected) {
                bench.selected = next;
                bench.progress = 0;
                bench.markDirty();
            }
            return true;
        }
        return bench.action(id, p.isCreative());
    }

    // Dry run and server commit share validation. Recipe indices are the only client input.
    static boolean transfer(
            Electronics.Bench b, java.util.List<ItemStack> inventory, int index, boolean commit) {
        if (index < 0 || index >= Electronics.recipes.length || !b.inv.getStackInSlot(8).isEmpty())
            return false;
        Electronics.Recipe r = Electronics.recipes[index];
        int[] remaining = new int[inventory.size()];
        for (int j = 0; j < remaining.length; j++) remaining[j] = inventory.get(j).getCount();
        ItemStack[] planned = new ItemStack[8];
        for (int i = 0; i < 8; i++) {
            ItemStack want = r.part(i), have = b.inv.getStackInSlot(i);
            if (!have.isEmpty()
                    && !net.minecraftforge.items.ItemHandlerHelper.canItemStacksStack(have, want))
                return false;
            int missing = want.getCount() - have.getCount();
            if (missing <= 0) continue;
            for (int j = 0; j < remaining.length && missing > 0; j++) {
                if (remaining[j] == 0
                        || !net.minecraftforge.items.ItemHandlerHelper.canItemStacksStack(
                                inventory.get(j), want)) continue;
                int n = Math.min(missing, remaining[j]);
                remaining[j] -= n;
                missing -= n;
            }
            if (missing > 0) return false;
            planned[i] = want.copy();
        }
        if (commit) {
            if (b.selected != index) b.progress = 0;
            b.selected = index;
            for (int j = 0; j < remaining.length; j++)
                if (inventory.get(j).getCount() != remaining[j]) {
                    if (remaining[j] == 0) inventory.set(j, ItemStack.EMPTY);
                    else inventory.get(j).setCount(remaining[j]);
                }
            for (int i = 0; i < 8; i++) if (planned[i] != null) b.inv.setStackInSlot(i, planned[i]);
            b.markDirty();
        }
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (bench.getWorld().isRemote) return;
        boolean block =
                !Technology.allows(
                        bench.getWorld(),
                        bench.recipe().output,
                        viewer != null && viewer.isCreative());
        for (IContainerListener l : listeners) {
            if (block != locked) l.sendWindowProperty(this, 2, block ? 1 : 0);
            if (selected != bench.selected) l.sendWindowProperty(this, 0, bench.selected);
            if (progress != bench.progress) l.sendWindowProperty(this, 1, bench.progress);
        }
        locked = block;
        selected = bench.selected;
        progress = bench.progress;
    }

    @Override
    public void updateProgressBar(int id, int value) {
        if (id == 0) bench.selected = value;
        else if (id == 2) locked = value != 0;
        else bench.progress = value;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = inventorySlots.get(index);
        ItemStack s = slot.getStack(), copy = s.copy();
        if (s.isEmpty()) return ItemStack.EMPTY;
        if (index < 9) {
            if (!mergeItemStack(s, 9, 45, true)) return ItemStack.EMPTY;
        } else {
            int i = 0;
            while (i < 8 && !bench.inv.isItemValid(i, s)) i++;
            if (i == 8 || !mergeItemStack(s, i, i + 1, false)) return ItemStack.EMPTY;
        }
        if (s.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(p, s);
        bench.markDirty();
        return copy;
    }
}
