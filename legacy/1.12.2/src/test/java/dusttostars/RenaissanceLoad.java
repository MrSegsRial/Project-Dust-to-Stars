package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;

import org.junit.*;

import java.util.*;

/**
 * Explicit benchmark of actual mod tiles and network code on the Forge test world. External sources
 * and sinks provide fuel/inputs and collect outputs at known intervals.
 */
public class RenaissanceLoad {
    static final boolean APEX = Boolean.getBoolean("apex");
    static final int N = APEX ? 288000 : 72000,
            IDLE = APEX ? 48000 : 12000,
            ROWS = APEX ? 50 : 25,
            STEP = APEX ? 3 : 1;
    final List<Quarry.Tile> rigs = new ArrayList<>();
    long mined;
    boolean mixed;

    static class World extends ElectricalTest.Circuit {
        int missing = -1;

        @Override
        protected boolean isChunkLoaded(int x, int z, boolean b) {
            return x != missing;
        }

        @Override
        public net.minecraft.block.state.IBlockState getBlockState(BlockPos p) {
            if ((p.getX() >> 4) == missing) throw new AssertionError("unloaded " + p);
            return super.getBlockState(p);
        }
    }

    final World w = new World();
    final DigitalTest rig = new DigitalTest();
    final List<Plant> sources = new ArrayList<>(),
            jobs = new ArrayList<>(),
            wells = new ArrayList<>(),
            refineries = new ArrayList<>();
    final List<ResearchTile> labs = new ArrayList<>();
    final List<ComputerTile> hosts = new ArrayList<>();
    final List<ElectricTile> endpoints = new ArrayList<>();
    final List<BlockPos> lines = new ArrayList<>();

    static Block block(String name) {
        return Block.getBlockFromItem(Journal.item(name));
    }

    Plant plant(BlockPos p, String name) {
        w.put(p, block(name));
        Plant t = (Plant) w.getTileEntity(p);
        t.onLoad();
        return t;
    }

    boolean power, data, logistics;

    void build(String profile) {
        rig.w = w;
        power = profile.equals("power") || profile.equals("combined");
        data = profile.equals("data") || profile.equals("combined");
        logistics = profile.equals("pipes") || profile.equals("combined");
        FactoryWorld.discoveries(w).flags = -1;
        for (int i = 0; i < ROWS; i++) {
            BlockPos p = new BlockPos(1, 64, 16 * STEP * i + 3);
            if (power || data) {
                for (int n = 0; n < 200; n++)
                    w.put(
                            p.east(n),
                            Factory.line == null
                                    ? Electrical.dataCable
                                    : block("industrial_cable"));
                for (int n = 0; n < 4; n++)
                    sources.add(plant(p.east(2 + n * 5).north(), "industrial_steam_turbine"));
            }
            if (power) {
                for (int n = 0; n < 18; n++) jobs.add(plant(p.east(n).south(), "electric_press"));
                Plant well = plant(p.east(18).south(), "oil_extractor");
                wells.add(well);
                BlockPos bed = well.getPos().down();
                w.put(bed, Plant.deposit);
                Reservoir.at(w).record(bed, 2000000);
                refineries.add(plant(p.east(19).south(), "primitive_oil_processor"));
            }
            if (logistics || power) {
                for (int n = 0; n < 100; n++) w.put(p.east(18 + n).south(2), Plant.pipe);
            }
            if (data) {
                for (int n = 0; n < 11; n++) {
                    w.put(p.east(n).up(2), Electrical.dataCable);
                    if (n == 10) labs.add((ResearchTile) w.machine(p.east(n).up(), 8));
                    else hosts.add((ComputerTile) w.machine(p.east(n).up(), n < 8 ? 6 : 5));
                }
            }
            if (APEX && i < 30 && profile.equals("combined")) {
                for (int x = 11; x <= 64; x++) w.put(p.east(x).up(2), Electrical.dataCable);
                BlockPos q = p.east(64).up();
                w.put(q, block("star_quarry_o1"));
                Quarry.Tile t = (Quarry.Tile) w.getTileEntity(q);
                t.onLoad();
                // The first layer is reserved for the utility corridor.
                t.cursor = 1024;
                rigs.add(t);
                for (int j = 1024; j < 1024 + 3200; j++)
                    w.put(Quarry.Spec.O1.target(q, EnumFacing.SOUTH, j), Blocks.STONE);
            }
            if (logistics) {
                BlockPos a = p.south(6);
                lines.add(a);
                w.put(a, Factory.large);
                w.setBlockState(
                        a.east(),
                        Factory.pull
                                .getDefaultState()
                                .withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                        3);
                for (int n = 0; n < 100; n++)
                    w.put(a.east(2 + n), n % 2 == 0 ? Factory.line : Factory.ITEM_PIPE);
                w.setBlockState(
                        a.east(102),
                        Factory.push
                                .getDefaultState()
                                .withProperty(FactoryBlock.FACE, EnumFacing.WEST),
                        3);
                w.put(a.east(103), Factory.large);
            }
        }
        for (TileEntity t : w.tiles.values())
            if (t instanceof ElectricTile) endpoints.add((ElectricTile) t);
    }

