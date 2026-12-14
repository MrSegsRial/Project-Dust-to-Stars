package dusttostars;

import static dusttostars.Petroleum.*;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.init.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fluids.*;

import org.junit.*;

public class RefinementTest {
    @BeforeClass
    public static void init() throws Exception {
        ElectricalTest.setup();
    }

    final DigitalTest rig = new DigitalTest();
    final ElectricalTest.Circuit w = rig.w;
    final BlockPos p = new BlockPos(5, 65, 5);

    @Before
    public void unlock() {
        FactoryWorld.discoveries(w).flags = -1;
    }

    ElectricTile place(BlockPos q, String id) {
        Block b = Block.getBlockFromItem(Journal.item(id));
        w.put(q, b);
        ElectricTile t = (ElectricTile) w.getTileEntity(q);
        t.onLoad();
        b.onBlockPlacedBy(w, q, w.getBlockState(q), null, new ItemStack(b));
        return t;
    }

    Plant plant(BlockPos q, String id) {
        return (Plant) place(q, id);
    }

    void pipe(BlockPos q) {
        w.put(q, Plant.pipe);
    }

    void cable(BlockPos q) {
        w.put(q, Block.getBlockFromItem(Journal.item("industrial_cable")));
    }

    @Test
    public void engines() {
        int offset = 0;
        for (Fuel f : fuels) {
            BlockPos q = p.east(offset);
            offset += 6;
            String id = f.accepts(A) ? A : B;
            Plant gen = plant(q, id);
            cable(q.east());
            ElectricTile battery = place(q.east(2), "industrial_energy_storage");
            Plant tank = plant(q.west(2), "industrial_fluid_tank");
            pipe(q.west());
            ElectricTile reserve = place(q.east().up(), "industrial_energy_storage");
            int wrong = id.equals(A) ? DIESEL : GAS;
            tank.accept(wrong,1000,true);
            w.advance(42);
            assertEquals(0, battery.power().energy);
            assertEquals(1000, tank.amount(wrong));
            tank.accept(f.channel,3000,true);
            int ticks = (int) (f.units(3000) / gen.power().limit);
            w.advance(ticks + 20);
            assertEquals(f.units(3000), battery.power().energy + reserve.power().energy);
            assertEquals(0, tank.amount(f.channel) + gen.fuelVolume());
            assertEquals(0, gen.credit);
            assertEquals(1000, tank.amount(wrong));
            assertEquals(0, gen.power().energy);
        }
    }

    @Test
    public void volumeAndCredit() {
        for (Fuel f : fuels) {
            String id = f.accepts(A) ? A : B;
            Plant t = plant(p.east(5 * f.ordinal()), id);
            t.intake[f.channel] = 1000;
            for (int n = 0; n < 20; n++) t.generate();
            if (f.channel == GAS) assertEquals(980, t.intake[GAS]);
            if (f.channel == DIESEL) assertEquals(988, t.intake[DIESEL]);
            t.readFromNBT(t.writeToNBT(new NBTTagCompound()));
            assertEquals(f.units(1000), t.power().energy + t.credit + f.units(t.intake[f.channel]));
        }
    }

    @Test
    public void legacy() {
        Plant t = plant(p, A);
        NBTTagCompound n = t.writeToNBT(new NBTTagCompound());
        n.setInteger("Held", 37);
        n.setInteger("Steam", 27);
        n.removeTag("BurnCredit");
        n.removeTag("LiquidInput");
        t.readFromNBT(n);
        w.advance(75);
        assertEquals(64 * 1200, t.power().energy);
        assertEquals(0, t.pending + t.steam);
        Plant tank = plant(p.east(4), "industrial_fluid_tank");
        NBTTagCompound old = tank.writeToNBT(new NBTTagCompound());
        old.setIntArray("OilChannels", new int[] {200, 4567, 1234});
        tank.readFromNBT(old);
        assertEquals(4567, tank.amount(GAS));
        Petroleum.Tank bridge = new Petroleum.Tank(tank);
        assertEquals(4567, bridge.drain(new FluidStack(fluids[GAS], 8000), false).amount);
        assertEquals(4567, tank.amount(GAS));
        assertEquals(1000, bridge.fill(new FluidStack(fluids[HOT], 1000), true));
        assertNotSame(fluids[CRUDE], fluids[HOT]);
        assertEquals(200, tank.amount(CRUDE));
    }

