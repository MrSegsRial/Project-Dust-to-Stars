package dusttostars;

import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.items.ItemStackHandler;

/** A separate inventory keeps legacy component and sample slot indices stable. */
public abstract class DiskHost extends ElectricTile {
    abstract int bays();

    final ItemStackHandler disks =
            new ItemStackHandler(6) {
                @Override
                public int getSlots() {
                    return bays();
                }

                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }

                @Override
                public boolean isItemValid(int i, ItemStack s) {
                    return i >= 0 && i < bays() && HardDisk.valid(s);
                }

                @Override
                public ItemStack insertItem(int i, ItemStack s, boolean simulate) {
                    return isItemValid(i, s) ? super.insertItem(i, s, simulate) : s;
                }

                @Override
                protected void onContentsChanged(int slot) {
                    diskChanged();
                }
            };
    // All viewers share the same controller. Reopening or double-clicking cannot double its rate.
    long lastIO = Long.MIN_VALUE;

    int diskWatts;

    void rating() {
        diskWatts = 0;
        for (int i = 0; i < 6; i++) {
            ItemStack s = disks.getStackInSlot(i);
            if (HardDisk.valid(s)) diskWatts += ((HardDisk) s.getItem()).watts;
        }
    }

    void diskChanged() {
        rating();
        if (world == null || world.isRemote || isInvalid()) return;
        world.markChunkDirty(pos, this);
        if (this instanceof ComputerTile && ((ComputerTile) this).server())
            FactoryWorld.bus(world).dirty(pos);
    }

    void dropDisks() {
        for (int i = 0; i < bays(); i++) {
            ItemStack disk = disks.extractItem(i, 1, false);
            if (!disk.isEmpty())
                InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), disk);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound n) {
        n.setTag("HardDisks", disks.serializeNBT());
        return super.writeToNBT(n);
    }

    @Override
    public void readFromNBT(NBTTagCompound n) {
        super.readFromNBT(n);
        NBTTagCompound saved = n.getCompoundTag("HardDisks");
        // Forge deserializes the backing array before the block type is available.
        saved.setInteger("Size", 6);
        disks.deserializeNBT(saved);
        rating();
    }
}
