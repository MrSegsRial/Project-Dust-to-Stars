package dusttostars;

import static dusttostars.PowerGrid.*;

import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.*;

import java.util.*;

public class Plant extends ElectricTile {
    static class Wire extends BronzePipe implements Cable {
        Wire() {
            this("industrial_cable");
        }

        Wire(String id) {
            super(id);
        }

        public int tier() {
            return 1;
        }

        public long watts() {
            return getRegistryName().getPath().equals("advanced_industrial_cable") ? 12000 : 4800;
        }
    }

    static Block pipe, deposit;

    static boolean liquid(Block b) {
        return b == pipe || b instanceof Machine && ((Machine) b).fluid();
    }

    static void register(List<Block> blocks) {
        for (String id : Products.blocks) {
            switch (id) {
                case "advanced_industrial_cable":
                    blocks.add(new Wire(id));
                    break;
                case "star_quarry_o1":
                case "star_quarry_k1":
                case "star_quarry_s1":
                    blocks.add(new Quarry(id));
                    break;
                case Petroleum.BOILER:
                    blocks.add(new Heavy(id, 2, 3, 2));
                    break;
                case "oil_extractor":
                    blocks.add(new Heavy(id, 1, 2, 1));
                    break;
                case Fabrication.PHOTO:
                    blocks.add(new Heavy(id, 5, 3, 3));
                    break;
                case Fabrication.ION:
                    blocks.add(new Heavy(id, 4, 2, 3));
                    break;
                case Fabrication.DICE:
                    blocks.add(new Heavy(id, 1, 2, 1));
                    break;
                case Fabrication.GAS:
                    blocks.add(new Heavy(id, 3, 3, 3));
                    break;
                case Fabrication.TANK:
                    blocks.add(new Heavy(id, 3, 5, 3));
                    break;
                case Petroleum.TOWER:
                    blocks.add(new Heavy(id, 2, 3, 2));
                    break;
                case Petroleum.REFINERY:
                    blocks.add(new Heavy(id, 2, 4, 2));
                    break;
                case Petroleum.MIXER:
                    blocks.add(new Heavy(id, 3, 3, 3));
                    break;
                case "chemical_processor":
                    blocks.add(new Heavy(id, 3, 3, 2));
                    break;
                case "primitive_chemical_processor":
                    blocks.add(new Heavy(id, 2, 2, 1));
                    break;
                case "primitive_oil_processor":
                    blocks.add(new Machine(id).setCreativeTab(null));
                    break;
                case "pebf_01":
                    blocks.add(new Heavy(id, 3, 4, 3));
                    break;
                case "electrical_network_monitor":
                    blocks.add(Meter.electric = new Meter.Grid(id));
                    break;
                case "data_network_monitor":
                    blocks.add(Meter.data = new Meter(id));
                    break;
                case "industrial_item_pipe":
                    blocks.add(Factory.line = new BronzePipe(id));
                    break;
                case "industrial_filter_pipe":
                    blocks.add(Factory.filter = new FactoryBlock.Nozzle(id));
                    break;
                case "industrial_insertion_pipe":
                    blocks.add(Factory.push = new FactoryBlock.Nozzle(id));
                    break;
                case "industrial_extraction_pipe":
                    blocks.add(Factory.pull = new FactoryBlock.Nozzle(id));
                    break;
                case "large_storage_crate":
                    blocks.add(Factory.large = new FactoryBlock(id));
                    break;
                case "oil_seep":
                    blocks.add(Reservoir.seep = new Reservoir.Seep());
                    break;
                case "steel_fluid_pipe":
                    blocks.add(pipe = new BronzePipe(id));
                    break;
                case "oil_deposit":
                    blocks.add(
                            deposit =
                                    new Block(net.minecraft.block.material.Material.ROCK) {
                                        @Override
                                        public int quantityDropped(Random r) {
                                            return 0;
                                        }
                                    }.setRegistryName(DustToStars.ID, id)
                                            .setTranslationKey("dusttostars." + id)
                                            .setCreativeTab(DustToStars.TAB)
                                            .setHardness(4));
                    break;
                case "industrial_cable":
                    blocks.add(new Wire());
                    break;
                case "industrial_energy_storage":
                    blocks.add(new Electrical.Battery(id));
                    break;
                default:
                    blocks.add(new Machine(id));
            }
        }
    }