    @Test
    public void steamAndHeat() {
        Plant boiler = plant(p, BOILER);
        assertTrue(boiler.structure());
        assertEquals(11, ((Heavy) boiler.getBlockType()).cells.size());
        boiler.water = 240;
        boiler.slots.insertItem(0, new ItemStack(Items.COAL), false);
        w.advance(20);
        assertEquals(1200, boiler.vapor);
        assertEquals(120, boiler.water);
        assertEquals(1200, BronzePipe.take(w, p, 2000, 0));
        boiler.readFromNBT(boiler.writeToNBT(new NBTTagCompound()));
        assertTrue(boiler.structure());
        boiler.selected = 1;
        boiler.intake[CRUDE] = 1000;
        long before = boiler.credit;
        w.advance(139);
        assertEquals(0, boiler.fluids[HOT]);
        w.advance(1);
        assertEquals(1000, boiler.fluids[HOT]);
        assertEquals(0, boiler.intake[CRUDE]);
        assertEquals(PowerGrid.units(5600), before - boiler.credit);
        w.put(p.up(), Blocks.STONE);
        w.advance(1);
        assertFalse(boiler.structure());
        assertEquals(1000, boiler.fluids[HOT]);
    }

    @Test
    public void renewableWaterStops() {
        Plant pump = plant(p, PUMP);
        w.put(p.down(), Blocks.WATER);
        w.put(p.east(), DustToStars.PIPE);
        Plant boiler = plant(p.east(2), BOILER);
        pump.power().energy = pump.power().capacity;
        w.advance(20);
        assertEquals(4000, boiler.water);
        assertEquals(160 * 20, pump.power().capacity - pump.power().energy);
        boiler.water = Industry.WATER;
        long idle = pump.power().energy;
        w.advance(50);
        assertEquals(idle, pump.power().energy);
        boiler.water -= 100;
        w.advance(22);
        assertEquals(Industry.WATER, boiler.water);
        assertEquals(idle - 160, pump.power().energy);
    }

    @Test
    public void productionLine() {
        Plant tank = plant(p.north(), "industrial_fluid_tank");
        pipe(p);
        Plant heat = plant(p.west(2), TOWER), refinery = plant(p.east(), REFINERY);
        pipe(p.west(2).north());
        pipe(p.west().north());
        cable(p.west(3));
        cable(p.east().north());
        ElectricTile left = place(p.west(4), "industrial_energy_storage"),
                right = place(p.east().north(2), "industrial_energy_storage");
        left.power().energy = right.power().energy = PowerGrid.units(200000);
        tank.accept(CRUDE,3000,true);
        w.advance(500);
        assertEquals(0, tank.amount(CRUDE) + tank.amount(HOT));
        assertEquals(1200, tank.amount(GAS));
        assertEquals(1050, tank.amount(DIESEL));
        assertEquals(750, tank.amount(FEED));
        assertEquals(PowerGrid.units(10500), PowerGrid.units(200000) - left.power().energy);
        pipe(p.south());
        Plant chem = plant(p.south(2), "chemical_processor");
        chem.selected = 2;
        cable(p.south(2).west());
        ElectricTile south = place(p.south(2).west(2), "industrial_energy_storage");
        south.power().energy = PowerGrid.units(300000);
        chem.ports.insertItem(0, rig.item("fuel_catalyst"), false);
        chem.ports.insertItem(1, rig.item("plastic"), false);
        w.advance(40);
        ItemStack product = chem.ports.extractItem(8, 1, false);
        assertSame(Journal.item("aether_g"), product.getItem());
        for (int i = 1; i <= 4; i++) pipe(p.up(i));
        Plant mix = plant(p.up(5), MIXER);
        cable(p.up(5).west());
        ElectricTile top = place(p.up(5).west(2), "industrial_energy_storage");
        top.power().energy = PowerGrid.units(300000);
        w.advance(40);
        assertEquals(0, mix.progress);
        assertFalse(mix.ports.insertItem(0, rig.item("flux_d"), false).isEmpty());
        assertTrue(mix.ports.insertItem(0, product, false).isEmpty());
        w.advance(201);
        assertEquals(1000, tank.amount(PLUS));
        assertEquals(300, tank.amount(GAS));
        assertEquals(450, tank.amount(FEED));
        assertTrue(mix.slots.getStackInSlot(0).isEmpty());
        assertEquals(PowerGrid.units(6400), PowerGrid.units(300000) - top.power().energy);
    }

    @Test
    public void dieselRecipeAndInterruptions() {
        Plant mix = plant(p, MIXER);
        mix.selected = 1;
        mix.intake[DIESEL] = 900;
        mix.intake[FEED] = 100;
        mix.fluids[HEAVY] = 8000;
        mix.ports.insertItem(0, rig.item("flux_d"), false);
        mix.power().energy = mix.power().capacity;
        w.advance(40);
        assertEquals(mix.power().capacity, mix.power().energy);
        assertEquals(0, mix.progress);
        mix.fluids[HEAVY] = 0;
        FactoryWorld.discoveries(w).flags = ~Research.index.get("performance").bit;
        w.advance(30);
        assertEquals(0, mix.progress);
        FactoryWorld.discoveries(w).flags = -1;
        w.advance(150);
        assertEquals(100, mix.progress);
        mix.readFromNBT(mix.writeToNBT(new NBTTagCompound()));
        assertEquals(900, mix.intake[DIESEL]);
        cable(p.west());
        ElectricTile cell = place(p.west(2), "industrial_energy_storage");
        cell.power().energy = PowerGrid.units(200000);
        w.advance(420);
        assertEquals(1000, mix.fluids[HEAVY]);
        assertEquals(0, mix.intake[DIESEL] + mix.intake[FEED]);
        assertTrue(mix.slots.getStackInSlot(0).isEmpty());
        for (Industry.Batch b : Industry.mixes) {
            assertNotNull(b.ingredient);
            assertEquals(PowerGrid.units(6400), b.ticks * watts(MIXER));
        }
        mix.intake[DIESEL] = 900;
        mix.intake[FEED] = 100;
        long before = cell.power().energy;
        w.advance(220);
        assertEquals(before, cell.power().energy);
        assertEquals(1000, mix.fluids[HEAVY]);
    }

