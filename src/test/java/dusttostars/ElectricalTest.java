package dusttostars;

import static dusttostars.PowerGrid.*;

import static org.junit.Assert.*;

import net.minecraft.block.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraftforge.items.*;

import org.junit.*;

public class ElectricalTest {
    @BeforeClass
    public static void setup() throws Exception {
        if (Factory.blocks.isEmpty()) FactoryIntegrationTest.bootstrap();
    }

    static class Circuit extends FactoryIntegrationTest.TestWorld {
        boolean border;
        int lookups;

        @Override
        protected boolean isChunkLoaded(int x, int z, boolean b) {
            return !border || x == 0;
        }

        @Override
        public net.minecraft.block.state.IBlockState getBlockState(BlockPos p) {
            if (border && p.getX() >= 16) fail("read unloaded chunk");
            lookups++;
            return super.getBlockState(p);
        }

        ElectricTile machine(BlockPos p, int index) {
            put(
                    p,
                    Factory.blocks.stream()
                            .filter(
                                    b ->
                                            b.getRegistryName()
                                                    .getPath()
                                                    .equals(Electrical.names[index]))
                            .findFirst()
                            .get());
            ElectricTile t = (ElectricTile) getTileEntity(p);
            t.onLoad();
            return t;
        }

        void wire(BlockPos p) {
            put(
                    p,
                    Factory.blocks.stream()
                            .filter(b -> b instanceof Electrical.Line)
                            .findFirst()
                            .get());
        }

        void advance(int count) {
            while (count-- > 0) {
                now++;
                FactoryWorld.grid(this).tick(this);
            }
        }
    }

    final Circuit w = new Circuit();
    final BlockPos p = new BlockPos(14, 64, 4);

    @Test
    public void steamToIngotAndSurplus() {
        ElectricTile generator = w.machine(p, 0),
                furnace = w.machine(p.east(2), 3),
                storage = w.machine(p.east().north(), 2);
        w.wire(p.east());
        w.put(p.west(), DustToStars.PIPE);
        w.put(p.west(2), DustToStars.BOILER);
        PrimitiveSteamBoiler.BoilerTile boiler =
                (PrimitiveSteamBoiler.BoilerTile) w.getTileEntity(p.west(2));
        boiler.steam.fillInternal(
                new net.minecraftforge.fluids.FluidStack(
                        net.minecraftforge.fluids.FluidRegistry.getFluid("steam"), 300),
                true);
        IItemHandler handler = Ports.at(w, p.east(2), EnumFacing.UP);
        assertTrue(
                ItemHandlerHelper.insertItem(handler, new ItemStack(Blocks.IRON_ORE), false)
                        .isEmpty());
        w.now = Math.floorMod(-p.hashCode(), 20) - 1;
        w.advance(59);
        assertEquals(59, furnace.progress);
        assertTrue(handler.getStackInSlot(1).isEmpty());
        w.advance(1);
        assertEquals(Items.IRON_INGOT, handler.extractItem(1, 1, false).getItem());
        assertEquals(units(120), storage.power().energy);
        assertEquals(0, generator.steam);
        assertEquals(0, boiler.steam.getFluidAmount());
        assertEquals(0, generator.power().energy);
    }

    @Test
    public void disconnectedLoadAndBlockedOutput() {
        ElectricTile bat = w.machine(p, 2), f = w.machine(p.east(2), 3);
        bat.power().energy = units(60000);
        w.wire(p.east());
        f.inventory.setStackInSlot(0, new ItemStack(Blocks.IRON_ORE));
        f.inventory.setStackInSlot(1, new ItemStack(Items.GOLD_INGOT));
        w.advance(10);
        assertEquals(units(60000), bat.power().energy);
        f.inventory.extractItem(1, 1, false);
        w.advance(20);
        w.put(p.east(), Blocks.AIR);
        w.advance(20);
        assertEquals(20, f.progress);
        NBTTagCompound tag = bat.writeToNBT(new NBTTagCompound());
        ElectricTile copy = new ElectricTile();
        copy.setWorld(w);
        copy.setPos(p);
        copy.readFromNBT(tag);
        assertEquals(units(59840), copy.power().energy);
        NBTTagCompound job = f.writeToNBT(new NBTTagCompound());
        f.readFromNBT(job);
        w.wire(p.east());
        w.advance(40);
        assertEquals(Items.IRON_INGOT, f.inventory.getStackInSlot(1).getItem());
        assertEquals(units(59520), bat.power().energy);
    }

    @Test
    public void sharedWireLimitAndCache() {
        ElectricTile a = w.machine(p, 2), b = w.machine(p.east().north(), 2);
        w.wire(p.east());
        a.power().energy = b.power().energy = units(500);
        PowerGrid g = FactoryWorld.grid(w);
        Port load = new Port(Electrical.TIER, Role.LOAD, 1000, 1000);
        BlockPos q = p.east(2);
        assertEquals(400, g.exchange(w, q, load, Role.STORAGE, 1000));
        assertEquals(
                0,
                g.exchange(
                        w,
                        p.east().south(),
                        new Port(Electrical.TIER, Role.LOAD, 1000, 1000),
                        Role.STORAGE,
                        1000));
        int n = w.lookups;
        w.now++;
        assertEquals(400, g.exchange(w, q, load, Role.STORAGE, 1000));
        assertEquals(n, w.lookups);
        assertEquals(units(1000), load.energy + a.power().energy + b.power().energy);
    }

