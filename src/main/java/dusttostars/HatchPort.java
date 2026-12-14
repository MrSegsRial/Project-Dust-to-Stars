package dusttostars;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

// Resolve on access so breaking a wall cannot leave a live pointer to the controller.
final class HatchPort implements IItemHandler {
    private final SteamUnit hatch;
    private final boolean input;

    HatchPort(SteamUnit hatch) {
        this.hatch = hatch;
        input = hatch.kind == SteamWorks.Kind.IN;
    }

    private IItemHandler target() {
        return hatch.isRemoved() || hatch.getLevel() == null || hatch.getLevel().isClientSide
                ? null
                : hatch.hatch();
    }

    @Override
    public int getSlots() {
        return 2;
    }

    @Override
    public int getSlotLimit(int i) {
        return 64;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        IItemHandler h = target();
        return h == null ? ItemStack.EMPTY : h.getStackInSlot(input ? i : i + 2);
    }

    @Override
    public boolean isItemValid(int i, ItemStack s) {
        IItemHandler h = target();
        return input && h != null && h.isItemValid(i, s);
    }

    @Override
    public ItemStack insertItem(int i, ItemStack s, boolean sim) {
        IItemHandler h = target();
        return !input || h == null ? s : h.insertItem(i, s, sim);
    }

    @Override
    public ItemStack extractItem(int i, int n, boolean sim) {
        IItemHandler h = target();
        return input || h == null ? ItemStack.EMPTY : h.extractItem(i + 2, n, sim);
    }
}
