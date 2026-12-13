package dusttostars;

import static dusttostars.Research.*;

import static org.junit.Assert.*;

import com.google.gson.JsonParser;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

import java.io.InputStreamReader;
import java.util.Arrays;

public class ResearchTest {
    @BeforeClass
    public static void bootstrap() throws Exception {
        FactoryIntegrationTest.bootstrap();
    }

    DigitalTest rig = new DigitalTest();
    ElectricalTest.Circuit w = rig.w;
    BlockPos p = new BlockPos(4, 64, 4);
    ResearchTile station;
    ElectricTile battery;
    ComputerTile server;
    DataBus bus;

    @Before
    public void wire() {
        station = (ResearchTile) w.machine(p, 8);
        server = rig.install(p.east(2), 6);
        server.disks.insertItem(0, rig.item("fh_03"), false);
        battery = w.machine(p.down(2), 2);
        battery.power().energy = PowerGrid.units(60000);
        for (int i = 0; i < 7; i++) {
            w.wire(p.east(i).down());
            w.put(p.east(i).up(), Electrical.dataCable);
        }
        bus = FactoryWorld.bus(w);
        w.advance(1);
        assertTrue(server.online);
        assertEquals(5, station.watts);
    }

    void upgrade() {
        server.parts.setStackInSlot(1, rig.item("p4_400"));
        server.parts.setStackInSlot(2, rig.item("g4_500"));
        server.parts.setStackInSlot(3, rig.item("m4_128"));
        server.parts.setStackInSlot(4, rig.item("m4_128"));
        server.parts.setStackInSlot(7, rig.item("improved_primitive_power_supply"));
        server.parts.setStackInSlot(8, rig.item("cooling_fan"));
        NBTTagCompound board = server.parts.getStackInSlot(0).getSubCompound("Hardware");
        board.setInteger("CpuPct", 100);
        board.setInteger("GpuPct", 100);
        board.setInteger("Penalty", 0);
        server.parts.getStackInSlot(1).getSubCompound("Hardware").setInteger("ClockKHz", 420);
        w.advance(1);
    }

    void iron(ResearchTile t) {
        t.samples.setStackInSlot(0, rig.item("minecraft:iron_ingot"));
        t.samples.setStackInSlot(3, rig.item("minecraft:iron_ingot"));
        assertTrue(t.start(index.get("iron")));
    }

    @Test
    public void allAnalyses() {
        upgrade();
        long[] earned = new long[3];
        for (Job j : analyses) {
            int slot = 0;
            for (String key : j.samples.keySet()) {
                ItemStack s = rig.item(key);
                s.setCount(j.samples.get(key));
                assertTrue(station.samples.insertItem(slot++, s, false).isEmpty());
            }
            assertTrue(station.start(j));
            assertFalse(station.start(j));
            station.work = j.total() - 1;
            assertArrayEquals(earned, station.sd);
            assertTrue(j.matches(station.samples));
            w.advance(1);
            for (int i = 0; i < 3; i++) earned[i] += j.sd[i];
            assertArrayEquals(earned, station.sd);
            assertNull(station.job);
            for (int i = 0; i < 4; i++) assertTrue(station.samples.getStackInSlot(i).isEmpty());
        }
        w.advance(3);
        assertArrayEquals(earned, station.sd);
    }

    @Test
    public void interruptions() {
        long energy = battery.power().energy;
        iron(station);
        w.advance(5);
        assertEquals(500, station.work);
        assertEquals(5 * (40 + server.stats().watts), energy - battery.power().energy);
        ItemStack held = station.samples.extractItem(0, 1, false);
        w.advance(2);
        assertEquals(State.SAMPLE, station.status);
        assertEquals(500, station.work);
        station.samples.insertItem(1, held, false);
        w.put(p.down(), Blocks.AIR);
        w.advance(2);
        assertEquals(State.POWER, station.status);
        assertEquals(500, station.work);
        w.wire(p.down());
        w.put(server.getPos().down(), Blocks.AIR);
        w.advance(1);
        assertEquals(State.SERVER, station.status);
        assertEquals(500, station.work);
        w.wire(server.getPos().down());
        w.advance(1);
        assertEquals(600, station.work);
        w.put(p.up().east(), Blocks.AIR);
        w.advance(2);
        assertEquals(State.SERVER, station.status);
        assertEquals(600, station.work);
        w.put(p.up().east(), Electrical.dataCable);
        battery.power().energy = server.stats().watts + 39;
        w.advance(1);
        assertEquals(State.GRID, station.status);
        assertEquals(34, battery.power().energy);
        battery.power().energy = 100000;
        station.work = station.job.total() - 1;
        w.advance(1);
        assertNull(station.job);
        assertEquals(48, station.sd[0]);
    }