    @Test
    public void borderDisconnectAndReturn() {
        ElectricTile battery = w.machine(p.east(2), 2);
        battery.power().energy = units(500);
        w.wire(p.east());
        PowerGrid g = FactoryWorld.grid(w);
        Port load = new Port(Electrical.TIER, Role.LOAD, 1000, 37);
        assertEquals(37, g.exchange(w, p, load, Role.STORAGE, 37));
        w.border = true;
        g.chunk(ChunkPos.asLong(1, 0));
        w.now++;
        assertEquals(0, g.exchange(w, p, load, Role.STORAGE, 37));
        w.border = false;
        g.chunk(ChunkPos.asLong(1, 0));
        w.now++;
        assertEquals(37, g.exchange(w, p, load, Role.STORAGE, 37));
    }

    @Test
    public void longAndFractionalRates() {
        assertEquals(20000000000000L, units(1000000000000L));
        ElectricTile battery = w.machine(p, 2);
        battery.power().energy = units(500);
        w.wire(p.east());
        Port load = new Port(Electrical.TIER, Role.LOAD, 1000, 37);
        for (int i = 0; i < 20; i++) {
            w.now++;
            FactoryWorld.grid(w).exchange(w, p.east(2), load, Role.STORAGE, 200);
        }
        assertEquals(units(37), load.energy);
        assertEquals(units(463), battery.power().energy);
    }

    @Test
    public void idleTurbineResumesWithoutWastingSteam() {
        ElectricTile source = w.machine(p, 0);
        source.steam = 2000;
        w.advance(250);
        assertEquals(units(2000), source.power().energy);
        assertEquals(1000, source.steam);
        w.wire(p.east());
        ElectricTile oven = w.machine(p.east(2), 3);
        oven.inventory.setStackInSlot(0, new ItemStack(Blocks.IRON_ORE));
        w.advance(60);
        assertEquals(Items.IRON_INGOT, oven.inventory.getStackInSlot(1).getItem());
        assertEquals(
                units(4000 - 480),
                source.power().energy + oven.power().energy + units(2L * source.steam));
    }

    @Test
    public void storageIsPassiveAndTierIsolated() {
        ElectricTile bat = w.machine(p, 2);
        bat.power().energy = units(500);
        w.wire(p.east());
        ElectricTile other = w.machine(p.east(2), 2);
        w.advance(30);
        assertEquals(0, other.power().energy);
        Port future = new Port(Electrical.TIER + 1, Role.LOAD, 1000, 1000);
        assertEquals(0, FactoryWorld.grid(w).exchange(w, p.east(2), future, Role.STORAGE, 1000));
    }

    @Test
    public void smeltingInputSwapAndSave() {
        ElectricTile bat = w.machine(p, 2);
        bat.power().energy = units(2000);
        w.wire(p.east());
        ElectricTile f = w.machine(p.east(2), 3);
        f.inventory.setStackInSlot(0, new ItemStack(Blocks.IRON_ORE));
        w.advance(30);
        f.inventory.setStackInSlot(0, new ItemStack(Blocks.GOLD_ORE));
        w.advance(1);
        assertEquals(1, f.progress);
        w.advance(59);
        assertEquals(Items.GOLD_INGOT, f.inventory.getStackInSlot(1).getItem());
    }

    @Test
    public void automaticItemLine() {
        ElectricTile battery = w.machine(p.west(2), 2);
        battery.power().energy = units(1000);
        w.wire(p.west());
        w.machine(p, 3);
        w.put(p.north(3), Factory.CRATE);
        w.put(p.south(3), Factory.CRATE);
        for (int i : new int[] {-2, 1}) {
            w.setBlockState(
                    p.south(i),
                    Factory.EXTRACT
                            .getDefaultState()
                            .withProperty(FactoryBlock.FACE, EnumFacing.SOUTH),
                    3);
            w.put(p.south(i + 1), Factory.ITEM_PIPE);
        }
        FactoryBlock.Crate src = (FactoryBlock.Crate) w.getTileEntity(p.north(3));
        src.setInventorySlotContents(0, new ItemStack(Blocks.IRON_ORE, 2));
        for (int i = 0; i < 175; i++) {
            w.step(1);
            FactoryWorld.grid(w).tick(w);
        }
        ItemStack result = ((FactoryBlock.Crate) w.getTileEntity(p.south(3))).getStackInSlot(0);
        assertEquals(Items.IRON_INGOT, result.getItem());
        assertEquals(2, result.getCount());
        assertEquals(units(40), battery.power().energy);
    }
}