    static class Machine extends Electrical {
        final String id;
        final int watts;

        boolean fluid() {
            return id.equals(Fabrication.GAS)
                    || id.equals(Fabrication.TANK)
                    || Petroleum.engine(id)
                    || Petroleum.special(id) && !id.equals(Petroleum.PUMP)
                    || id.contains("oil")
                    || id.endsWith("chemical_processor")
                    || id.equals("industrial_fluid_tank");
        }

        Machine(String name) {
            super(
                    name,
                    name.endsWith("generator") || name.endsWith("turbine")
                            ? Role.SOURCE
                            : Role.LOAD);
            id = name;
            watts = Petroleum.watts(id);
        }

        @Override
        public TileEntity createTileEntity(World w, IBlockState s) {
            return new Plant();
        }

        @Override
        public boolean onBlockActivated(
                World w,
                BlockPos p,
                IBlockState s,
                EntityPlayer player,
                EnumHand h,
                EnumFacing side,
                float x,
                float y,
                float z) {
            if (!w.isRemote)
                player.openGui(DustToStars.instance, 12, w, p.getX(), p.getY(), p.getZ());
            return true;
        }

        @Override
        public void breakBlock(World w, BlockPos p, IBlockState state) {
            TileEntity t = w.getTileEntity(p);
            if (!w.isRemote && t instanceof Plant)
                for (int i = 0; i < 9; i++) {
                    ItemStack s = ((Plant) t).slots.extractItem(i, 64, false);
                    if (!s.isEmpty())
                        InventoryHelper.spawnItemStack(w, p.getX(), p.getY(), p.getZ(), s);
                }
            super.breakBlock(w, p, state);
        }
    }

    String id() {
        return ((Machine) getBlockType()).id;
    }

    boolean expanded, complete, lightsKnown;
    long stamp = Long.MIN_VALUE;

    boolean structure() {
        return !(getBlockType() instanceof Heavy) || ((Heavy) getBlockType()).check(this);
    }

    @Override
    public void onLoad() {
        stamp = Long.MIN_VALUE;
        lightsKnown = false;
        lastLevel = -1;
        super.onLoad();
    }

    @Override
    void active(boolean on) {
        boolean change = running() != on || !lightsKnown;
        lightsKnown = true;
        super.active(on);
        if (change && complete && getBlockType() instanceof Heavy)
            ((Heavy) getBlockType()).lights(world, pos, world.getBlockState(pos), on);
    }

    boolean compactProcessor() {
        return id().equals("primitive_chemical_processor");
    }

    boolean refining() {
        return id().equals("primitive_oil_processor");
    }

    boolean chemistry() {
        return id().equals("chemical_processor") || compactProcessor();
    }

    int selected, water, vapor, stop, flow;

    int choices() {
        return Petroleum.engine(id())
                ? 3
                : id().equals(Petroleum.MIXER)
                        ? Industry.mixes.length
                        : id().equals(Petroleum.BOILER) ? 2 : recipes().length;
    }

    boolean passive() {
        return tank() || id().equals(Petroleum.BOILER);
    }

    final ItemStackHandler slots =
            new ItemStackHandler(9) {
                @Override
                public boolean isItemValid(int i, ItemStack s) {
                    if (i >= 8 || s.isEmpty()) return false;
                    if (Fabrication.fab(id())) return Fabrication.accepts(Plant.this, i, s);
                    if (id().equals(Petroleum.BOILER)) return i == 0 && Industry.burnTime(s) > 0;
                    if (id().equals(Petroleum.MIXER))
                        return i == 0 && Industry.recipe(Plant.this).accepts(s);
                    if (id().equals("coal_generator")) return i == 0 && fuel(s) > 0;
                    return recipe() != null && ItemStack.areItemsEqual(recipe().part(i), s);
                }

                @Override
                protected void onContentsChanged(int i) {
                    if (world != null && !world.isRemote && !isInvalid()) {
                        if (progress > 0
                                && Fabrication.fab(id())
                                && i == (Fabrication.PHOTO.equals(id()) ? 1 : 0)) progress = 0;
                        markDirty();
                        wake();
                    }
                }
            };
    final Ports fabPorts = new Ports(slots, 7, 0x1e0);
    final Ports ports = new Ports(slots, 255, 256);