    long fed, plates, oil, fuel, feed, steam, shipped, sent, generated, consumed;
    int checks, reloads;

    void computers() {
        for (ComputerTile t : hosts) {
            t.parts.insertItem(0, rig.item("primitive_motherboard"), false);
            t.parts.insertItem(1, rig.item("p4_100"), false);
            t.parts.insertItem(3, rig.item("m4_32"), false);
            t.parts.insertItem(7, rig.item("primitive_power_supply"), false);
            if (APEX && !t.server()) QuarryTest.word(rig, t);
            t.disks.insertItem(0, rig.item("industrial_hdd"), false);
        }
    }

    FactoryBlock.Crate crate(BlockPos p) {
        return (FactoryBlock.Crate) w.getTileEntity(p);
    }

    void service(boolean last) {
        for (Plant t : sources) {
            if (!last) {
                steam += 2000 - t.steam;
                t.steam = 2000;
                t.wake();
            }
        }
        for (Quarry.Tile q : rigs)
            for (int k = 0; k < 20; k++) mined += q.extraction.extractItem(k, 64, false).getCount();
        for (Plant t : jobs) {
            plates += t.ports.extractItem(8, 64, false).getCount();
            if (!last && (!mixed || t.getPos().getX() % 2 == 0)) {
                ItemStack s = t.recipe().part(0).copy();
                s.setCount(64);
                fed += 64 - t.ports.insertItem(0, s, false).getCount();
            }
        }
        for (Plant t : refineries) {
            fuel += t.fluids[1];
            feed += t.fluids[2];
            t.fluids[1] = t.fluids[2] = 0;
        }
        for (BlockPos a : lines) {
            FactoryBlock.Crate c = crate(a), d = crate(a.east(103));
            for (int i = 0; i < 2; i++) {
                shipped += d.removeStackFromSlot(i).getCount();
                if (!last) {
                    sent += 64 - c.getStackInSlot(i).getCount();
                    c.setInventorySlotContents(i, new ItemStack(Items.IRON_INGOT, 64));
                }
            }
        }
        for (ResearchTile t : labs)
            if (!last && t.job == null) {
                t.samples.setStackInSlot(0, rig.item("minecraft:iron_ingot"));
                t.samples.setStackInSlot(1, rig.item("minecraft:iron_ingot"));
                t.start(Research.index.get("iron"));
            }
    }

    void links(boolean off) {
        for (int i = 0; i < ROWS; i++) {
            BlockPos p = new BlockPos(1, 64, 16 * STEP * i + 3);
            if (power || data) w.put(p.east(4), off ? Blocks.AIR : block("industrial_cable"));
            if (data) w.put(p.up(2).east(4), off ? Blocks.AIR : Electrical.dataCable);
            if (logistics) w.put(p.south(6).east(15), off ? Blocks.AIR : Factory.line);
            if (power || logistics) w.put(p.south(2).east(18), off ? Blocks.AIR : Plant.pipe);
        }
    }

    void chunk(boolean off) {
        w.missing = off ? 3 : -1;
        for (int i = 0; i < ROWS; i++)
            FactoryWorld.boundary(FactoryWorld.get(w), new ChunkPos(3, STEP * i), off);
    }

