package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.*;

import org.junit.*;

import java.util.*;

public class ComputingTest {
    @BeforeClass
    public static void setup() throws Exception {
        FactoryIntegrationTest.bootstrap();
    }

    final ElectricalTest.Circuit w = new ElectricalTest.Circuit();
    final BlockPos p = new BlockPos(2, 64, 2);

    ItemStack steam(MachineKind kind, ItemStack in) {
        BlockPos pos = p.south(2 + kind.ordinal());
        w.put(pos, DustToStars.MACHINES[kind.ordinal()]);
        SteamMachine.MachineTile t = (SteamMachine.MachineTile) w.getTileEntity(pos);
        t.cycle.steam = 2000;
        t.water = 1000;
        t.inventory.setStackInSlot(0, in);
        int jobs = in.getCount();
        t.update();
        assertNotNull(MachineAudio.active(w.getBlockState(pos)));
        for (int i = 1; i < kind.ticks * jobs; i++) t.update();
        t.update();
        assertNull(MachineAudio.active(w.getBlockState(pos)));
        return t.inventory.getStackInSlot(1);
    }

    @Test(timeout = 5000)
    public void quartzToDie() {
        ElectricTile battery = w.machine(p.west(), 2);
        battery.power().energy = PowerGrid.units(2000);
        w.wire(p);
        ElectricTile crusher = w.machine(p.east(), 4), furnace = w.machine(p.north(), 3);
        ItemStack quartz = new ItemStack(Items.QUARTZ);
        IItemHandler io = Ports.at(w, p.east(), EnumFacing.UP);
        assertTrue(io.insertItem(0, quartz, false).isEmpty());
        w.advance(39);
        assertEquals(MachineAudio.GRIND, MachineAudio.active(w.getBlockState(p.east())));
        assertEquals(39, crusher.progress);
        assertTrue(io.getStackInSlot(1).isEmpty());
        w.advance(1);
        assertEquals(PowerGrid.units(1680), battery.power().energy);
        assertEquals(PowerGrid.units(960), crusher.power().capacity);
        ItemStack silica = io.extractItem(1, 1, false);
        assertEquals(Journal.item("silica_dust"), silica.getItem());
        assertTrue(ItemStack.areItemsEqual(silica, steam(MachineKind.CRUSHER, quartz.copy())));
        assertTrue(MachineParts.result(MachineKind.FURNACE, silica).isEmpty());
        furnace.inventory.insertItem(0, silica, false);
        w.advance(60);
        assertNull(MachineAudio.active(w.getBlockState(p.east())));
        ItemStack raw = furnace.inventory.extractItem(1, 1, false);
        assertEquals(Journal.item("raw_silicon"), raw.getItem());
        ItemStack clean = steam(MachineKind.WASHER, raw);
        assertEquals(Journal.item("purified_silicon"), clean.getItem());
        furnace.inventory.insertItem(0, clean, false);
        w.advance(60);
        ItemStack ingot = furnace.inventory.extractItem(1, 1, false);
        assertEquals(Journal.item("silicon_ingot"), ingot.getItem());
        ItemStack wafers = steam(MachineKind.ROLLER, ingot);
        assertEquals(Journal.item("silicon_wafer"), wafers.getItem());
        assertEquals(4, wafers.getCount());
        ItemStack dies = steam(MachineKind.CUTTER, wafers);
        assertEquals(Journal.item("primitive_silicon_die"), dies.getItem());
        assertEquals(4, dies.getCount());
        assertEquals(PowerGrid.units(720), battery.power().energy);
    }

    @Test
    public void crushCompatibility() {
        ElectricTile tile = w.machine(p, 4);
        for (String id : MachineKind.CRUSHER.recipes.keySet()) {
            ItemStack input = new ItemStack(Journal.item(id));
            assertFalse(tile.process(input).isEmpty());
            assertTrue(
                    ItemStack.areItemStacksEqual(
                            MachineParts.result(MachineKind.CRUSHER, input), tile.process(input)));
        }
    }

    Electronics.Bench bench() {
        Electronics.Bench b = new Electronics.Bench();
        b.setPos(p);
        b.setWorld(w);
        return b;
    }

    @Test
    public void everyRecipeNeedsManualCompletion() {
        w.put(p, Electronics.BENCH);
        assertNull(Ports.at(w, p, EnumFacing.UP));
        assertTrue(Electronics.recipes.length >= 27);
        FactoryWorld.discoveries(w).flags = -1;
        for (int r = 0; r < Electronics.recipes.length; r++) {
            Electronics.Bench b = bench();
            b.selected = r;
            Electronics.Recipe recipe = b.recipe();
            assertFalse(b.action(2));
            assertFalse(recipe.product().hasTagCompound());
            for (int i = 0; i < recipe.inputs.size(); i++) {
                assertFalse(recipe.part(i).isEmpty());
                assertTrue(b.inv.insertItem(i, recipe.part(i).copy(), false).isEmpty());
            }
            for (int k = 1; k < recipe.clicks; k++) assertTrue(b.action(2));
            assertTrue(b.inv.getStackInSlot(8).isEmpty());
            Electronics.Bench restored = bench();
            restored.readFromNBT(b.writeToNBT(new NBTTagCompound()));
            assertEquals(recipe.clicks - 1, restored.progress);
            assertTrue(restored.action(2));
            assertFalse(restored.action(2));
            for (int i = 0; i < 8; i++) assertTrue(restored.inv.getStackInSlot(i).isEmpty());
            ItemStack out = restored.inv.getStackInSlot(8);
            assertFalse(out.isEmpty());
            assertEquals(recipe.product().getItem(), out.getItem());
            assertEquals(recipe.count, out.getCount());
            if (out.getItem() instanceof Hardware) {
                Hardware.Kind kind = ((Hardware) out.getItem()).kind;
                if (kind == Hardware.Kind.CPU || kind == Hardware.Kind.GPU)
                    assertEquals(8, recipe.inputs.size());
                else assertTrue(recipe.inputs.size() <= 8);
                assertEquals(1, out.getMaxStackSize());
                assertNotNull(out.getSubCompound(Hardware.KEY));
                NBTTagCompound saved = restored.writeToNBT(new NBTTagCompound());
                b.readFromNBT(saved);
                ItemStack moved = b.inv.extractItem(8, 1, false);
                assertTrue(ItemStack.areItemStacksEqual(out, moved));
                assertFalse(recipe.product().hasTagCompound());
                ItemStackHandler slots = new ItemStackHandler(2);
                slots.insertItem(0, moved, false);
                assertEquals(1, slots.insertItem(0, moved.copy(), false).getCount());
            }
        }
    }

