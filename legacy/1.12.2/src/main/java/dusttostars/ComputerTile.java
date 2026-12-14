package dusttostars;

import static dusttostars.Hardware.Kind.*;

import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;

public class ComputerTile extends DiskHost {
    @Override
    int bays() {
        return server() ? 6 : 2;
    }

    enum Status {
        OK("Online"),
        BOARD("Missing motherboard"),
        PROCESSOR("Missing processor"),
        RAM("Missing RAM"),
        PSU("Missing power supply"),
        BAD("Incompatible hardware"),
        RATING("Power supply too small"),
        OFF("Insufficient electricity");
        final String label;

        Status(String s) {
            label = s;
        }
    }

    private static final Hardware.Kind[] TYPES = {BOARD, CPU, GPU, RAM, RAM, RAM, RAM};
    private final PowerGrid.Port load =
            new PowerGrid.Port(Electrical.TIER, PowerGrid.Role.LOAD, 36, 720);

    @Override
    public PowerGrid.Port power() {
        return load;
    }

    @Override
    public boolean hasCapability(Capability<?> c, EnumFacing side) {
        return c != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && super.hasCapability(c, side);
    }

    @Override
    public <T> T getCapability(Capability<T> c, EnumFacing side) {
        return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                ? null
                : super.getCapability(c, side);
    }

    boolean server() {
        return getBlockType() == Electrical.server;
    }

    static String id(ItemStack s) {
        return s.isEmpty() ? "" : s.getItem().getRegistryName().toString();
    }

    static boolean named(ItemStack s, String n) {
        return id(s).equals("dusttostars:" + n);
    }

    int sockets() {
        Item i = parts.getStackInSlot(0).getItem();
        return i instanceof Hardware && ((Hardware) i).kind == BOARD ? ((Hardware) i).speed : 0;
    }

    boolean enabled(int i) {
        return i == 0 || i >= 7 || sockets() > 0 && i < 3 + sockets();
    }

    boolean boardFree() {
        for (int i = 1; i <= 6; i++) if (!parts.getStackInSlot(i).isEmpty()) return false;
        return true;
    }

    final ItemStackHandler parts =
            new ItemStackHandler(9) {
                @Override
                public int getSlotLimit(int i) {
                    return 1;
                }

                @Override
                public boolean isItemValid(int i, ItemStack s) {
                    if (s.isEmpty() || !enabled(i)) return false;
                    if (i == 7)
                        return named(s, "primitive_power_supply")
                                || named(s, "improved_primitive_power_supply")
                                || named(s, "industrial_psu")
                                || named(s, "frontier_psu")
                                || named(s, "heavy_psu");
                    if (i == 8)
                        return named(s, "heatsink")
                                || named(s, "cooling_fan")
                                || named(s, "tower_cooler")
                                || named(s, "liquid_cooler")
                                || named(s, "dual_cooler");
                    if (s.getSubCompound(Hardware.KEY) != null
                            && s.getSubCompound(Hardware.KEY).getBoolean("Defective")) return false;
                    return (i != 0 || boardFree())
                            && s.getItem() instanceof Hardware
                            && ((Hardware) s.getItem()).kind == TYPES[i]
                            && (i == 0
                                    || ((Hardware) s.getItem()).bits
                                            == ((Hardware) getStackInSlot(0).getItem()).bits);
                }

                @Override
                public ItemStack insertItem(int i, ItemStack s, boolean simulate) {
                    return isItemValid(i, s) ? super.insertItem(i, s, simulate) : s;
                }

                @Override
                public ItemStack extractItem(int i, int amount, boolean simulate) {
                    if (i == 0 && !boardFree()) return ItemStack.EMPTY;
                    return super.extractItem(i, amount, simulate);
                }

                @Override
                protected void onContentsChanged(int i) {
                    cached = null;
                    online = false;
                    if (world != null && !world.isRemote && !isInvalid()) {
                        markDirty();
                        wake();
                        FactoryWorld.bus(world).dirty(pos);
                    }
                }
            };

    static final class Stats {
        Status status = Status.OK;
        long cpu, gpu, bytes, latency, watts, capacity; // effective rates and latency in hundredths
        int bits;
        boolean throttled;
    }

    private Stats cached;
    boolean online;

    @Override
    void diskChanged() {
        super.diskChanged();
        cached = null;
        if (world != null && !world.isRemote && !isInvalid()) wake();
    }

