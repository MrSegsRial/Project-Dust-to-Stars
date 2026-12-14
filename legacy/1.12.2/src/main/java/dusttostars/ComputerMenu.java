package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

class ComputerMenu extends TelemetryMenu {
    final ComputerTile tile;

    static final int[][] positions = {
        {12, 35}, {45, 35}, {78, 35}, {12, 69}, {34, 69}, {56, 69}, {78, 69}, {12, 103}, {60, 103}
    };

    ComputerMenu(InventoryPlayer player, ComputerTile t) {
        tile = t;
        for (int i = 0; i < 9; i++)
            addSlotToContainer(
                    new SlotItemHandler(t.parts, i, positions[i][0], positions[i][1]) {
                        @Override
                        public boolean canTakeStack(EntityPlayer player) {
                            return (getSlotIndex() != 0 || t.boardFree())
                                    && super.canTakeStack(player);
                        }

                        @Override
                        public boolean isItemValid(ItemStack stack) {
                            return t.parts.isItemValid(getSlotIndex(), stack);
                        }

                        @Override
                        public int getSlotStackLimit() {
                            return 1;
                        }
                    });
        for (int i = 0; i < 27; i++)
            addSlotToContainer(new Slot(player, i + 9, 56 + i % 9 * 18, 143 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(player, i, 56 + i * 18, 201));
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return !tile.isInvalid()
                && p.world == tile.getWorld()
                && p.world.getTileEntity(tile.getPos()) == tile
                && p.getDistanceSq(
                                tile.getPos().getX() + .5,
                                tile.getPos().getY() + .5,
                                tile.getPos().getZ() + .5)
                        <= 64;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = getSlot(index);
        ItemStack s = slot.getStack();
        if (s.isEmpty() || !slot.canTakeStack(p)) return ItemStack.EMPTY;
        ItemStack copy = s.copy();
        if (index < 9) {
            if (!mergeItemStack(s, 9, 45, true)) return ItemStack.EMPTY;
        } else {
            int i = 0;
            while (i < 9 && (getSlot(i).getHasStack() || !getSlot(i).isItemValid(s))) i++;
            if (i == 9) return ItemStack.EMPTY;
            getSlot(i).putStack(s.splitStack(1));
        }
        if (s.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        slot.onTake(p, s);
        return copy;
    }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (id == 2
                && !p.world.isRemote
                && canInteractWith(p)
                && p.inventory.getItemStack().isEmpty()) {
            net.minecraft.util.math.BlockPos a = tile.getPos();
            p.openGui(DustToStars.instance, 10, p.world, a.getX(), a.getY(), a.getZ());
            return true;
        }
        if (id != 1
                || p.world.isRemote
                || !canInteractWith(p)
                || !p.inventory.getItemStack().isEmpty()
                || FactoryWorld.bus(p.world).station(tile) == null) return false;
        net.minecraft.util.math.BlockPos a = tile.getPos();
        p.openGui(DustToStars.instance, 9, p.world, a.getX(), a.getY(), a.getZ());
        return true;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (tile.getWorld().isRemote) return;
        ComputerTile.Stats s = tile.stats();
        sync(0, tile.status().ordinal());
        sync(1, s.cpu);
        sync(2, s.gpu);
        sync(3, s.bytes);
        sync(4, s.latency);
        sync(5, s.watts);
        sync(6, s.capacity);
        sync(7, s.throttled ? 1 : 0);
        DataBus.Pool pool =
                FactoryWorld.bus(tile.getWorld()).totals(tile.getWorld(), tile.getPos());
        sync(8, pool.wired ? 1 : 0);
        sync(9, pool.connected);
        sync(10, pool.online);
        sync(11, pool.cpu);
        sync(12, pool.gpu);
        sync(13, pool.bytes);
        sync(14, pool.watts);
        sync(16, pool.free);
        sync(17, pool.read);
        sync(18, pool.write);
        sync(15, FactoryWorld.bus(tile.getWorld()).station(tile) != null ? 1 : 0);
    }
}
