package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

public class IndustrializationTest {
    @BeforeClass
    public static void setup() throws Exception {
        ElectricalTest.setup();
    }

    DigitalTest rig = new DigitalTest();
    ElectricalTest.Circuit w = rig.w;
    BlockPos p = rig.p;

    @Before
    public void unlock() {
        FactoryWorld.discoveries(w).flags = -1;
    }

    void place(BlockPos at, String id) {
        w.put(at, Block.getBlockFromItem(Journal.item(id)));
    }

    Plant machine(BlockPos at, String id) {
        place(at, id);
        Plant t = (Plant) w.getTileEntity(at);
        t.onLoad();
        return t;
    }

    void batch(Plant t) {
        t.power().energy = t.power().capacity;
        for (int n = 0; n < t.duration(); n++) {
            w.now++;
            assertTrue(t.id() + " tick " + n, t.run(FactoryWorld.grid(w)));
        }
        assertEquals(0, t.progress);
    }

    @Test
    public void pipeline() {
        Plant extract = machine(p, "oil_extractor"),
                tank = machine(p.east(), "industrial_fluid_tank"),
                refine = machine(p.east(2), "primitive_oil_processor"),
                chem = machine(p.east(3), "chemical_processor"),
                oil = machine(p.east(6), "crude_oil_generator");
        for (int i = 0; i <= 6; i++) w.put(p.east(i).north(), Plant.pipe);
        assertFalse(extract.run(FactoryWorld.grid(w)));
        w.put(p.down(), Plant.deposit);
        Reservoir.at(w).record(p.down(), 100000);
        batch(extract);
        extract.store(0);
        assertEquals(500, tank.amount(0));
        int lookups = w.lookups;
        for (int i = 0; i < 50; i++) extract.connections();
        assertEquals(lookups, w.lookups);
        batch(refine);
        refine.store(1);
        refine.store(2);
        assertArrayEquals(
                new int[] {0, 300, 200, 0, 0, 0, 0, 0, 0},
                java.util.stream.IntStream.range(0, Petroleum.COUNT).map(tank::amount).toArray());
        chem.run(FactoryWorld.grid(w));
        assertEquals(200, chem.pending);
        NBTTagCompound save = chem.writeToNBT(new NBTTagCompound());
        chem.readFromNBT(save);
        chem.selected = 1;
        batch(chem);
        assertEquals(0, chem.pending);
        assertEquals(4, chem.slots.getStackInSlot(8).getCount());
        assertSame(Journal.item("synthetic_rubber"), chem.slots.getStackInSlot(8).getItem());
        for (int n = 0; n < 100; n++) oil.generate();
        assertEquals(120000, oil.power().energy);
        assertArrayEquals(
                new int[] {0, 200, 0, 0, 0, 0, 0, 0, 0},
                java.util.stream.IntStream.range(0, Petroleum.COUNT).map(tank::amount).toArray());
    }

    @Test
    public void distribution() {
        Plant coal = machine(p, "coal_generator");
        place(p.east(), "industrial_cable");
        place(p.east(2), "industrial_energy_storage");
        ElectricTile storage = (ElectricTile) w.getTileEntity(p.east(2));
        storage.onLoad();
        coal.ports.insertItem(0, rig.item("minecraft:coal"), false);
        w.advance(20);
        assertEquals(12000, storage.power().energy);
        assertEquals(12000000, storage.power().capacity);
        Plant turbine = machine(p.west(3), "industrial_steam_turbine");
        turbine.steam = 600;
        for (int n = 0; n < 20; n++) turbine.generate();
        assertEquals(48000, turbine.power().energy);
        assertEquals(0, turbine.steam);
    }

    @Test
    public void machines() {
        int x = 0;
        for (String id : Plant.machines.keySet()) {
            if (Fabrication.fab(id) || id.endsWith("chemical_processor") || id.equals("pebf_01"))
                continue; // HeavyTest exercises formed controllers
            Plant t = machine(p.east(x++), id);
            assertTrue(id, t.recipes().length > 0);
            for (int n = 0; n < t.recipes().length; n++) {
                t.selected = n;
                Electronics.Recipe r = t.recipe();
                for (int i = 0; i < r.inputs.size(); i++) {
                    assertFalse(r.output, r.part(i).isEmpty());
                    assertTrue(r.output, t.ports.insertItem(i, r.part(i).copy(), false).isEmpty());
                    assertTrue(t.ports.extractItem(i, 1, false).isEmpty());
                }
                if (Technology.required(r.output) != null) {
                    FactoryWorld.discoveries(w).flags = ~Technology.required(r.output).bit;
                    assertFalse(t.run(FactoryWorld.grid(w)));
                    assertEquals(0, t.progress);
                    FactoryWorld.discoveries(w).flags = -1;
                }
                t.steam = 250;
                batch(t);
                ItemStack product = t.ports.getStackInSlot(8);
                assertFalse(r.output, product.isEmpty());
                assertTrue(ItemStack.areItemsEqual(product, r.product()));
                assertEquals(r.count, product.getCount());
                if (product.getItem() instanceof Hardware) {
                    assertTrue(
                            ((Hardware) product.getItem())
                                    .valid(product.getSubCompound(Hardware.KEY)));
                    NBTTagCompound saved = t.writeToNBT(new NBTTagCompound());
                    t.readFromNBT(saved);
                    assertTrue(ItemStack.areItemStacksEqual(product, t.ports.getStackInSlot(8)));
                }
                assertFalse(t.ports.extractItem(8, 64, false).isEmpty());
            }
        }
    }