    Stats stats() {
        if (cached == null) cached = evaluate();
        return cached;
    }

    Status status() {
        return stats().status != Status.OK ? stats().status : online ? Status.OK : Status.OFF;
    }

    private Stats evaluate() {
        Stats s = new Stats();
        ItemStack psu = parts.getStackInSlot(7), cool = parts.getStackInSlot(8);
        s.capacity =
                named(psu, "primitive_power_supply")
                        ? 60
                        : named(psu, "improved_primitive_power_supply")
                                ? 120
                                : named(psu, "industrial_psu")
                                        ? 240
                                        : named(psu, "frontier_psu")
                                                ? 720
                                                : named(psu, "heavy_psu") ? 480 : 0;
        s.watts =
                diskWatts
                        + (server() ? 8 : 5)
                        + (named(cool, "cooling_fan")
                                ? 2
                                : named(cool, "tower_cooler")
                                        ? 6
                                        : named(cool, "liquid_cooler")
                                                ? 16
                                                : named(cool, "dual_cooler") ? 12 : 0);
        if (parts.getStackInSlot(0).isEmpty()) {
            s.status = Status.BOARD;
            return s;
        }
        NBTTagCompound board = parts.getStackInSlot(0).getSubCompound(Hardware.KEY);
        for (int i = 0; i < 9; i++) {
            ItemStack stack = parts.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getCount() != 1 || (i != 0 && !parts.isItemValid(i, stack))) {
                s.status = Status.BAD;
                return s;
            }
            if (i >= 7) continue;
            if (!(stack.getItem() instanceof Hardware)) {
                s.status = Status.BAD;
                return s;
            }
            Hardware h = (Hardware) stack.getItem();
            NBTTagCompound tag = stack.getSubCompound(Hardware.KEY);
            if (h.kind != TYPES[i] || !h.valid(tag)) {
                s.status = Status.BAD;
                return s;
            }
            if (i == 1) s.bits = h.bits;
            s.watts += tag.getInteger("Watts");
            if (i == 1) s.cpu = (long) tag.getInteger("ClockKHz") * board.getInteger("CpuPct");
            if (i == 2) s.gpu = (long) tag.getInteger("KFLOPS") * board.getInteger("GpuPct");
            if (i >= 3) {
                s.bytes += h.bytes;
                s.latency =
                        Math.max(
                                s.latency,
                                (long) tag.getInteger("Latency")
                                        * (100 + board.getInteger("Penalty")));
            }
        }
        if (s.cpu == 0) s.status = Status.PROCESSOR;
        else if (s.bytes == 0) s.status = Status.RAM;
        else if (s.capacity == 0) s.status = Status.PSU;
        else if (s.watts > s.capacity) s.status = Status.RATING;
        s.throttled =
                s.watts
                        > (cool.isEmpty()
                                ? 30
                                : named(cool, "heatsink")
                                        ? 48
                                        : named(cool, "tower_cooler")
                                                ? 240
                                                : named(cool, "liquid_cooler")
                                                        ? 720
                                                        : named(cool, "dual_cooler") ? 480 : 120);
        if (s.throttled) {
            s.cpu = s.cpu * 4 / 5;
            s.gpu = s.gpu * 4 / 5;
        }
        return s;
    }

    @Override
    boolean run(PowerGrid grid) {
        Stats s = stats();
        boolean valid = s.status == Status.OK;
        boolean powered = valid && grid.supply(world, pos, load, s.watts);
        if (online != powered) {
            online = powered;
            FactoryWorld.bus(world).dirty(pos);
        }
        active(powered);
        return valid;
    }

    void dropHardware() {
        dropDisks();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = parts.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            parts.setStackInSlot(i, ItemStack.EMPTY);
            InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!world.isRemote) FactoryWorld.bus(world).changed(pos);
    }

    @Override
    public void invalidate() {
        if (world != null && !world.isRemote) FactoryWorld.bus(world).changed(pos);
        super.invalidate();
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound n) {
        n.setTag("Components", parts.serializeNBT());
        return super.writeToNBT(n);
    }

    @Override
    public void readFromNBT(NBTTagCompound n) {
        super.readFromNBT(n);
        NBTTagCompound items = n.getCompoundTag("Components");
        items.setInteger("Size", 9);
        parts.deserializeNBT(items);
        cached = null;
        online = false;
    }
}