    @Override
    public boolean hasCapability(Capability<?> c, EnumFacing f) {
        if (c
                        == net.minecraftforge.fluids.capability.CapabilityFluidHandler
                                .FLUID_HANDLER_CAPABILITY
                && c != null
                && (tank()
                        || id().equals(Fabrication.GAS)
                        || Petroleum.engine(id())
                        || id().equals(Petroleum.BOILER))) return true;
        return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(c, f);
    }

    @Override
    public <T> T getCapability(Capability<T> c, EnumFacing f) {
        if (c
                        == net.minecraftforge.fluids.capability.CapabilityFluidHandler
                                .FLUID_HANDLER_CAPABILITY
                && c != null
                && (tank()
                        || id().equals(Fabrication.GAS)
                        || Petroleum.engine(id())
                        || id().equals(Petroleum.BOILER))) {
            if (adapter == null) adapter = new Petroleum.Tank(this);
            return net.minecraftforge.fluids.capability.CapabilityFluidHandler
                    .FLUID_HANDLER_CAPABILITY
                    .cast(adapter);
        }
        return c == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(
                        Fabrication.fab(id()) ? fabPorts : ports)
                : super.getCapability(c, f);
    }

    int fuel(ItemStack s) {
        return s.getItem() == Journal.item("coke")
                ? 600
                : s.getItem() == net.minecraft.init.Items.COAL && s.getMetadata() == 0 ? 300 : 0;
    }

    @Override
    void generate() {
        Port p = power();
        if (!allowed(id())) {
            active(false);
            return;
        }
        if (id().equals("industrial_steam_turbine")) {
            if (p.energy + p.limit > p.capacity) {
                active(false);
                return;
            }
            if (steam < 30) {
                int n =
                        SteamRoute.send(
                                FactoryWorld.routes(world, pos, PipeGraph.Use.DRAW),
                                600 - steam,
                                (at, amount) -> BronzePipe.take(world, at, amount, 0));
                steam += n;
                if (n > 0) markDirty();
            }
            if (steam < 30) {
                active(false);
                return;
            }
            steam -= 30;
            p.energy += p.limit;
            p.sample(world, p.limit, p.limit);
            active(true);
            world.markChunkDirty(pos, this);
            return;
        }
        if (Petroleum.engine(id())) {
            if (p.capacity - p.energy < p.limit) {
                active(false);
                return;
            }
            // Old engines held paid burn ticks and partially collected industrial fuel.
            if (steam > 0 || pending > 0) {
                credit += steam * p.limit + Petroleum.Fuel.PETROL.units(pending);
                steam = pending = 0;
                markDirty();
            }
            if (!burn(p.limit)) {
                active(false);
                return;
            }
            p.energy += p.limit;
            p.sample(world, p.limit, p.limit);
            active(true);
            markDirty();
            return;
        }
        if (p.capacity - p.energy < p.limit) {
            active(false);
            return;
        }
        if (steam <= 0) {
            steam = fuel(slots.getStackInSlot(0));
            if (steam > 0) slots.extractItem(0, 1, false);
        }
        if (steam <= 0) {
            active(false);
            return;
        }
        steam--;
        p.energy += p.limit;
        p.sample(world, p.limit, p.limit);
        active(true);
        world.markChunkDirty(pos, this);
    }

    // Separate sealed channels for crude, fuel and feedstock. Only endpoint changes invalidate
    // routes.
    final int[] fluids = new int[Petroleum.COUNT];
    final int[] intake = new int[Petroleum.COUNT];
    private Petroleum.Tank adapter;
    long credit;
    int fuelChannel = -1;

    int capacity() {
        return id().equals(Petroleum.B) ? 12000 : 8000;
    }