    @Test
    public void gate() {
        FactoryWorld.discoveries(w).flags = 0;
        for (String id : Products.items)
            if (!id.endsWith("_ssd")) assertNotNull(id, Technology.required(id));
        for (String id : Products.blocks)
            if (!id.equals("oil_deposit")
                    && !id.equals("primitive_oil_processor")
                    && !id.equals("oil_seep")) assertNotNull(id, Technology.required(id));
        w.put(p, Electronics.BENCH);
        for (int n = 0; n < Electronics.recipes.length; n++) {
            Electronics.Bench b = new Electronics.Bench();
            b.setWorld(w);
            b.setPos(p);
            b.selected = n;
            Electronics.Recipe r = b.recipe();
            if (Technology.required(r.output) == null) continue;
            for (int i = 0; i < r.inputs.size(); i++)
                assertTrue(b.inv.insertItem(i, r.part(i).copy(), false).isEmpty());
            assertTrue("ready " + r.output, b.ready());
            assertFalse(b.action(2));
            assertTrue("bypass " + r.output, b.action(2, true));
            b.inv.setStackInSlot(8, ItemStack.EMPTY);
            if (!r.output.equals("steel_fluid_pipe")) continue;
            IndustrialCraft craft = new IndustrialCraft(r);
            InventoryCrafting grid =
                    new InventoryCrafting(
                            new Container() {
                                public boolean canInteractWith(EntityPlayer player) {
                                    return true;
                                }
                            },
                            3,
                            3);
            int slot = 0;
            for (String id : r.inputs.keySet())
                for (int j = 0; j < r.inputs.get(id); j++)
                    grid.setInventorySlotContents(slot++, rig.item(id));
            assertFalse(craft.matches(grid, w));
            FactoryWorld.discoveries(w).flags = Technology.required(r.output).bit;
            assertTrue(craft.matches(grid, w));
            FactoryWorld.discoveries(w).flags = 0;
        }
    }

    @Test
    public void octal() {
        for (int index : new int[] {5, 6}) {
            ComputerTile t = (ComputerTile) w.machine(p.east(index), index);
            String[] ids = {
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
            for (int i = 0; i < ids.length; i++) {
                if (i == 1) assertFalse(t.parts.isItemValid(1, rig.item("p4_400")));
                assertTrue(ids[i], t.parts.insertItem(i, rig.item(ids[i]), false).isEmpty());
            }
            assertTrue(t.stats().cpu > 100000);
            assertTrue(t.stats().gpu > 100000);
            assertEquals(10752, t.stats().bytes);
            assertTrue(t.stats().watts <= 480);
            assertTrue(t.disks.insertItem(0, rig.item("fh_03"), false).isEmpty());
        }
    }

    @Test
    public void research() {
        DataBus.Pool pool = new DataBus.Pool();
        pool.online = 1;
        pool.cpu = 40000;
        pool.gpu = 32000;
        pool.bytes = 256;
        pool.latency = 80000;
        pool.free = 512;
        pool.read = 512;
        pool.write = 256;
        for (Research.Job j : Research.index.values()) {
            assertTrue(j.seconds >= 300 && j.seconds <= 600);
            if (j.analysis())
                assertTrue(j.find(j.category(), j.title.toUpperCase(java.util.Locale.ROOT)));
            else assertTrue(Technology.gates.containsValue(j.id));
        }
        Research.Job j = Research.index.get("manufacturing8");
        assertEquals(600, j.eta(pool));
        pool.cpu *= 3;
        pool.gpu *= 3;
        pool.read *= 3;
        pool.write *= 3;
        pool.online = 3;
        assertEquals(200, j.eta(pool));
        pool.write = 16;
        assertTrue(j.eta(pool) > 600);
        pool.free = 511;
        assertEquals(-1, j.eta(pool));
    }

    @Test
    public void electricFurnaceWaitsForDiscovery() {
        FactoryWorld.discoveries(w).flags = 0;
        ElectricTile t = w.machine(p, 3);
        t.power().energy = t.power().capacity;
        t.inventory.insertItem(0, rig.item("dense_steel_plate"), false);
        w.advance(25);
        assertEquals(0, t.progress);
        assertEquals(t.power().capacity, t.power().energy);
        assertFalse(t.inventory.getStackInSlot(0).isEmpty());
        FactoryWorld.discoveries(w).unlock(Technology.required("industrial_alloy"));
        w.advance(20 + t.duration());
        assertSame(Journal.item("industrial_alloy"), t.inventory.getStackInSlot(1).getItem());
        assertTrue(t.inventory.getStackInSlot(0).isEmpty());
    }
}
