package dusttostars;

import static dusttostars.Electrical.*;
import static dusttostars.PowerGrid.*;

import net.minecraft.item.*;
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

    boolean crusher() {
        return getBlockType() == Electrical.crusher;
    }

    int duration() {
        return crusher() ? crushTicks : ticks;
    }

    ItemStack process(ItemStack s) {
        if (s.isEmpty() || MachineParts.refractory(s)) return ItemStack.EMPTY;
        if (crusher()) return MachineParts.result(MachineKind.CRUSHER, s);
        Item i = s.getItem();
        if (i == Journal.item("dense_steel_plate"))
            return new ItemStack(Journal.item("industrial_alloy"));
        if (i == Journal.item("silica_dust")) return new ItemStack(Journal.item("raw_silicon"));
        if (i == Journal.item("purified_silicon"))
            return new ItemStack(Journal.item("silicon_ingot"));
        return FurnaceRecipes.instance().getSmeltingResult(s).copy();
    }

    public Port power() {
        if (port == null) {
            Role role = ((Electrical) getBlockType()).role;
            if (getBlockType() instanceof Quarry) {
                long rate = ((Quarry) getBlockType()).spec.watts;
                port = new Port(TIER, role, rate, rate);
            } else if (getBlockType() instanceof Plant.Machine) {
                long rate = ((Plant.Machine) getBlockType()).watts;
                port = new Port(TIER, role, rate * 5, rate);
            } else if (getBlockType() instanceof Electrical.Battery
                    && getBlockType().getRegistryName().getPath().startsWith("industrial_"))
                port = new Port(TIER, role, 600000, 4800);
            else
                switch (role) {
                    case SOURCE:
                        port = new Port(TIER, role, turbineJ, generation);
                        break;
                    case LOAD:
                        port =
                                new Port(
                                        TIER,
                                        role,
                                        crusher() ? crushJ : furnaceJ,
                                        crusher() ? crushW : consumption);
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
                    return slot == 0 && !s.isEmpty() && !process(s).isEmpty();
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
        if (!world.isRemote) {
            // Older saves never recorded who placed the block.
            if (creativePlacement == null)
                creativePlacement =
                        world.getWorldInfo().getGameType() == net.minecraft.world.GameType.CREATIVE;
            wake();
        }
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
    @Override
    public boolean shouldRefresh(
            net.minecraft.world.World w,
            net.minecraft.util.math.BlockPos pos,
            net.minecraft.block.state.IBlockState before,
            net.minecraft.block.state.IBlockState after) {
        return before.getBlock() != after.getBlock();
    }

    private Boolean active;

    void active(boolean value) {
        if (active != null && active == value) return;
        active = value;
        net.minecraft.block.state.IBlockState s = world.getBlockState(pos);
        if (s.getBlock() instanceof Electrical && s.getValue(ACTIVE) != value)
            world.setBlockState(pos, s.withProperty(ACTIVE, value), 2);
    }

    void generate() {
        Port p = power();
        if (p.capacity - p.energy < generation) {
            active(false);
            return;
        }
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
        if (steam < cost || steam == 0) {
            active(false);
            return;
        }
        active(true);
        steam -= cost;
        phase = (int) (due % HZ);
        p.energy += generation;
        p.sample(world, generation, generation);
        world.markChunkDirty(pos, this);
    }

    boolean running() {
        return Boolean.TRUE.equals(active);
    }

    int reason() {
        if (inventory.getStackInSlot(0).isEmpty()) return 1;
        if (!ready()) return result.isEmpty() ? 2 : 4;
        if (!unlocked()) return 3;
        return Boolean.TRUE.equals(active) ? 6 : power().energy < power().limit ? 5 : 0;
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
            result = in.isEmpty() ? ItemStack.EMPTY : process(in);
            checked = true;
        }
        if (result.isEmpty()) return false;
        ItemStack out = inventory.getStackInSlot(1);
        return out.isEmpty()
                || ItemHandlerHelper.canItemStacksStack(out, result)
                        && out.getCount() + result.getCount()
                                <= Math.min(64, out.getMaxStackSize());
    }

    // Creative test machines keep their own permission. Never derive processing
    // authority from a viewer, a nearby player, or a client-side container.
    private Boolean creativePlacement;

    void placed(boolean creative) {
        creativePlacement = creative;
        markDirty();
        wake();
    }

    final boolean allowedTechnology(String key) {
        Research.Job job = Research.index.get(key);
        return job != null
                && (Boolean.TRUE.equals(creativePlacement)
                        || (FactoryWorld.discoveries(world).flags & job.bit) != 0);
    }

    final boolean allowed(String output) {
        return Technology.allows(world, output, Boolean.TRUE.equals(creativePlacement));
    }

    private boolean unlocked() {
        net.minecraft.util.ResourceLocation id = result.getItem().getRegistryName();
        return id == null || !DustToStars.ID.equals(id.getNamespace()) || allowed(id.getPath());
    }

    boolean run(PowerGrid grid) {
        if (!ready()) {
            active(false);
            return false;
        }
        if (!unlocked()) {
            active(false);
            grid.retry(pos);
            return false;
        }
        Port p = power();
        long consumption = p.limit;
        long took = grid.exchange(world, pos, p, Role.SOURCE, consumption);
        if (p.energy < consumption)
            took += grid.exchange(world, pos, p, Role.STORAGE, consumption - p.energy);
        if (took > 0) world.markChunkDirty(pos, this);
        p.sample(world, consumption, p.energy >= consumption ? consumption : 0);
        if (p.energy < consumption) {
            active(false);
            return true;
        }
        active(true);
        p.energy -= consumption;
        if (++progress >= duration()) {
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
        if (creativePlacement != null) t.setBoolean("CreativePlacement", creativePlacement);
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
        creativePlacement =
                t.hasKey("CreativePlacement") ? t.getBoolean("CreativePlacement") : null;
        saved = t.getLong("WattTicks");
        port = null;
        steam = Math.max(0, Math.min(tank, t.getInteger("Steam")));
        phase = Math.floorMod(t.getInteger("Phase"), HZ);
        progress = Math.max(0, Math.min(Integer.MAX_VALUE - 1, t.getInteger("Work")));
        input = new ItemStack(t.getCompoundTag("Recipe"));
        checked = false;
        if (t.hasKey("Items")) {
            NBTTagCompound items = t.getCompoundTag("Items");
            items.setInteger("Size", 2);
            inventory.deserializeNBT(items);
        }
    }
}