    int fuelVolume() {
        int sum = 0;
        for (Petroleum.Fuel f : Petroleum.fuels) sum += intake[f.channel];
        return sum;
    }

    // Input reservations are private. Only outputs and tank contents are exposed to other
    // consumers.
    void pull(int channel, int wanted) {
        if (intake[channel] >= wanted) return;
        for (PipeGraph.Port port : connections()) {
            Plant source = at(port);
            if (source == null) continue;
            int n = source.take(channel, wanted - intake[channel]);
            if (n == 0) continue;
            intake[channel] += n;

            markDirty();
            if (intake[channel] >= wanted) return;
        }
    }

    boolean acceptsSupply(Petroleum.Fuel fuel) {
        if (!fuel.accepts(id())) return false;
        if (!Petroleum.engine(id()) || selected == 0) return true;
        return selected == (fuel == Petroleum.Fuel.BOOST || fuel == Petroleum.Fuel.PREMIUM ? 2 : 1);
    }

    boolean burn(long cost) {
        // Watt-ticks left after the last whole mB are spent before drawing another one.
        if (credit < cost) {
            for (Petroleum.Fuel f : Petroleum.fuels) {
                if (!f.accepts(id())) continue;
                int c = f.channel;
                if (intake[c] == 0 && acceptsSupply(f))
                    pull(c, Math.min(100, capacity() - fuelVolume()));
                if (intake[c] == 0) continue;
                long per = f.units(1);
                int used = (int) Math.min(intake[c], (cost - credit + per - 1) / per);
                intake[c] -= used;
                credit += used * per;
                fuelChannel = c;
                markDirty();
                if (credit >= cost) break;
            }
        }
        if (credit < cost) return false;
        credit -= cost;
        return true;
    }

    private int lastLevel = -1;

    void indicate() {
        if (id().equals(Fabrication.TANK) && complete) {
            int level = (1024000 - remaining(-1) + 255999) / 256000;
            if (level != lastLevel) {
                lastLevel = level;
                ((Heavy) getBlockType()).level(world, pos, level);
            }
        }
        active(bank().used > 0);
    }

    private FluidBank bank;

    FluidBank bank() {
        if (bank == null) {
            bank = new FluidBank(this);
            // Convert legacy indexed compartments only once, after the block has a world.
            if (water > 0) {
                bank.add(fluid(-1), null, water, true);
                water = 0;
            }
            for (int i = 0; i < fluids.length; i++)
                if (fluids[i] > 0) {
                    bank.add(fluid(i), null, fluids[i], true);
                    fluids[i] = 0;
                }
        }
        return bank;
    }

    static net.minecraftforge.fluids.Fluid fluid(int channel) {
        return channel < 0
                ? net.minecraftforge.fluids.FluidRegistry.WATER
                : Petroleum.fluids[channel];
    }

    int amount(int c) {
        return tank() ? bank().amount(fluid(c)) : c < 0 ? water : fluids[c];
    }

    int take(int c, int n) {
        if (tank()) return bank().take(bank().index(fluid(c), null), n);
        int moved = Math.min(n, fluids[c]);
        fluids[c] -= moved;
        if (moved > 0) markDirty();
        return moved;
    }

    int accept(int c, int n, boolean commit) {
        return bank().add(fluid(c), null, n, commit);
    }

    @Override
    public void onDataPacket(
            net.minecraft.network.NetworkManager net,
            net.minecraft.network.play.server.SPacketUpdateTileEntity packet) {
        if (packet.getNbtCompound().hasKey("Compartments"))
            bank().load(packet.getNbtCompound().getCompoundTag("Compartments"));
        else super.onDataPacket(net, packet);
    }

    boolean tank() {
        return id().equals("industrial_fluid_tank") || id().equals(Fabrication.TANK);
    }

    int remaining(int channel) {
        return bank().large()
                ? FluidBank.SHARED - bank().used
                : bank().room(bank().index(fluid(channel), null));
    }

    boolean storageReady() {
        return !(tank() || id().equals(Fabrication.GAS))
                || allowed(id()) && structure();
    }

