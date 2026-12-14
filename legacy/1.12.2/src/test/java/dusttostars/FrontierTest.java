package dusttostars;

import static dusttostars.Fabrication.*;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.*;

import org.junit.*;

import java.util.*;

public class FrontierTest {
    @BeforeClass
    public static void setup() throws Exception {
        ElectricalTest.setup();
    }

    final RefinementTest rig = new RefinementTest();
    final ElectricalTest.Circuit w = rig.w;
    final BlockPos p = rig.p;

    @Before
    public void all() {
        rig.unlock();
    }

    ItemStack stack(String id, int count) {
        return new ItemStack(Journal.item(id), count);
    }

    Plant powered(String id, int x) {
        BlockPos at = p.east(x);
        Plant t = rig.plant(at, id);
        rig.cable(at.north());
        rig.place(at.north(2), "industrial_energy_storage").power().energy = 3000000;
        assertTrue(t.structure());
        return t;
    }

    void put(Plant t, int slot, ItemStack s) {
        assertTrue(t.fabPorts.insertItem(slot, s, false).isEmpty());
    }

    @Test
    public void waferLine() {
        Plant photo = powered(PHOTO, 0), ion = powered(ION, 6), dice = powered(DICE, 11);
        photo.selected = 3;
        put(photo, 0, stack("silicon_wafer", 1));
        put(photo, 1, stack("print_p16_400", 1));
        put(photo, 2, stack("photoresist_chemical", 1));
        FactoryWorld.discoveries(w).flags = ~Research.index.get("word").bit;
        w.advance(25);
        assertEquals(0, photo.progress);
        rig.unlock();
        w.advance(130);
        assertEquals(1, photo.slots.getStackInSlot(1).getCount());
        ItemStack printed = photo.fabPorts.extractItem(8, 1, false);
        assertNotNull(printed.getTagCompound());
        put(ion, 0, printed.copy());
        put(ion, 1, stack("sulfuric_acid", 1));
        put(ion, 2, stack("minecraft:redstone", 1));
        w.advance(130);
        ItemStack wafer = ion.fabPorts.extractItem(8, 1, false);
        assertEquals(printed.getTagCompound(), wafer.getTagCompound());
        put(dice, 0, wafer);
        put(dice, 1, stack("chip_casing", 3));
        w.advance(120);
        assertEquals(0, dice.progress);
        put(dice, 1, stack("chip_casing", 1));
        w.advance(60);
        NBTTagCompound save = dice.writeToNBT(new NBTTagCompound());
        w.advance(80);
        assertTrue(dice.slots.getStackInSlot(1).isEmpty());
        NBTTagCompound result = dice.slots.serializeNBT();
        dice.readFromNBT(save);
        dice.onLoad();
        w.advance(80);
        assertEquals(result, dice.slots.serializeNBT());
        for (int i = 5; i <= 8; i++) {
            ItemStack chip = dice.fabPorts.extractItem(i, 1, false);
            assertSame(Journal.item("p16_400"), chip.getItem());
            assertEquals(4, chip.getSubCompound(Hardware.KEY).getInteger("Density"));
        }
    }

    @Test
    public void dram() {
        Plant dice = powered(DICE, 0);
        ItemStack wafer = stack("functional_m16_131072", 1);
        NBTTagCompound n = new NBTTagCompound();
        n.setLong("Lot", 9);
        n.setInteger("Density", 4);
        n.setString("DieModel", "m16_131072");
        wafer.setTagCompound(n);
        put(dice, 0, wafer);
        put(dice, 1, stack("chip_casing", 4));
        w.advance(110);
        ItemStack dies = dice.fabPorts.extractItem(8, 4, false);
        assertEquals(4, dies.getCount());
        assertSame(Journal.item("die_m16_131072"), dies.getItem());
        Plant assembler = powered("electronics_assembler", 4);
        while (!assembler.recipe().output.equals("m16_131072") && assembler.selected < 100)
            assembler.selected++;
        assertTrue(assembler.ports.insertItem(0, dies, false).isEmpty());
        for (int i = 1; i < 3; i++)
            assertTrue(
                    assembler
                            .ports
                            .insertItem(i, assembler.recipe().part(i).copy(), false)
                            .isEmpty());
        w.advance(120);
        assertEquals(
                131072,
                assembler.slots.getStackInSlot(8).getSubCompound(Hardware.KEY).getInteger("Bytes"));
    }