    void reload() {
        // Serialize every tile. Remove from world and restore inventories and ports through normal
        // NBT hooks.
        Map<BlockPos, NBTTagCompound> saves = new LinkedHashMap<>();
        for (TileEntity t : w.tiles.values()) {
            saves.put(t.getPos(), t.writeToNBT(new NBTTagCompound()));
            t.onChunkUnload();
        }
        w.tiles.clear();
        Reservoir r = Reservoir.at(w);
        r.readFromNBT(r.writeToNBT(new NBTTagCompound()));
        for (int i = 0; i < ROWS; i++)
            for (int x = 0; x < 13; x++)
                FactoryWorld.boundary(FactoryWorld.get(w), new ChunkPos(x, STEP * i), true);
        for (Map.Entry<BlockPos, NBTTagCompound> e : saves.entrySet()) {
            BlockPos pos = e.getKey();
            net.minecraft.block.state.IBlockState state = w.getBlockState(pos);
            TileEntity t = state.getBlock().createTileEntity(w, state);
            t.readFromNBT(e.getValue());
            t.setWorld(w);
            w.tiles.put(pos, t);
            t.onLoad();
        }
        rigs.replaceAll(
                old -> {
                    Quarry.Tile t = (Quarry.Tile) w.getTileEntity(old.getPos());
                    assertEquals(old.cursor, t.cursor);
                    assertEquals(old.progress, t.progress);
                    assertEquals(old.output.serializeNBT(), t.output.serializeNBT());
                    return t;
                });
        endpoints.replaceAll(t -> (ElectricTile) w.getTileEntity(t.getPos()));
        sources.replaceAll(t -> (Plant) w.getTileEntity(t.getPos()));
        jobs.replaceAll(t -> (Plant) w.getTileEntity(t.getPos()));
        wells.replaceAll(t -> (Plant) w.getTileEntity(t.getPos()));
        refineries.replaceAll(t -> (Plant) w.getTileEntity(t.getPos()));
        hosts.replaceAll(t -> (ComputerTile) w.getTileEntity(t.getPos()));
        labs.replaceAll(t -> (ResearchTile) w.getTileEntity(t.getPos()));
        assertEquals(saves.size(), w.tiles.size());
        reloads++;
    }

    void checkPool() {
        for (ResearchTile lab : labs) {
            DataBus.Pool p = FactoryWorld.bus(w).totals(w, lab.getPos());
            long cpu = 0, ram = 0, free = 0, n = 0;
            for (ComputerTile h : hosts)
                if (h.server() && h.online && h.getPos().getZ() == lab.getPos().getZ()) {
                    cpu += h.stats().cpu;
                    ram += h.stats().bytes;
                    free += 16384;
                    n++;
                }
            assertEquals(n, p.online);
            assertEquals(cpu, p.cpu);
            assertEquals(ram, p.bytes);
            assertEquals(free, p.free);
            checks++;
        }
    }

    static long used() {
        Runtime r = Runtime.getRuntime();
        return (r.totalMemory() - r.freeMemory()) / 1024;
    }

    static long retained() {
        System.gc();
        return used();
    }