    List<PipeGraph.Port> connections() {
        return FactoryWorld.oil(world, pos);
    }

    Plant at(PipeGraph.Port link) {
        if (!world.isBlockLoaded(link.pos)) return null;
        TileEntity t = world.getTileEntity(link.pos);
        return t instanceof Plant && !t.isInvalid() && t != this && ((Plant) t).storageReady()
                ? (Plant) t
                : null;
    }

    boolean draw(int channel, int qty) {
        List<PipeGraph.Port> links = connections();
        int remaining = qty;
        for (PipeGraph.Port port : links) {
            Plant source = at(port);
            if (source == null) continue;
            int take = source.take(channel, remaining);
            if (take == 0) continue;

            remaining -= take;
            if (remaining == 0) return true;
        }
        // Retain partial supply in the consumer until another batch arrives.
        if (qty != remaining) {
            pending += qty - remaining;
            markDirty();
        }
        return false;
    }

    int pending;

    boolean consume(int channel, int qty) {
        if (pending >= qty) {
            pending -= qty;
            return true;
        }
        if (!draw(channel, qty - pending)) return false;
        pending = 0;
        return true;
    }

    void store(int channel) {
        if (fluids[channel] <= 0) return;
        for (PipeGraph.Port port : connections()) {
            Plant t = at(port);
            if (t == null || !t.tank()) continue;
            int n = t.accept(channel, fluids[channel], true);
            if (n > 0) {

                fluids[channel] -= n;
                t.markDirty();
                markDirty();
            }
            if (fluids[channel] == 0) return;
        }
    }

    boolean powerJob(PowerGrid grid) {
        Port p = power();
        long cost = p.limit;
        if (p.energy < cost) {
            long n = grid.exchange(world, pos, p, Role.SOURCE, cost - p.energy);
            if (p.energy < cost) n += grid.exchange(world, pos, p, Role.STORAGE, cost - p.energy);
            if (n > 0) world.markChunkDirty(pos, this);
        }
        p.sample(world, cost, p.energy >= cost ? cost : 0);
        if (p.energy < cost) return waitForInput();
        active(true);
        p.energy -= cost;
        progress++;
        world.markChunkDirty(pos, this);
        return true;
    }

    static Electronics.Recipe output(String name, int count) {
        Electronics.Recipe r = new Electronics.Recipe();
        r.output = name;
        r.count = count;
        r.inputs = new LinkedHashMap<>();
        return r;
    }

    static final Electronics.Recipe[] CHEM = {output("plastic", 4), output("synthetic_rubber", 4)};
    static final Electronics.Recipe[] NONE = {};
    static final Map<String, Electronics.Recipe[]> machines = new LinkedHashMap<>();

