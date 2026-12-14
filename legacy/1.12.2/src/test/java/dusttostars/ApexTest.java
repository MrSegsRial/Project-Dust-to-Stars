package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fluids.*;

import org.junit.*;

import java.util.*;

public class ApexTest {
    @BeforeClass
    public static void setup() throws Exception {
        ElectricalTest.setup();
    }

    final FrontierTest f = new FrontierTest();

    @Before
    public void unlock() {
        f.all();
    }

    @Test
    public void universalTransfer() {
        Plant a = f.rig.plant(f.p, "industrial_fluid_tank"),
                b = f.rig.plant(f.p.east(2), "industrial_fluid_tank");
        f.rig.pipe(f.p.east());
        Petroleum.Tank io = new Petroleum.Tank(a);
        FluidStack lava = new FluidStack(FluidRegistry.LAVA, 35000);
        assertEquals(32000, io.fill(lava, false));
        assertEquals(0, a.bank().used);
        assertEquals(32000, io.fill(lava, true));
        lava.tag = new NBTTagCompound();
        lava.amount = 100;
        for (int i = 0; i < 10; i++) {
            lava.tag.setInteger("variant", i);
            assertEquals(i < 9 ? 100 : 0, io.fill(lava, true));
        }
        assertNull(io.drain(lava, false));
        a.bank().export = true;
        a.readFromNBT(a.writeToNBT(new NBTTagCompound()));
        a.onLoad();
        assertEquals(32900, a.bank().used);
        assertTrue(a.bank().export);
        a.wake();
        f.w.advance(45);
        assertTrue(b.bank().used > 0);
        assertEquals(32900, a.bank().used + b.bank().used);
        lava.tag.setInteger("variant", 1);
        assertEquals(100, io.drain(lava, true).amount);
    }

    @Test
    public void sulfurAndApex() {
        int offset = 0;
        for (String id : new String[] {"electric_ore_washer", "industrial_assembly_machine"}) {
            Plant t = f.powered(id, offset);
            offset += 5;
            t.selected = t.recipes().length - 1;
            Electronics.Recipe r = t.recipe();
            assertEquals(offset == 5 ? "sulfur" : "industrial_apex_assembly", r.output);
            t.steam = 250;
            for (int i = 0; i < r.inputs.size(); i++)
                assertTrue(t.ports.insertItem(i, r.part(i), false).isEmpty());
            FactoryWorld.discoveries(f.w).flags = ~Technology.required(r.output).bit;
            f.w.advance(65);
            assertEquals(0, t.progress);
            assertTrue(t.slots.getStackInSlot(8).isEmpty());
            f.all();
            f.w.advance(85);
            assertSame(r.item(), t.slots.getStackInSlot(8).getItem());
            assertEquals(r.count, t.slots.getStackInSlot(8).getCount());
        }
    }

    @Test
    public void blockedOutputs() {
        Plant t = f.powered(Fabrication.GAS, 0);
        t.water = 1000;
        for (int c = 7; c <= 8; c++) {
            t.fluids[c] = c == 7 ? 6001 : 7001;
            t.wake();
            f.w.advance(30);
            assertEquals(0, t.progress);
            assertEquals(1000, t.water);
            t.fluids[c] = 0;
        }
        t.wake();
        f.w.advance(600);
        assertEquals(0, t.water);
        assertEquals(2000, t.fluids[7]);
        assertEquals(1000, t.fluids[8]);
    }

    @Test
    public void deterministicMixedLot() {
        Plant dice = f.powered(Fabrication.DICE, 0);
        ItemStack wafer = f.stack("functional_p16_100", 1);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("DieModel", "p16_100");
        tag.setInteger("Density", 2);
        tag.setLong("Lot", 1); // Java Random gives 85 then 6 against a 50% cutoff.
        wafer.setTagCompound(tag);
        f.put(dice, 0, wafer);
        f.put(dice, 1, f.stack("chip_casing", 2));
        f.w.advance(130);
        int good = 0;
        for (int i = 7; i <= 8; i++) {
            ItemStack s = dice.slots.getStackInSlot(i);
            assertFalse(s.isEmpty());
            if (Journal.quests[59].matches(s)) good++;
        }
        assertEquals(1, good);
    }

    @Test
    public void atlas() {
        EntityPlayer p = new UnattendedTest().builder(false);
        p.setHeldItem(EnumHand.MAIN_HAND, f.stack("quest_book", 1));
        Journal.Menu m = new Journal.Menu(p, null);
        Set<Integer> seen = new HashSet<>();
        walk(Journal.quests.length - 1, seen);
        assertEquals(Journal.quests.length - 24, seen.size());
        Journal.login(
                new net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent(p));
        p.inventory.mainInventory.set(2, f.stack("primitive_cable", 1));
        p.inventoryContainer.detectAndSendChanges();
        assertFalse(m.enchantItem(p, 25));
        p.inventory.mainInventory.set(2, ItemStack.EMPTY);
        p.inventory.mainInventory.set(3, f.stack("primitive_steam_turbine", 1));
        assertTrue(m.enchantItem(p, 24));
        assertEquals(1, p.inventory.mainInventory.get(3).getCount());
        assertFalse(m.enchantItem(p, 24));
        assertTrue(m.enchantItem(p, 25));
        assertTrue(Journal.quests[63].matches(f.stack("star_quarry_s1", 1)));
    }

    void walk(int n, Set<Integer> seen) {
        if (!seen.add(n)) return;
        for (int parent : Journal.quests[n].needs) {
            assertTrue(parent >= 24 && parent < n);
            walk(parent, seen);
        }
    }
}