    @Test
    public void exclusiveAndSplit() {
        ResearchTile b = (ResearchTile) w.machine(p.east(4), 8);
        iron(station);
        iron(b);
        w.advance(20);
        assertEquals(2000, station.work + b.work);
        assertEquals(0, b.work);
        station.paused = true;
        w.advance(3);
        assertTrue(b.work > 0);
        station.paused = false;
        rig.install(p.east(6), 6).disks.insertItem(0, rig.item("fh_01"), false);
        w.put(p.up().east(3), Blocks.AIR);
        w.advance(1);
        assertEquals(40, b.watts);
        assertEquals(40, station.watts);
        w.put(p.up().east(3), Electrical.dataCable);
        long prior = b.work + station.work;
        w.advance(10);
        assertEquals(
                prior + 10 * station.job.speed(bus.totals(w, p), station.work),
                b.work + station.work);
        station.work = b.work = station.job.total() - 1;
        w.advance(4);
        assertEquals(48, b.sd[0]);
        assertEquals(48, station.sd[0]);
    }

    @Test
    public void milestones() {
        upgrade();
        Discoveries ledger = FactoryWorld.discoveries(w);
        Arrays.fill(station.sd, 3000);
        assertFalse(station.start(index.get("eight")));
        long[] remaining = station.sd.clone();
        for (Job j : projects) {
            if (j.id.equals("tungsten")) {
                assertFalse(station.start(j));
                String[] parts = {
                    "expanded_octal_motherboard",
                    "p8_3300",
                    "g8_3300",
                    "m8_4096",
                    "m8_2048",
                    "m8_512",
                    "m8_4096",
                    "heavy_psu",
                    "dual_cooler"
                };
                for (int i = 0; i < parts.length; i++)
                    server.parts.setStackInSlot(i, rig.item(parts[i]));
                w.advance(2);
            }
            if (j.id.equals("fab")) {
                server.disks.setStackInSlot(0, rig.item("advanced_hdd"));
                w.advance(2);
            }
            if (j.id.equals("quarry")) {
                assertFalse(station.start(j));
                QuarryTest.word(rig, server);
                w.advance(2);
            }
            assertTrue(j.id, station.start(j));
            assertTrue(j.seconds > 0);
            station.work = j.total() - 1;
            w.advance(1);
            for (int i = 0; i < 3; i++) remaining[i] -= j.sd[i];
            assertArrayEquals(remaining, station.sd);
            assertTrue((ledger.flags & j.bit) != 0);
            assertFalse(station.start(j));
            assertNull(station.job);
        }
        Discoveries saved = new Discoveries(Discoveries.KEY);
        saved.readFromNBT(ledger.writeToNBT(new NBTTagCompound()));
        assertEquals((1L << projects.size()) - 1, saved.flags);
    }

    @Test
    public void restoreInFlight() {
        station.sd[0] = 32;
        Job j = index.get("metals");
        assertTrue(station.start(j));
        w.advance(40);
        long old = station.work;
        station.paused = true;
        station.samples.setStackInSlot(3, rig.item("transistor"));
        NBTTagCompound saved = station.writeToNBT(new NBTTagCompound());
        station.invalidate();
        station = new ResearchTile();
        station.setWorld(w);
        station.readFromNBT(saved);
        w.tiles.put(p, station);
        station.onLoad();
        w.advance(1);
        assertEquals(old, station.work);
        assertSame(j, station.job);
        assertTrue(station.paused);
        assertEquals(Journal.item("transistor"), station.samples.getStackInSlot(3).getItem());
        assertEquals(32, station.sd[0]);
        station.paused = false;
        station.work = station.job.total() - 1;
        w.advance(2);
        assertEquals(0, station.sd[0]);
        assertEquals(1, FactoryWorld.discoveries(w).flags);
    }