    static {
        Electronics.Recipe aether = output("aether_g", 2), flux = output("flux_d", 2);
        aether.inputs.put("fuel_catalyst", 1);
        aether.inputs.put("plastic", 1);
        flux.inputs.put("fuel_catalyst", 1);
        flux.inputs.put("synthetic_rubber", 1);
        machines.put(
                "chemical_processor", new Electronics.Recipe[] {CHEM[0], CHEM[1], aether, flux});
        machines.put("primitive_chemical_processor", CHEM);
        Electronics.Recipe melt = output("tungsten_ingot", 1);
        melt.inputs.put("tungsten_ore", 1);
        machines.put("pebf_01", new Electronics.Recipe[] {melt});
        try (java.io.Reader in =
                new java.io.InputStreamReader(
                        Plant.class.getResourceAsStream("/assets/dusttostars/mechanical.json"),
                        "UTF-8")) {
            machines.put(
                    "industrial_assembly_machine",
                    new com.google.gson.Gson().fromJson(in, Electronics.Recipe[].class));
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        try (java.io.Reader reader =
                new java.io.InputStreamReader(
                        Plant.class.getResourceAsStream("/assets/dusttostars/fabrication.json"),
                        "UTF-8")) {
            java.lang.reflect.Type type =
                    new com.google.gson.reflect.TypeToken<
                            LinkedHashMap<String, Electronics.Recipe[]>>() {}.getType();
            machines.putAll(new com.google.gson.Gson().fromJson(reader, type));
        } catch (java.io.IOException ex) {
            throw new IllegalStateException(ex);
        }
        List<Electronics.Recipe> parts = new ArrayList<>(), chips = new ArrayList<>();
        for (Electronics.Recipe r : Electronics.recipes) {
            if (r.output.matches("[pgm]4_.*|.*motherboard")) chips.add(r);
            else if (r.output.matches(
                    "resistor|capacitor|diode|transistor|copper_contact|circuit_substrate|chip_casing|primitive_circuit_board|logic_gate|logic_board|octal_substrate|etched_die"))
                parts.add(r);
        }
        parts.add(output("primitive_silicon_die", 1));
        parts.get(parts.size() - 1).inputs.put("silicon_wafer", 1);
        try (java.io.Reader in =
                new java.io.InputStreamReader(
                        Plant.class.getResourceAsStream("/assets/dusttostars/automated.json"),
                        "UTF-8")) {
            Collections.addAll(
                    chips, new com.google.gson.Gson().fromJson(in, Electronics.Recipe[].class));
        } catch (java.io.IOException ex) {
            throw new IllegalStateException(ex);
        }
        machines.put("component_fabricator", parts.toArray(NONE));
        machines.put("electronics_assembler", chips.toArray(NONE));
        for (MachineKind kind :
                new MachineKind[] {
                    MachineKind.PRESS,
                    MachineKind.ROLLER,
                    MachineKind.CUTTER,
                    MachineKind.MIXER,
                    MachineKind.COMPRESSOR,
                    MachineKind.WASHER
                }) {
            List<Electronics.Recipe> all = new ArrayList<>();
            kind.recipes.forEach(
                    (input, p) -> {
                        Electronics.Recipe r = output(p.name, p.count);
                        r.inputs.put(input, kind.inputCount());
                        if (kind == MachineKind.MIXER) r.inputs.put("tin_dust", 1);
                        all.add(r);
                    });
            if (kind == MachineKind.PRESS) tungsten(all, "ingot", "plate", 1);
            if (kind == MachineKind.ROLLER) {
                tungsten(all, "ingot", "rod", 2);
                tungsten(all, "plate", "sheet", 1);
            }
            if (kind == MachineKind.CUTTER) tungsten(all, "rod", "wire", 2);
            if (kind == MachineKind.WASHER) {
                Electronics.Recipe sulfur = output("sulfur", 3);
                sulfur.inputs.put("sulfur_ore", 1);
                all.add(sulfur);
            }
            machines.put("electric_" + kind.id.replace("steam_", ""), all.toArray(NONE));
        }
    }

    static void tungsten(List<Electronics.Recipe> list, String from, String to, int qty) {
        Electronics.Recipe r = output("tungsten_" + to, qty);
        r.inputs.put("tungsten_" + from, 1);
        // Preserve the numerical selection of existing steel and tungsten jobs in old worlds.
        int i = 0;
        while (i < list.size() && !list.get(i).output.startsWith("steel_")) i++;
        list.add(i, r);
    }

    Electronics.Recipe[] recipes() {
        return machines.getOrDefault(id(), NONE);
    }

    Electronics.Recipe recipe() {
        Electronics.Recipe[] r = recipes();
        return r.length == 0 || refining() ? null : r[Math.floorMod(selected, r.length)];
    }

    @Override
    int duration() {
        Industry.Batch batch = Industry.recipe(this);
        if (batch != null) return batch.ticks;
        switch (id()) {
            case "pebf_01":
                return 600;
            case "industrial_assembly_machine":
                return 60;
            case "component_fabricator":
                return 30;
            case "electronics_assembler":
                return 100;
            case "electric_press":
            case "electric_roller":
                return 16;
            case "electric_wire_cutter":
                return 8;
            case "electric_mixer":
            case "electric_ore_washer":
                return 32;
            default:
                return 40;
        }
    }

    private BlockPos bore;
    private long fieldStamp = Long.MIN_VALUE;

    BlockPos tap() {
        long revision = FactoryWorld.revision(world, pos);
        if (revision != fieldStamp) {
            BlockPos buried = Reservoir.bore(world, pos);
            bore = buried != null ? buried : pos.down();
            fieldStamp = revision;
        }
        return bore;
    }

    @Override
    boolean run(PowerGrid grid) {
        if (tank()) {
            if (!storageReady()) return waitForInput();
            indicate();
            bank().route(grid);
            return false;
        }
        if (!structure() || !allowed(id())) return waitForInput();
        if (Fabrication.fab(id()) || id().equals(Fabrication.GAS))
            return Fabrication.tick(this, grid);
        if (Petroleum.special(id())) return Industry.tick(this, grid);
        if (!((Machine) getBlockType()).fluid()) return processItems(grid);
        boolean extract = id().equals("oil_extractor"), chem = chemistry();
        if (progress == 0 || world.getTotalWorldTime() % 20 == 0) {
            store(0);
            store(1);
            store(2);
        }
        if (extract) {
            if (fluids[0] > 7500
                    || !world.isBlockLoaded(pos.down())
                    || !Reservoir.access(world, tap(), false)) return waitForInput();
        } else if (chem) {
            if (!room() || !allowed(recipe().output)) return waitForInput();
            for (int i = 0; i < recipe().inputs.size(); i++) {
                ItemStack have = slots.getStackInSlot(i), need = recipe().part(i);
                if (!ItemStack.areItemsEqual(have, need) || have.getCount() < need.getCount())
                    return waitForInput();
            }
        } else if (fluids[1] > 7700 || fluids[2] > 7800) return waitForInput();
        if (!extract) {
            int cost = chem ? 200 : 500;
            if (pending < cost) {
                int channel = chem ? 2 : 0;
                int take = Math.min(fluids[channel], cost - pending);
                if (take > 0) {
                    fluids[channel] -= take;
                    pending += take;
                    markDirty();
                }
                if (!consume(channel, cost)) return waitForInput();
                pending = cost;
                markDirty();
            }
        }
        if (!powerJob(grid)) return false;
        if (progress >= duration()) {
            progress = 0;
            pending = 0;
            if (extract) {
                if (Reservoir.access(world, tap(), true)) fluids[0] += 500;
            } else if (chem) {
                for (int i = 0; i < recipe().inputs.size(); i++)
                    slots.extractItem(i, recipe().part(i).getCount(), false);
                produce();
            } else {
                fluids[1] += 300;
                fluids[2] += 200;
            }
            markDirty();
        }
        return true;
    }

    boolean washer() {
        return id().equals("electric_ore_washer");
    }

    boolean processItems(PowerGrid grid) {
        Electronics.Recipe r = recipe();
        if (r == null || !room()) {
            active(false);
            return false;
        }
        if (!allowed(r.output)) return waitForInput();
        for (int i = 0; i < r.inputs.size(); i++) {
            ItemStack want = r.part(i), have = slots.getStackInSlot(i);
            if (!ItemStack.areItemsEqual(want, have) || have.getCount() < want.getCount()) {
                active(false);
                return false;
            }
        }
        if (washer() && steam < 250) {
            active(false);
            return false;
        }
        if (!powerJob(grid)) return false;
        if (progress >= duration()) {
            progress = 0;
            for (int i = 0; i < r.inputs.size(); i++)
                slots.extractItem(i, r.part(i).getCount(), false);
            if (washer()) steam -= 250;
            produce();
            markDirty();
        }
        return true;
    }

    boolean waitForInput() {
        active(false);
        FactoryWorld.grid(world).retry(pos);
        return false;
    }

    boolean room() {
        ItemStack out = slots.getStackInSlot(8);
        return out.isEmpty()
                || out.getItem() == recipe().item()
                        && out.getCount() + recipe().count <= out.getMaxStackSize()
                        && !(out.getItem() instanceof Hardware);
    }

    void produce() {
        ItemStack s = recipe().product();
        if (s.getItem() instanceof Hardware) ((Hardware) s.getItem()).characterize(s, world.rand);
        s.grow(slots.getStackInSlot(8).getCount());
        slots.setStackInSlot(8, s);
    }

    @Override
    int reason() {
        // Menu polling must not assemble a multiblock or advance a job.
        if (getBlockType() instanceof Heavy
                && !complete
                && !(id().equals("oil_extractor") && !expanded)) return 11;
        if (tank()) return 10;
        if (Petroleum.special(id())) return stop;
        if (Petroleum.engine(id()))
            return power().energy + power().limit > power().capacity
                    ? 9
                    : running() || credit >= power().limit || fuelVolume() > 0 ? 0 : 8;
        if (power().role == Role.SOURCE)
            return power().energy + power().limit > power().capacity
                    ? 9
                    : steam == 0 && slots.getStackInSlot(0).isEmpty() ? 8 : 0;
        if (recipe() != null) {
            if (!room()) return 2;
            for (int i = 0; i < recipe().inputs.size(); i++) {
                ItemStack a = recipe().part(i), b = slots.getStackInSlot(i);
                if (!ItemStack.areItemsEqual(a, b) || b.getCount() < a.getCount()) return 1;
            }
            if (washer() && steam < 250) return 4;
        }
        if (id().equals("oil_extractor")) {
            if (!world.isBlockLoaded(pos.down()) || !Reservoir.access(world, tap(), false))
                return 5;
            if (fluids[0] > 7500) return 7;
        }
        if (refining() && (fluids[1] > 7700 || fluids[2] > 7800)) return 7;
        if (chemistry() && pending < 200 || refining() && pending < 500) return 6;
        return running() ? 0 : power().energy < power().limit ? 3 : 0;
    }

    String extra() {
        if (chemistry()) return "200 mB feedstock per batch";
        if (recipe() != null && Technology.required(recipe().output) != null)
            return Technology.required(recipe().output).title;
        if (washer()) return "250 mB water per batch";
        if (id().endsWith("turbine")) return "600 mB steam per second";
        if (recipe() != null && !id().equals("chemical_processor"))
            return duration() + " ticks per batch";
        if (tank() || id().equals("primitive_oil_processor") || id().equals("oil_extractor"))
            return "mB  Oil " + fluids[0] + "  Fuel " + fluids[1] + "  Feed " + fluids[2];
        return id().equals("coal_generator") ? "Coal or coke" : "";
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound n) {
        if (bank != null) n.setTag("Compartments", bank.save());
        n.setIntArray("OilChannels", fluids.clone());
        n.setIntArray("LiquidInput", intake.clone());
        n.setLong("BurnCredit", credit);
        n.setInteger("FuelChannel", fuelChannel);
        n.setInteger("FeedWater", water);
        n.setInteger("Vapor", vapor);
        n.setBoolean("Expanded", expanded);
        n.setInteger("Held", pending);
        n.setTag("PlantSlots", slots.serializeNBT());
        n.setInteger("Selected", selected);
        return super.writeToNBT(n);
    }

    @Override
    public void readFromNBT(NBTTagCompound n) {
        super.readFromNBT(n);
        bank = null;
        if (n.hasKey("Compartments")) {
            bank = new FluidBank(this);
            bank.load(n.getCompoundTag("Compartments"));
        }
        int[] data = n.getIntArray("OilChannels");
        int[] input = n.getIntArray("LiquidInput");
        for (int i = 0; i < fluids.length; i++) {
            fluids[i] = i < data.length ? Math.max(0, data[i]) : 0;
            intake[i] = i < input.length ? Math.max(0, input[i]) : 0;
        }
        credit = Math.max(0, n.getLong("BurnCredit"));
        fuelChannel = n.hasKey("FuelChannel") ? n.getInteger("FuelChannel") : -1;
        water = n.getInteger("FeedWater");
        vapor = n.getInteger("Vapor");
        expanded = n.getBoolean("Expanded");
        stamp = Long.MIN_VALUE;
        pending = n.getInteger("Held");
        selected = n.getInteger("Selected");
        NBTTagCompound inv = n.getCompoundTag("PlantSlots");
        inv.setInteger("Size", 9);
        slots.deserializeNBT(inv);
    }
}
