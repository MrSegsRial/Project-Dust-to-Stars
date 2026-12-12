package dusttostars;

import static dusttostars.Electrical.*;
import static dusttostars.PowerGrid.*;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;

public class ElectricTile extends TileEntity implements PowerGrid.Endpoint {
    private Port port;
    private long saved;
    int steam, progress, phase;
    private ItemStack input = ItemStack.EMPTY, result = ItemStack.EMPTY;
    private boolean checked;

    public Port power() {
        if (port == null) {
            Role role = ((Electrical) getBlockType()).role;
            switch (role) {
                case SOURCE:
                    port = new Port(TIER, role, turbineJ, generation);
                    break;
                case LOAD:
                    port = new Port(TIER, role, furnaceJ, consumption);
                    break;
                default:
                    port = new Port(TIER, role, storageJ, storageRate);
            }
            port.energy = Math.max(0, Math.min(saved, port.capacity));
        }
        return port;
    }

    final ItemStackHandler inventory =
            new ItemStackHandler(2) {
                @Override
                public boolean isItemValid(int slot, ItemStack s) {
                    return slot == 0
                            && !s.isEmpty()
                            && !FurnaceRecipes.instance().getSmeltingResult(s).isEmpty();
                }

                @Override
                protected void onContentsChanged(int slot) {
                    if (slot == 0) checked = false;
                    if (world != null && !world.isRemote && !isInvalid()) {
                        markDirty();
                        wake();
                    }
                }
            };
    private final Ports io = new Ports(inventory, 1, 2);

    @Override
    public boolean hasCapability(Capability<?> c, EnumFacing side) {
        if (c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return power().role == Role.LOAD;
        return super.hasCapability(c, side);
    }

    @Override
    public <T> T getCapability(Capability<T> c, EnumFacing side) {
        if (c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && power().role == Role.LOAD)
            return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(io);
        return super.getCapability(c, side);
    }

    void wake() {
        FactoryWorld.grid(world).wake(pos, power().role);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!world.isRemote) wake();
    }

    @Override
    public void onChunkUnload() {
        if (!world.isRemote) FactoryWorld.grid(world).forget(pos);
        super.onChunkUnload();
    }

    @Override
    public void invalidate() {
        if (world != null && !world.isRemote) FactoryWorld.grid(world).forget(pos);
        super.invalidate();
    }

    // Fractional mB are carried forward so rates need not divide by 20.
    void generate() {
        Port p = power();
        if (p.capacity - p.energy < generation) return;
        if (steam < tank && (world.getTotalWorldTime() + pos.hashCode()) % HZ == 0) {
            int n =
                    SteamRoute.send(
                            FactoryWorld.routes(world, pos, PipeGraph.Use.DRAW),
                            Math.min(tank - steam, steamRate),
                            (q, amount) -> BronzePipe.take(world, q, amount, 0));
            steam += n;
            if (steam < tank && n == steamRate) {
                int extra =
                        SteamRoute.send(
                                FactoryWorld.routes(world, pos, PipeGraph.Use.DRAW),
                                Math.min(tank - steam, steamRate),
                                (q, amount) -> BronzePipe.take(world, q, amount, steamRate));
                steam += extra;
            }
            if (n > 0) world.markChunkDirty(pos, this);
        }
        long due = (long) phase + steamRate;
        int cost = (int) (due / HZ);
        if (steam < cost || steam == 0) return;
        steam -= cost;
        phase = (int) (due % HZ);
        p.energy += generation;
        world.markChunkDirty(pos, this);
    }

    private boolean ready() {
        ItemStack in = inventory.getStackInSlot(0);
        if (!checked) {
            if (!ItemStack.areItemsEqual(in, input)
                    || !ItemStack.areItemStackTagsEqual(in, input)) {
                progress = 0;
                input = in.copy();
                markDirty();
            }
            result =
                    in.isEmpty()
                            ? ItemStack.EMPTY
                            : FurnaceRecipes.instance().getSmeltingResult(in).copy();
            checked = true;
        }
        if (result.isEmpty()) return false;
        ItemStack out = inventory.getStackInSlot(1);
        return out.isEmpty()
                || ItemHandlerHelper.canItemStacksStack(out, result)
                        && out.getCount() + result.getCount()
                                <= Math.min(64, out.getMaxStackSize());
    }

    boolean run(PowerGrid grid) {
        if (!ready()) return false;
        Port p = power();
        long took = grid.exchange(world, pos, p, Role.SOURCE, consumption);
        if (p.energy < consumption)
            took += grid.exchange(world, pos, p, Role.STORAGE, consumption - p.energy);
        if (took > 0) world.markChunkDirty(pos, this);
        if (p.energy < consumption) return true;
        p.energy -= consumption;
        if (++progress >= ticks) {
            progress = 0;
            ItemStack product = result.copy();
            product.grow(inventory.getStackInSlot(1).getCount());
            inventory.extractItem(0, 1, false);
            inventory.setStackInSlot(1, product);
        }
        world.markChunkDirty(pos, this);
        return true;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound t) {
        t.setLong("WattTicks", port == null ? saved : port.energy);
        t.setInteger("Steam", steam);
        t.setInteger("Phase", phase);
        t.setInteger("Work", progress);
        t.setTag("Recipe", input.writeToNBT(new NBTTagCompound()));
        t.setTag("Items", inventory.serializeNBT());
        return super.writeToNBT(t);
    }

    @Override
    public void readFromNBT(NBTTagCompound t) {
        super.readFromNBT(t);
        saved = t.getLong("WattTicks");
        port = null;
        steam = Math.max(0, Math.min(tank, t.getInteger("Steam")));
        phase = Math.floorMod(t.getInteger("Phase"), HZ);
        progress = Math.max(0, Math.min(ticks - 1, t.getInteger("Work")));
        input = new ItemStack(t.getCompoundTag("Recipe"));
        checked = false;
        if (t.hasKey("Items")) {
            NBTTagCompound items = t.getCompoundTag("Items");
            items.setInteger("Size", 2);
            inventory.deserializeNBT(items);
        }
    }
}