    @Test
    public void scalingAndRequirements() {
        DataBus.Pool pool = new DataBus.Pool();
        Job j = index.get("eight");
        long[] enough = {100, 100, 100};
        assertEquals(State.PRIOR, j.check(pool, 0, enough, null));
        assertEquals(State.DATA, j.check(pool, j.parents, new long[3], null));
        assertEquals(State.SERVER, j.check(pool, j.parents, enough, null));
        pool.online = 1;
        assertEquals(State.CPU, j.check(pool, j.parents, enough, null));
        pool.cpu = 35000;
        assertEquals(State.GPU, j.check(pool, j.parents, enough, null));
        pool.gpu = 30000;
        assertEquals(State.MEMORY, j.check(pool, j.parents, enough, null));
        pool.bytes = 256;
        pool.latency = 90001;
        assertEquals(State.DELAY, j.check(pool, j.parents, enough, null));
        pool.latency = 90000;
        assertEquals(State.DISK, j.check(pool, j.parents, enough, null));
        pool.free = 512;
        pool.read = pool.write = 1000;
        assertEquals(State.RUN, j.check(pool, j.parents, enough, null));
        assertEquals(100, j.speed(pool, 0));
        pool.cpu *= 2;
        assertEquals(200, j.speed(pool, 0));
        assertEquals(200, j.speed(pool, j.total() / 2));
        long sim = j.speed(pool, j.total() / 4);
        pool.gpu *= 2;
        assertTrue(sim < j.speed(pool, j.total() / 4));
        pool.cpu = pool.gpu = 999999;
        for (int i = 0; i < 4; i++) assertEquals(300, j.speed(pool, i * j.total() / 4));
    }

    @Test
    public void remoteAccessAndTelemetry() {
        ComputerTile a = rig.install(p.east(4), 5), b = rig.install(p.east(6), 5);
        w.advance(1);
        assertSame(station, bus.station(a));
        assertSame(station, bus.station(b));
        assertNull(bus.station(server));
        ResearchMenu left = new ResearchMenu(new InventoryPlayer(null), station, a);
        ResearchMenu right = new ResearchMenu(new InventoryPlayer(null), station, b);
        iron(station);
        w.advance(5);
        left.detectAndSendChanges();
        right.detectAndSendChanges();
        assertArrayEquals(left.values, right.values);
        assertSame(index.get("iron"), ResearchMenu.decode((int) left.values[4]));
        assertEquals(station.work * 1000 / station.job.total(), left.values[5]);
        w.put(p.up().east(5), Blocks.AIR);
        assertFalse(bus.linked(b, station));
        assertTrue(bus.linked(a, station));
        w.put(p.up().east(5), Electrical.dataCable);
        assertTrue(bus.linked(b, station));
        w.put(a.getPos().down(), Blocks.AIR);
        w.advance(1);
        assertNull(bus.station(a));
        assertFalse(bus.linked(a, station));
    }

    @Test
    public void stationRecipe() throws Exception {
        try (InputStreamReader in =
                new InputStreamReader(
                        getClass()
                                .getResourceAsStream(
                                        "/assets/dusttostars/recipes/central_research_station.json"),
                        "UTF-8")) {
            ShapedRecipes recipe =
                    ShapedRecipes.deserialize(new JsonParser().parse(in).getAsJsonObject());
            assertSame(
                    Journal.item("central_research_station"), recipe.getRecipeOutput().getItem());
            assertEquals(9, recipe.getIngredients().size());
            for (net.minecraft.item.crafting.Ingredient ingredient : recipe.getIngredients())
                assertFalse(ingredient.getMatchingStacks()[0].isEmpty());
        }
    }

