package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

final class PlantMenu extends TelemetryMenu {
    final Plant t;

    PlantMenu(InventoryPlayer inv, Plant tile) {
        t = tile;
        for (int i = 0; i < 9; i++)
            addSlotToContainer(
                    new SlotItemHandler(
                            t.slots,
                            i,
                            i == 8 ? 201 : 15 + i % 4 * 26,
                            i == 8 ? 70 : 54 + i / 4 * 28) {
                        @Override
                        public boolean isEnabled() {
                            int slot = getSlotIndex();
                            if (getHasStack()) return true;
                            if (t.id().equals(Petroleum.BOILER)) return slot == 0 || slot == 8;
                            if (t.id().equals("coal_generator") || t.id().equals(Petroleum.MIXER))
                                return slot == 0;
                            return t.recipe() != null
                                    && (slot == 8 || slot < t.recipe().inputs.size());
                        }

                        @Override
                        public boolean isItemValid(ItemStack s) {
                            return t.slots.isItemValid(getSlotIndex(), s);
                        }
                    });
        for (int i = 0; i < 36; i++)
            addSlotToContainer(
                    new Slot(
                            inv,
                            i < 27 ? 9 + i : i - 27,
                            37 + i % 9 * 18,
                            i < 27 ? 136 + i / 9 * 18 : 194));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return !t.isInvalid()
                && p.world == t.getWorld()
                && p.world.isBlockLoaded(t.getPos())
                && p.world.getTileEntity(t.getPos()) == t
                && p.getDistanceSqToCenter(t.getPos()) <= 64;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (!canInteractWith(p) || p.world.isRemote || id < 0 || id >= t.choices()) return false;
        if (t.selected != id) {
            if (t.combined() && t.pending > 0) {
                int channel = t.refining() ? 0 : 2;
                if (t.fluids[channel] + t.pending > 8000) return false;
                t.fluids[channel] += t.pending;
                t.pending = 0;
            }
            t.selected = id;
            t.progress = 0;
            t.markDirty();
            t.wake();
        }
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int i) {
        Slot s = getSlot(i);
        ItemStack in = s.getStack(), old = in.copy();
        if (in.isEmpty()) return ItemStack.EMPTY;
        if (i < 9) {
            if (!mergeItemStack(in, 9, 45, true)) return ItemStack.EMPTY;
        } else {
            int k = 0;
            while (k < 8 && !getSlot(k).isItemValid(in)) k++;
            if (k == 8 || !mergeItemStack(in, k, k + 1, false)) return ItemStack.EMPTY;
        }
        if (in.isEmpty()) s.putStack(ItemStack.EMPTY);
        else s.onSlotChanged();
        s.onTake(p, in);
        t.markDirty();
        t.wake();
        return old;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (t.getWorld().isRemote) return;
        sync(
                7,
                !t.allowed(t.id())
                        ? 1
                        : t.recipe() != null && !t.allowed(t.recipe().output) ? 2 : 0);
        sync(8, t.reason());
        if (t.id().equals("oil_extractor")) {
            net.minecraft.util.math.BlockPos at = t.tap();
            Reservoir.Field f = Reservoir.at(t.getWorld()).fields.get(Reservoir.key(at));
            if (t.getWorld().getBlockState(at).getBlock() != Plant.deposit
                    && t.getWorld().getBlockState(at).getBlock() != Reservoir.seep) f = null;
            sync(9, f == null ? 0 : f.remaining);
            sync(10, f == null ? 0 : t.getPos().getY() - f.center.getY());
        }
        sync(0, t.selected);
        sync(1, t.progress);
        sync(2, t.power().energy / 20);
        sync(3, t.steam);
        for (int i = 0; i < Petroleum.COUNT; i++) {
            sync(11 + i, t.fluids[i]);
            sync(18 + i, t.intake[i]);
        }
        sync(25, t.water);
        sync(26, t.vapor);
        sync(27, t.credit);
        sync(28, t.fuelChannel);
        sync(29, t.running() ? t.flow : 0);
        sync(30, t.running() ? 1 : 0);
        sync(31, t.pending);
        sync(32, t.complete ? 1 : 0);
        sync(33, t.id().equals(Petroleum.MIXER) && !t.allowedTechnology("performance") ? 1 : 0);
    }
}