    @Test
    public void hardwarePersists() {
        Random rng = new Random(42);
        for (String id : new String[] {"p4_100", "p4_200", "p4_400"}) {
            Hardware h = (Hardware) Journal.item(id);
            Set<Integer> clocks = new HashSet<>();
            for (int i = 0; i < 40; i++) {
                ItemStack chip = new ItemStack(h);
                h.characterize(chip, rng);
                NBTTagCompound t = chip.getSubCompound(Hardware.KEY);
                assertEquals(1, t.getInteger("Version"));
                assertEquals(4, t.getInteger("Architecture"));
                assertEquals(h.model, t.getString("Model"));
                int clock = t.getInteger("ClockKHz"),
                        quality = t.getInteger("Quality"),
                        watts = t.getInteger("Watts");
                assertTrue(
                        quality >= 60
                                && quality <= 100
                                && clock >= h.speed * 4 / 5
                                && clock <= h.speed * 6 / 5
                                && watts >= h.minW
                                && watts <= h.maxW);
                if (quality > 95) assertTrue(clock > h.speed);
                if (quality < 65) assertTrue(clock < h.speed);
                clocks.add(clock);
                ItemStack copy = new ItemStack(chip.writeToNBT(new NBTTagCompound()));
                h.characterize(copy, rng);
                assertTrue(ItemStack.areItemStacksEqual(chip, copy));
            }
            assertTrue(clocks.size() > 5);
        }
    }

    @Test
    public void operatingSounds() {
        for (Block b : DustToStars.MACHINES) {
            assertNull(MachineAudio.active(b.getDefaultState()));
            assertNotNull(
                    MachineAudio.active(b.getDefaultState().withProperty(SteamMachine.LIT, true)));
        }
        for (Block b : new Block[] {DustToStars.WORKS[0], DustToStars.WORKS[1], Factory.IMPROVED}) {
            assertNull(MachineAudio.active(b.getDefaultState()));
            assertNotNull(MachineAudio.active(b.getDefaultState().withProperty(Kiln.LIT, true)));
        }
        w.put(p, Factory.PUMP);
        w.put(p.down(), Blocks.WATER);
        w.put(p.east(), DustToStars.PIPE);
        w.put(p.east(2), DustToStars.BOILER);
        w.step(10);
        assertEquals(MachineAudio.PUMP, MachineAudio.active(w.getBlockState(p)));
        w.put(p.down(), Blocks.AIR);
        w.step(10);
        assertNull(MachineAudio.active(w.getBlockState(p)));
        ElectricTile turbine = w.machine(p.north(), 0);
        turbine.steam = 100;
        w.advance(1);
        assertEquals(MachineAudio.TURBINE, MachineAudio.active(w.getBlockState(p.north())));
        w.advance(21);
        assertNull(MachineAudio.active(w.getBlockState(p.north())));
    }

    @Test
    public void noPreviewRollsAndNoOutputOverwrite() {
        Electronics.Bench b = bench();
        b.selected = 8;
        w.put(p, Electronics.BENCH);
        for (int i = 0; i < 8; i++) b.inv.setStackInSlot(i, b.recipe().part(i).copy());
        assertTrue(b.action(2));
        b.inv.extractItem(0, 1, false);
        assertFalse(b.action(2));
        assertEquals(0, b.progress);
        b.inv.setStackInSlot(0, b.recipe().part(0).copy());
        b.inv.setStackInSlot(8, new ItemStack(Items.COAL));
        assertFalse(b.action(2));
        assertEquals(Items.COAL, b.inv.getStackInSlot(8).getItem());
        for (int i = 8; i < 11; i++) {
            ItemStack preview = Electronics.recipes[i].product();
            List<String> tip = new ArrayList<>();
            preview.getItem()
                    .addInformation(
                            preview,
                            w,
                            tip,
                            net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL);
            assertFalse(preview.hasTagCompound());
            assertFalse(tip.isEmpty());
            ((Hardware) preview.getItem()).characterize(preview, new Random(2));
            ItemStack before = preview.copy();
            tip.clear();
            preview.getItem()
                    .addInformation(
                            preview,
                            w,
                            tip,
                            net.minecraft.client.util.ITooltipFlag.TooltipFlags.NORMAL);
            assertTrue(tip.stream().anyMatch(s -> s.contains("kHz/W")));
            assertTrue(ItemStack.areItemStacksEqual(before, preview));
        }
    }

    @Test
    public void ventCooldown() {
        assertTrue(FactoryWorld.vent(w, p));
        assertFalse(FactoryWorld.vent(w, p.east()));
        w.advance(8);
        assertTrue(FactoryWorld.vent(w, p));
    }
}