    void measure(String name) {
        build(name);
        long[] timing = new long[N];
        int worst = 0, slow = 0;
        long reloadPeak = 0, offPeak = 0;
        int reloadSlow = 0;
        long initial = retained(), peak = initial, mid = 0;
        PowerGrid grid = FactoryWorld.grid(w);
        for (int i = 0; i < N; i++) {
            w.now++;
            long start = System.nanoTime();
            if (i == IDLE) computers();
            mixed = APEX && i >= 168000;
            if (APEX && i % 24000 == 0) System.out.println("tick " + i + " mined " + mined);
            if (i >= IDLE && i % 40 == 0) service(false);
            if (i > 0 && i % 6000 == 100) links(true);
            if (i % 6000 == 140) links(false);
            if (i % 6000 == 300) chunk(true);
            if (i % 6000 == 340) chunk(false);
            if (i > 0 && i % 18000 == 0) reload();
            if (power && i % 6000 == 500) {
                Plant t = jobs.get(0);
                BlockPos pos = t.getPos();
                NBTTagCompound save = t.writeToNBT(new NBTTagCompound());
                t.invalidate();
                w.put(pos, Blocks.AIR);
                Plant other = plant(pos, "electric_press");
                other.readFromNBT(save);
                other.onLoad();
                jobs.set(0, other);
                endpoints.set(endpoints.indexOf(t), other);
            }
            FactoryWorld.pulse(w);
            grid.tick(w);
            timing[i] = System.nanoTime() - start;
            if (i > 0 && i % 18000 == 0) {
                reloadPeak = Math.max(reloadPeak, timing[i]);
                if (timing[i] > 50000000L) reloadSlow++;
            } else offPeak = Math.max(offPeak, timing[i]);
            if (timing[i] > timing[worst]) worst = i;
            if (timing[i] > 50000000L) slow++;
            for (ElectricTile t : endpoints) {
                PowerGrid.Port p = t.power();
                if (p.last == w.now) {
                    if (p.role == PowerGrid.Role.SOURCE) generated += p.actual;
                    else consumed += p.actual;
                }
            }
            if (i % 100 == 0) peak = Math.max(peak, used());
            if (i == N / 2) mid = retained();
            if (i > IDLE && i % 1000 == 0) checkPool();
        }
        System.out.println(
                "PEAK "
                        + name
                        + " tick "
                        + worst
                        + " over50 "
                        + slow
                        + " neighborhoods "
                        + grid.neighborhoods);
        System.out.println(
                "RELOAD maxNs " + reloadPeak + " over50 " + reloadSlow + " otherMaxNs " + offPeak);
        service(true);
        long end = retained();
        long stored = 0;
        for (ElectricTile t : endpoints) stored += t.power().energy;
        for (Plant t : sources) steam -= t.steam;
        for (Plant t : jobs) fed -= t.slots.getStackInSlot(0).getCount();
        for (Plant t : wells)
            oil +=
                    2000000
                            - Reservoir.at(w).fields.get(Reservoir.key(t.getPos())).remaining
                            - t.fluids[0];
        for (Plant t : refineries) oil -= t.pending;
        for (BlockPos a : lines) {
            sent -=
                    ((FactoryBlock.Drive) w.getTileEntity(a.east()))
                            .cargo
                            .getStackInSlot(0)
                            .getCount();
            for (int j = 0; j < 108; j++) {
                sent -= crate(a).getStackInSlot(j).getCount();
                shipped += crate(a.east(103)).getStackInSlot(j).getCount();
            }
        }
        long sd = 0;
        for (ResearchTile t : labs) sd += t.sd[0];
        System.out.printf(
                Locale.ROOT,
                "RESULT %s heapKiB %d %d %d peak %d rebuilds %s energy %d %d %d steam %d plates %d"
                        + " %d shipped %d %d oil %d %d %d SD %d checks %d saves %d%n",
                name,
                initial,
                mid,
                end,
                peak,
                Arrays.toString(FactoryWorld.counters(w)),
                generated,
                consumed,
                stored,
                steam,
                fed,
                plates,
                sent,
                shipped,
                oil,
                fuel,
                feed,
                sd,
                checks,
                reloads);
        report(name + " idle", Arrays.copyOfRange(timing, 0, IDLE));
        report(name + " active", Arrays.copyOfRange(timing, IDLE, APEX ? 168000 : N));
        if (APEX) {
            report(name + " mixed", Arrays.copyOfRange(timing, 168000, N));
            long advanced = 0;
            for (Quarry.Tile q : rigs) {
                assertTrue(q.cursor > 1024);
                advanced += q.cursor - 1024;
            }
            System.out.println("QUARRY mined " + mined + " advanced " + advanced);
            assertEquals(advanced, mined);
        }
        report(name + " total", timing);
        assertEquals(generated, stored + consumed);
        assertEquals(generated, steam * 80);
        assertEquals(fed, plates);
        assertEquals(sent, shipped);
        assertEquals(oil, fuel + feed);
        assertEquals(fuel * 2, feed * 3);
        if (data) {
            assertTrue(sd > 0);
            assertEquals(0, sd % 48);
        }
        if (logistics) assertTrue(shipped > 0);
        if (power) assertTrue(plates > 0 && oil > 0);
    }

    static void report(String id, long[] t) {
        Arrays.sort(t);
        int n = t.length;
        System.out.printf(
                Locale.ROOT,
                "TIMES %s %.4f %.4f %.4f %.4f %.4f ms%n",
                id,
                Arrays.stream(t).average().getAsDouble() / 1e6,
                t[n / 2] / 1e6,
                t[n * 95 / 100] / 1e6,
                t[n * 99 / 100] / 1e6,
                t[n - 1] / 1e6);
    }

    @BeforeClass
    public static void init() throws Exception {
        ElectricalTest.setup();
    }

    @Test
    public void a() {
        measure("combined");
    }

    @Test
    public void b() {
        if (!APEX) measure("power");
    }

    @Test
    public void c() {
        if (!APEX) measure("pipes");
    }

    @Test
    public void d() {
        if (!APEX) measure("data");
    }
}