    @Test
    public void endToEndWithoutMenus() {
        BlockPos field = p.down(40);
        w.put(field, Plant.deposit);
        Reservoir.at(w).record(field, 3000);
        Plant well = plant(p, "oil_extractor");
        Plant heater = plant(p.east(3), TOWER), refinery = plant(p.east(6), REFINERY);
        Plant chem = plant(p.east(10), "chemical_processor");
        chem.selected = 2;
        Plant mix = plant(p.east(15), MIXER);
        Plant tank = plant(p.east(18), "industrial_fluid_tank");
        Plant gen = plant(p.east(21), A);
        gen.selected = 2;
        for (int i = 0; i <= 21; i++) pipe(p.east(i).north());
        for (int i : new int[] {0, 3, 6, 10, 15, 21}) {
            if (i == 6) {
                cable(p.east(i).down());
                place(p.east(i).down(2), "industrial_energy_storage").power().energy =
                        PowerGrid.units(200000);
                continue;
            }
            cable(p.east(i).west());
            ElectricTile b = place(p.east(i).west(2), "industrial_energy_storage");
            if (i != 21) b.power().energy = PowerGrid.units(200000);
        }
        w.setBlockState(
                p.east(10).down(),
                Factory.pull
                        .getDefaultState()
                        .withProperty(FactoryBlock.FACE, net.minecraft.util.EnumFacing.DOWN),
                3);
        for (int i = 10; i <= 15; i++) w.put(p.east(i).down(2), Factory.line);
        w.put(p.east(15).down(), Factory.line);
        chem.ports.insertItem(0, rig.item("fuel_catalyst"), false);
        chem.ports.insertItem(1, rig.item("plastic"), false);
        for (int i = 0; i < 2500; i++) {
            w.now++;
            FactoryWorld.pulse(w);
            FactoryWorld.grid(w).tick(w);
        }
        ElectricTile storage = (ElectricTile) w.getTileEntity(p.east(19));
        assertEquals(0, Reservoir.at(w).fields.get(Reservoir.key(field)).remaining);
        assertEquals(0, well.fluids[CRUDE] + heater.intake[CRUDE] + refinery.intake[HOT]);
        assertEquals(1, mix.slots.getStackInSlot(0).getCount());
        assertEquals(300, tank.amount(GAS) + mix.intake[GAS]);
        assertEquals(1050, tank.amount(DIESEL));
        assertEquals(450, tank.amount(FEED));
        assertEquals(PowerGrid.units(90000), storage.power().energy);
    }

    @Test
    public void tankAndBoilerAutomation() {
        Plant pump = plant(p, PUMP);
        w.put(p.down(), Blocks.WATER);
        w.put(p.east(), DustToStars.PIPE);
        Plant tank = plant(p.east(2), "industrial_fluid_tank");
        pump.power().energy = pump.power().capacity;
        w.advance(20);
        assertEquals(4000, tank.amount(-1));
        w.put(p.east(3), DustToStars.PIPE);
        Plant boiler = plant(p.east(4), BOILER);
        Petroleum.Tank port = new Petroleum.Tank(boiler);
        assertEquals(100, port.fill(new FluidStack(fluids[GAS], 100), true));
        w.advance(20);
        assertEquals(1200, boiler.vapor);
        assertEquals(0, boiler.fuelVolume());
        assertEquals(7880, boiler.water + tank.amount(-1));
        for (String id : new String[] {A, B}) {
            Plant g = plant(id.equals(A) ? p.west(3) : p.west(6), id);
            Petroleum.Tank input = new Petroleum.Tank(g);
            assertEquals(
                    0, input.fill(new FluidStack(fluids[id.equals(A) ? DIESEL : GAS], 8000), true));
            assertEquals(
                    g.capacity(),
                    input.fill(new FluidStack(fluids[id.equals(A) ? PLUS : HEAVY], 15000), true));
            assertEquals(
                    0, input.fill(new FluidStack(fluids[id.equals(A) ? GAS : DIESEL], 1), true));
            assertEquals(g.capacity(), g.fuelVolume());
        }
    }
}