    @Test
    public void yields() {
        ComputerTile c = (ComputerTile) w.machine(p, 5);
        QuarryTest.word(rig.rig, c);
        for (int d = 1; d <= 4; d++) {
            int good = 0;
            for (int j = 0; j < 100; j++) {
                final int trial = j;
                Random rng =
                        new Random(j) {
                            int rolls;

                            @Override
                            public int nextInt(int bound) {
                                return rolls++ == 0
                                        ? trial
                                        : rolls == 2
                                                ? trial % 2 * (bound - 1)
                                                : super.nextInt(bound);
                            }
                        };
                ItemStack chip = processor(stack("g16_300", 1), d, rng);
                NBTTagCompound n = chip.getSubCompound(Hardware.KEY);
                assertEquals(trial % 2 == 0 ? LO[d - 1] : HI[d - 1], n.getInteger("Quality"));
                boolean ok = !n.getBoolean("Defective");
                assertEquals(ok, ((Hardware) chip.getItem()).valid(n));
                assertEquals(
                        ok,
                        c.parts.isItemValid(
                                2, new ItemStack(chip.writeToNBT(new NBTTagCompound()))));
                if (ok) good++;
            }
            assertEquals(CHANCE[d - 1], good);
        }
    }

    @Test
    public void sharedTankAndGas() {
        Plant gas = powered(GAS, 0);
        Plant tank = rig.plant(p.west(4), TANK);
        rig.pipe(p.west());
        rig.pipe(p.west().north());
        rig.pipe(p.west(3).north());
        rig.pipe(p.west(4).north());
        rig.pipe(p.west(2).north());
        assertTrue(tank.structure());
        assertEquals(
                1000,
                new Petroleum.Tank(gas).fill(new FluidStack(FluidRegistry.WATER, 1000), true));
        w.advance(599);
        assertEquals(599, gas.progress);
        w.advance(2);
        assertEquals(2000, tank.amount(7));
        assertEquals(1000, tank.amount(8));
        assertEquals(0, gas.water);
        Petroleum.Tank io = new Petroleum.Tank(tank);
        assertEquals(1021000, io.fill(new FluidStack(Petroleum.fluids[1], 2000000), true));
        assertEquals(0, io.fill(new FluidStack(Petroleum.fluids[2], 1), true));
        tank.readFromNBT(tank.writeToNBT(new NBTTagCompound()));
        assertEquals(600, io.drain(new FluidStack(Petroleum.fluids[8], 600), true).amount);
        assertEquals(600, tank.remaining(0));
    }

    @Test
    public void cable() {
        Block cable = Block.getBlockFromItem(Journal.item("advanced_industrial_cable"));
        assertEquals(12000, ((PowerGrid.Cable) cable).watts());
        w.put(p.east(), cable);
        w.put(p.east(2), cable);
        for (BlockPos at : new BlockPos[] {p.east(3), p.east(2).north(), p.east(2).south()})
            rig.place(at, "industrial_energy_storage").power().energy = 50000;
        PowerGrid.Port load = new PowerGrid.Port(1, PowerGrid.Role.LOAD, 12000, 14000);
        PowerGrid grid = FactoryWorld.grid(w);
        assertFalse(grid.supply(w, p, load, 12001));
        assertTrue(grid.supply(w, p, load, 12000));
        w.now++;
        rig.cable(p.east());
        assertFalse(grid.supply(w, p, load, 4801));
        assertTrue(grid.supply(w, p, load, 4800));
    }

    @Test
    public void outage() {
        QuarryTest fixture = new QuarryTest();
        Quarry.Tile q = fixture.place(Quarry.Spec.S1);
        ElectricalTest.Circuit world = fixture.w;
        world.put(
                Quarry.Spec.S1.target(fixture.p, net.minecraft.util.EnumFacing.SOUTH, 0),
                Blocks.STONE);
        world.advance(8);
        assertEquals(8, q.progress);
        world.put(fixture.p.up(3), Blocks.AIR);
        world.advance(25);
        assertEquals(8, q.progress);
        world.wire(fixture.p.up(3));
        world.advance(35);
        assertTrue(q.cursor > 0);
    }

    @Test
    public void architectureCannotBeSummed() {
        Research.Job job = Research.index.get("quarry");
        DataBus.Pool pool = new DataBus.Pool();
        pool.online = 20;
        pool.cpu = pool.gpu = pool.bytes = pool.free = 10000000;
        pool.bits = 8;
        long[] data = {5000, 5000, 5000};
        assertEquals(Research.State.ARCH, job.check(pool, job.parents, data, null));
        pool.bits = 16;
        assertEquals(Research.State.RUN, job.check(pool, job.parents, data, null));
        for (Electronics.Recipe recipe : Electronics.recipes)
            assertFalse(recipe.output.matches("[pgm]16_.*"));
        for (Electronics.Recipe recipe : Plant.machines.get("electronics_assembler"))
            assertFalse(recipe.output.matches("[pg]16_.*"));
    }

    @Test
    public void newDriveSizes() {
        assertEquals(262144, ((HardDisk) Journal.item("fh_06")).capacity);
        assertEquals(1048576, ((HardDisk) Journal.item("fh_07")).capacity);
        for (int i = 1; i <= 4; i++) {
            for (String prefix : new String[] {"p16_", "g16_"}) {
                Hardware h = (Hardware) Journal.item(prefix + i + "00");
                assertEquals(16, h.bits);
                assertEquals(i * 8000, h.speed);
            }
        }
    }
}
