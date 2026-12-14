package dusttostars;

import static dusttostars.Research.*;

import static org.junit.Assert.*;

import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.math.*;

import org.junit.*;

import java.util.*;

public class RenaissanceTest {
    @BeforeClass
    public static void bootstrap() throws Exception {
        ElectricalTest.setup();
    }

    final DigitalTest rig = new DigitalTest();
    final ElectricalTest.Circuit w = rig.w;
    final BlockPos p = rig.p;

    @Test
    public void queueSurvivesAndSkipsBlockedJobs() {
        ResearchTest r = new ResearchTest();
        r.wire();
        ResearchTile lab = r.station;
        Job metals = index.get("metals");
        assertTrue(lab.reorder(-3));
        assertTrue(lab.reorder(-1));
        assertFalse(lab.reorder(-1));
        assertTrue(lab.reorder(-72));
        assertSame(metals, lab.queue.get(0));
        assertTrue(lab.reorder(-81));
        lab.readFromNBT(lab.writeToNBT(new NBTTagCompound()));
        assertEquals(2, lab.queue.size());
        lab.advanceQueue();
        assertNull(lab.job);
        lab.sd[0] = 32;
        lab.advanceQueue();
        assertSame(metals, lab.job);
        assertEquals(1, lab.queue.size());
        lab.work = metals.total() - 1;
        r.w.advance(1);
        assertNull(lab.job);
        assertEquals(0, lab.sd[0]);
        assertFalse(lab.reorder(-1));
        assertTrue(lab.reorder(-61));
        assertTrue(lab.queue.isEmpty());
        assertFalse(lab.reorder(-128));
    }

    @Test
    public void driveCapacityPowerAndIO() {
        ResearchTest r = new ResearchTest();
        r.wire();
        long before = r.server.stats().watts;
        for (String key :
                new String[] {"industrial_hdd", "advanced_hdd", "industrial_ssd", "advanced_ssd"}) {
            ItemStack stack = rig.item(key);
            HardDisk disk = (HardDisk) stack.getItem();
            long[] balance = {disk.capacity + 1, 0, 0};
            assertEquals(disk.capacity, disk.move(stack, balance, 0, true, Integer.MAX_VALUE));
            assertEquals(1, balance[0]);
            ItemStack restored = new ItemStack(stack.writeToNBT(new NBTTagCompound()));
            assertEquals(disk.capacity, disk.move(restored, balance, 0, false, Integer.MAX_VALUE));
            assertEquals(disk.capacity + 1, balance[0]);
            assertTrue(r.server.disks.insertItem(1, restored, false).isEmpty());
            assertEquals(before + disk.watts, r.server.stats().watts);
            r.server.disks.extractItem(1, 1, false);
            assertEquals(before, r.server.stats().watts);
            restored.getOrCreateSubCompound("ScientificData").setString("Material", "bad");
            assertFalse(HardDisk.valid(restored));
        }
    }

    @Test
    public void depletionAndPlacement() {
        BlockPos d = p.down();
        w.put(d, Plant.deposit);
        w.put(d.east(), Reservoir.seep);
        Reservoir r = Reservoir.at(w);
        r.record(d, 1000);
        assertTrue(Reservoir.scan(w, p).contains("Below"));
        assertTrue(Reservoir.access(w, d, true));
        assertTrue(Reservoir.access(w, d.east(), true));
        assertFalse(Reservoir.access(w, d, true));
        r.readFromNBT(r.writeToNBT(new NBTTagCompound()));
        w.put(d, Blocks.AIR);
        w.put(d, Plant.deposit);
        r.record(d, 5000);
        assertFalse(Reservoir.access(w, d, true));
        assertFalse(Reservoir.scan(w, p).contains("Below"));
        w.put(p.east(100), Plant.deposit);
        assertFalse(Reservoir.access(w, p.east(100), true));
    }

    @Test
    public void pagedInventory() {
        w.put(p, Factory.large);
        FactoryBlock.Large t = (FactoryBlock.Large) w.getTileEntity(p);
        Warehouse m = new Warehouse(new net.minecraft.entity.player.InventoryPlayer(null), t);
        assertEquals(108, t.getSizeInventory());
        m.getSlot(0).putStack(new ItemStack(Items.COAL, 10));
        m.change(1);
        m.getSlot(0).putStack(new ItemStack(Items.DIAMOND, 2));
        m.getSlot(53).putStack(rig.item("advanced_ssd"));
        t.readFromNBT(t.writeToNBT(new NBTTagCompound()));
        assertEquals(2, m.getSlot(0).getStack().getCount());
        assertTrue(HardDisk.valid(t.getStackInSlot(107)));
        m.change(0);
        assertEquals(10, m.getSlot(0).getStack().getCount());
    }

    @Test
    public void meterAndCut() {
        w.put(p, Meter.electric);
        w.wire(p.east());
        ElectricTile storage = w.machine(p.east(2), 2);
        storage.power().energy = 2000;
        Meter.Menu m = new Meter.Menu(w, p);
        m.detectAndSendChanges();
        assertEquals(1, m.values[2]);
        assertEquals(2000, m.values[7]);
        assertEquals(400, m.values[9]);
        w.put(p.east(), Blocks.AIR);
        w.advance(10);
        m.detectAndSendChanges();
        assertEquals(0, m.values[2]);
        assertEquals(0, m.values[7]);
        ResearchTest r = new ResearchTest();
        r.wire();
        BlockPos q = r.p.east(3).up(2);
        r.w.put(q, Meter.data);
        Meter.Menu data = new Meter.Menu(r.w, q);
        data.detectAndSendChanges();
        assertEquals(1, data.values[0]);
        assertEquals(2048, data.values[6]);
        assertEquals(2048, data.values[7]);
        r.iron(r.station);
        r.w.advance(10);
        data.detectAndSendChanges();
        assertEquals(64, data.values[11]);
    }

    @Test
    public void gatesAndReachability() {
        Set<String> made = new HashSet<>();
        long flags = 0;
        List<Electronics.Recipe> list = new ArrayList<>(Arrays.asList(Electronics.recipes));
        for (Electronics.Recipe[] a : Plant.machines.values()) Collections.addAll(list, a);
        for (Job project : projects) {
            assertEquals(project.parents, flags & project.parents);
            flags |= project.bit;
            for (int pass = 0; pass < list.size(); pass++)
                for (Electronics.Recipe recipe : list) {
                    Job gate = Technology.required(recipe.output);
                    if (gate == null || (gate.bit & flags) == 0 || made.contains(recipe.output))
                        continue;
                    boolean ok = true;
                    for (String id : recipe.inputs.keySet()) {
                        assertNotSame(id, Items.AIR, Journal.item(id));
                        if (Technology.required(id) != null && !made.contains(id)) ok = false;
                    }
                    if (ok) made.add(recipe.output);
                }
        }
        assertEquals(Technology.gates.keySet(), made);
        for (int i = 0; i < Electronics.recipes.length; i++) {
            assertEquals(-1 - i, (byte) (-1 - i));
            assertEquals(10 + i, (byte) (10 + i));
        }
    }
}
