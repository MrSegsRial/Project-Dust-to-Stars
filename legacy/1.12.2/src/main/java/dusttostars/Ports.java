package dusttostars;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.*;

/** Expose only the permitted direction of each GUI slot to automation. */
final class Ports implements IItemHandler {
    private final ItemStackHandler inventory;
    private final int inputs, outputs;

    Ports(ItemStackHandler inventory, int inputs, int outputs) {
        this.inventory = inventory;
        this.inputs = inputs;
        this.outputs = outputs;
    }

    @Override
    public int getSlots() {
        return inventory.getSlots();
    }

    @Override
    public int getSlotLimit(int i) {
        return inventory.getSlotLimit(i);
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return inventory.getStackInSlot(i);
    }

    @Override
    public boolean isItemValid(int i, ItemStack stack) {
        return (inputs & (1 << i)) != 0 && inventory.isItemValid(i, stack);
    }

    @Override
    public ItemStack insertItem(int i, ItemStack stack, boolean simulate) {
        return isItemValid(i, stack) ? inventory.insertItem(i, stack, simulate) : stack;
    }

    @Override
    public ItemStack extractItem(int i, int count, boolean simulate) {
        return (outputs & (1 << i)) != 0
                ? inventory.extractItem(i, count, simulate)
                : ItemStack.EMPTY;
    }

    static IItemHandler at(World w, BlockPos p, EnumFacing side) {
        if (!w.isBlockLoaded(p)) return null;
        TileEntity tile = w.getTileEntity(p);
        return tile == null
                ? null
                : tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side);
    }
}