    @Test
    public void concurrentDiscoveryChargesOnlyTheFirstFinisher() {
        ResearchTile other = (ResearchTile) w.machine(p.east(4), 8);
        w.put(p.up().east(3), Blocks.AIR);
        rig.install(p.east(6), 6).disks.insertItem(0, rig.item("fh_01"), false);
        w.advance(1);
        other.sd[0] = station.sd[0] = 32;
        Job metals = index.get("metals");
        assertTrue(station.start(metals));
        assertTrue(other.start(metals));
        other.work = metals.total() - 1;
        station.work = station.job.total() - 1;
        w.advance(2);
        assertEquals(metals.bit, FactoryWorld.discoveries(w).flags);
        assertEquals(32, other.sd[0] + station.sd[0]);
        assertNull(station.job);
        assertNull(other.job);
    }

    @Test
    public void remoteControlsAndDistance() {
        ComputerTile computer = rig.install(p.east(4), 5);
        w.advance(1);
        net.minecraft.entity.player.EntityPlayer player =
                new net.minecraft.entity.player.EntityPlayer(
                        w,
                        new com.mojang.authlib.GameProfile(
                                new java.util.UUID(1, 2), "Researcher")) {
                    public boolean isSpectator() {
                        return false;
                    }

                    public boolean isCreative() {
                        return false;
                    }
                };
        player.setPosition(14, 64, 4);
        ResearchMenu menu = new ResearchMenu(player.inventory, station, computer);
        assertTrue(menu.canInteractWith(player));
        assertFalse(new ResearchMenu(player.inventory, station, null).canInteractWith(player));
        ItemStack stack = rig.item("minecraft:iron_ingot");
        stack.setCount(2);
        player.inventory.mainInventory.set(9, stack);
        assertEquals(2, menu.transferStackInSlot(player, 4).getCount());
        assertTrue(player.inventory.mainInventory.get(9).isEmpty());
        assertTrue(menu.enchantItem(player, 1));
        menu.detectAndSendChanges();
        w.advance(3);
        assertTrue(menu.enchantItem(player, 121));
        w.advance(2);
        assertEquals(300, station.work);
        assertTrue(menu.enchantItem(player, 122));
        w.advance(1);
        assertEquals(400, station.work);
        w.put(p.east(3).up(), Blocks.AIR);
        assertFalse(menu.canInteractWith(player));
        assertFalse(menu.enchantItem(player, 123));
        assertTrue(menu.transferStackInSlot(player, 0).isEmpty());
        w.put(p.east(3).up(), Electrical.dataCable);
        assertTrue(menu.enchantItem(player, 123));
        assertEquals(0, station.work);
        assertEquals(2, station.samples.getStackInSlot(0).getCount());
        assertEquals(0, station.sd[0]);
    }

    @Test
    public void oldAnalysisPreservesFraction() {
        iron(station);
        NBTTagCompound n = station.writeToNBT(new NBTTagCompound());
        n.removeTag("ResearchTotal");
        n.setLong("ResearchWork", 6 * 20 * 100 / 2);
        station.readFromNBT(n);
        assertSame(index.get("iron"), station.job);
        assertEquals(station.job.total() / 2, station.work);
        station.readFromNBT(station.writeToNBT(new NBTTagCompound()));
        assertEquals(station.job.total() / 2, station.work);
    }

    @Test
    public void timedResearchWithAndWithoutSecondServer() {
        Job j = index.get("iron");
        DataBus.Pool first = bus.totals(w, p);
        int eta = j.eta(first);
        assertEquals(300, eta);
        ComputerTile second = rig.install(p.east(4), 6);
        second.disks.insertItem(0, rig.item("fh_03"), false);
        w.advance(2);
        DataBus.Pool farm = bus.totals(w, p);
        assertEquals(2, farm.online);
        assertEquals(first.cpu + second.stats().cpu, farm.cpu);
        assertTrue(j.eta(farm) < eta);
        iron(station);
        int predicted = j.eta(farm);
        int elapsed = 0;
        while (station.job != null && elapsed < 6001) {
            w.advance(1);
            elapsed++;
        }
        assertEquals(predicted, (elapsed + 19) / 20);
        assertNull(station.job);
        assertEquals(48, station.sd[0]);
    }
}
