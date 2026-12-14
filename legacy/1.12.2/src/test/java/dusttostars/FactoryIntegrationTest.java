package dusttostars;

import net.minecraft.block.*;
import net.minecraft.block.state.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.*;
import net.minecraftforge.items.*;

import java.util.*;

/** Runs real Forge tiles against an in-memory world without rendering, disk or chunk generation. */
public class FactoryIntegrationTest {
    private final BlockPos p = new BlockPos(0, 64, 0);

    static class TestWorld extends World {
        final Map<BlockPos, IBlockState> states = new HashMap<>();
        final Map<BlockPos, TileEntity> tiles = new LinkedHashMap<>();
        long now;

        @Override
        public long getSeed() {
            return 0L;
        }

        TestWorld() {
            super(
                    new SaveHandlerMP(),
                    new WorldInfo(
                            new WorldSettings(
                                    0, GameType.SURVIVAL, false, false, WorldType.DEFAULT),
                            "test"),
                    new WorldProviderSurface(),
                    new Profiler(),
                    false);
        }

        protected IChunkProvider createChunkProvider() {
            return null;
        }

        protected boolean isChunkLoaded(int x, int z, boolean b) {
            return true;
        }

        public long getTotalWorldTime() {
            return now;
        }

        public TileEntity getTileEntity(BlockPos p) {
            return tiles.get(p);
        }

        public IBlockState getBlockState(BlockPos p) {
            return states.getOrDefault(p, Blocks.AIR.getDefaultState());
        }

        public boolean setBlockState(BlockPos p, IBlockState s, int flags) {
            IBlockState old = getBlockState(p);
            states.put(p, s);
            if (old.getBlock() != s.getBlock()) {
                tiles.remove(p);
                if (s.getBlock().hasTileEntity(s)) {
                    TileEntity t = s.getBlock().createTileEntity(this, s);
                    t.setWorld(this);
                    t.setPos(p);
                    tiles.put(p, t);
                    if (t instanceof FactoryBlock.Drive) t.onLoad();
                }
            }
            notifyBlockUpdate(p, old, s, flags);
            return true;
        }

        void put(BlockPos p, Block b) {
            setBlockState(p, b.getDefaultState(), 3);
        }

        void step(int ticks) {
            for (int i = 0; i < ticks; i++) {
                now++;
                FactoryWorld.pulse(this);
                for (TileEntity t : tiles.values())
                    if (t instanceof ITickable) ((ITickable) t).update();
            }
        }

        public void markChunkDirty(BlockPos p, TileEntity t) {}
    }

    @org.junit.BeforeClass
    @SuppressWarnings("unchecked")
    public static void bootstrap() throws Exception {
        if (!Factory.blocks.isEmpty()) return;
        // Forge normally injects this field during mod loading. No mod loader runs in JUnit.
        Bootstrap.register();
        CapabilityItemHandler.register();
        java.lang.reflect.Field caps =
                net.minecraftforge.common.capabilities.CapabilityManager.class.getDeclaredField(
                        "providers");
        caps.setAccessible(true);
        CapabilityItemHandler.ITEM_HANDLER_CAPABILITY =
                (net.minecraftforge.common.capabilities.Capability)
                        ((Map)
                                        caps.get(
                                                net.minecraftforge.common.capabilities
                                                        .CapabilityManager.INSTANCE))
                                .get(IItemHandler.class.getName().intern());
        DustToStars.blocks(
                new RegistryEvent.Register<Block>(
                        new ResourceLocation("blocks"), ForgeRegistries.BLOCKS));
        DustToStars.items(
                new RegistryEvent.Register<Item>(
                        new ResourceLocation("items"), ForgeRegistries.ITEMS));
        PrimitiveSteamBoiler.registerSteam();
        Factory.tiles();
        GameRegistry.registerTileEntity(
                SteamMachine.MachineTile.class, new ResourceLocation("dusttostars:steam_machine"));
        GameRegistry.registerTileEntity(
                Kiln.KilnTile.class, new ResourceLocation("dusttostars:kiln"));
    }

    @org.junit.Test
    public void filteredLineAndConveyors() {
        TestWorld w = new TestWorld();
        w.put(p, Factory.CRATE);

        w.setBlockState(
                p.east(),
                Factory.FILTER.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        w.put(p.east(2), Factory.ITEM_PIPE);
        w.put(p.east(3), DustToStars.MACHINES[0]);
        SteamMachine.MachineTile press = (SteamMachine.MachineTile) w.getTileEntity(p.east(3));
        press.cycle.steam = 2000;
        FactoryBlock.Crate crate = (FactoryBlock.Crate) w.getTileEntity(p);
        crate.setInventorySlotContents(0, new ItemStack(Items.IRON_INGOT, 10));
        crate.setInventorySlotContents(1, new ItemStack(Items.GOLD_INGOT, 20));
        ((FactoryBlock.Drive) w.getTileEntity(p.east())).sample = new ItemStack(Items.IRON_INGOT);
        w.step(450);
        assert crate.getStackInSlot(1).getCount() == 20;
        FactoryBlock.Crate copy = new FactoryBlock.Crate();
        copy.readFromNBT(crate.writeToNBT(new NBTTagCompound()));
        assert copy.getStackInSlot(1).getCount() == 20;

        assert press.inventory.getStackInSlot(1).getCount() == 10;
        w.setBlockState(
                p.east(4),
                Factory.BELT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        w.setBlockState(
                p.east(5),
                Factory.BELT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        w.put(p.east(6), Factory.CRATE);
        w.step(100);
        assert ((FactoryBlock.Crate) w.getTileEntity(p.east(6))).getStackInSlot(0).getCount() == 10;
    }

    @org.junit.Test
    public void hatchesAndSteel() {
        TestWorld kilnWorld = new TestWorld();
        for (BlockPos q : BlockPos.getAllInBox(p.add(-1, -1, -1), p.add(1, 1, 1)))
            if (!q.equals(p)) kilnWorld.put(q, Factory.REINFORCED);
        kilnWorld.put(p.north(), Factory.IMPROVED);
        kilnWorld.setBlockState(
                p.east(2),
                Factory.INPUT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        kilnWorld.setBlockState(
                p.west(2),
                Factory.OUTPUT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.WEST),
                3);
        IItemHandler input = Ports.at(kilnWorld, p.east(2), EnumFacing.EAST);
        assert input != null;
        assert ItemHandlerHelper.insertItem(input, new ItemStack(Items.IRON_INGOT, 4), false)
                .isEmpty();
        assert ItemHandlerHelper.insertItem(input, new ItemStack(DustToStars.COKE, 4), false)
                .isEmpty();
        kilnWorld.step(599);
        IItemHandler out = Ports.at(kilnWorld, p.west(2), EnumFacing.WEST);
        assert out.extractItem(2, 64, true).isEmpty();
        kilnWorld.step(1);
        assert out.extractItem(2, 64, false).getCount() == 4;
    }

    @org.junit.Test
    public void pumpAndValve() {
        TestWorld water = new TestWorld();
        water.put(p, Factory.PUMP);
        water.put(p.down(), Blocks.WATER);
        water.put(p.east(), Factory.VALVE);
        water.put(p.east(2), DustToStars.PIPE);
        water.put(p.east(3), DustToStars.BOILER);
        PrimitiveSteamBoiler.BoilerTile boiler =
                (PrimitiveSteamBoiler.BoilerTile) water.getTileEntity(p.east(3));
        water.step(20);
        assert boiler.cycle.water == 500;
        water.setBlockState(
                p.east(),
                Factory.VALVE.getDefaultState().withProperty(FactoryBlock.OPEN, false),
                3);
        water.step(20);
        assert boiler.cycle.water == 500;
    }

    @org.junit.Test
    public void processingAndMigration() {
        TestWorld process = new TestWorld();
        for (MachineKind k : MachineKind.values()) {
            process.put(p.east(k.ordinal()), DustToStars.MACHINES[k.ordinal()]);
            SteamMachine.MachineTile machine =
                    (SteamMachine.MachineTile) process.getTileEntity(p.east(k.ordinal()));
            machine.cycle.steam = 2000;
            machine.water = 250;
            switch (k) {
                case MIXER:
                    machine.inventory.setStackInSlot(0, new ItemStack(DustToStars.DUSTS[0], 3));
                    machine.inventory.setStackInSlot(2, new ItemStack(DustToStars.DUSTS[1]));
                    break;
                case COMPRESSOR:
                    machine.inventory.setStackInSlot(0, new ItemStack(DustToStars.PLATES[0], 4));
                    break;
                case WASHER:
                case FURNACE:
                    machine.inventory.setStackInSlot(0, new ItemStack(Blocks.IRON_ORE));
                    break;
                default:
                    break;
            }
        }
        process.step(100);
        for (MachineKind kind : MachineKind.values()) {
            SteamMachine.MachineTile machine =
                    (SteamMachine.MachineTile) process.getTileEntity(p.east(kind.ordinal()));
            ItemStack outStack = machine.inventory.getStackInSlot(1);
            switch (kind) {
                case MIXER:
                    assert outStack.getCount() == 4 && outStack.getItem() == DustToStars.DUSTS[2];
                    break;
                case COMPRESSOR:
                    assert outStack.getItem()
                            .getRegistryName()
                            .getPath()
                            .equals("dense_iron_plate");
                    break;
                case WASHER:
                    assert machine.water == 0 && outStack.getCount() == 3;
                    break;
                case FURNACE:
                    assert outStack.getItem() == Items.IRON_INGOT;
                    break;
                default:
                    break;
            }
        }
        SteamMachine.MachineTile press = (SteamMachine.MachineTile) process.getTileEntity(p);
        NBTTagCompound oldSave = press.writeToNBT(new NBTTagCompound());
        oldSave.getCompoundTag("Items").setInteger("Size", 2);
        oldSave.setInteger("Steam", 723);
        oldSave.setInteger("Progress", 16);
        oldSave.setString("Input", "minecraft:iron_ingot");
        press.readFromNBT(oldSave);
        assert press.inventory.getSlots() == 3
                && press.cycle.steam == 723
                && press.cycle.progress == 16;
    }

    @org.junit.Test
    public void connectedFactoryStress() {
        org.junit.Assume.assumeTrue(
                "Opt in with DUST_STRESS=true", Boolean.parseBoolean(System.getenv("DUST_STRESS")));
        TestWorld large = new TestWorld();
        for (int x = 0; x < 1000; x++) large.put(p.east(x), DustToStars.PIPE);
        for (int i = 0; i < 100; i++) {
            BlockPos node = p.east(i * 10);
            large.put(node.up(), DustToStars.BOILER);
            PrimitiveSteamBoiler.BoilerTile b =
                    (PrimitiveSteamBoiler.BoilerTile) large.getTileEntity(node.up());
            b.cycle.heat = 100;
            b.cycle.water = 4000;
            b.inventory.setStackInSlot(0, new ItemStack(Items.COAL, 10));
            large.put(node.down(), DustToStars.MACHINES[0]);
            SteamMachine.MachineTile m =
                    (SteamMachine.MachineTile) large.getTileEntity(node.down());
            m.inventory.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64));
        }
        long[] times = new long[2400];
        for (int tick = 0; tick < times.length; tick++) {
            long start = System.nanoTime();
            large.step(1);
            times[tick] = System.nanoTime() - start;
        }
        int plates = 0;
        for (TileEntity t : large.tiles.values())
            if (t instanceof SteamMachine.MachineTile)
                plates += ((SteamMachine.MachineTile) t).inventory.getStackInSlot(1).getCount();
        System.out.println("plates=" + plates);
        long cold = Arrays.stream(times, 0, 40).sum();
        long[] steady = Arrays.copyOfRange(times, 40, times.length);
        Arrays.sort(steady);
        System.out.printf(
                "First 40 ticks %.2f ms total, warm mean %.3f ms/tick, p95 %.3f, max %.3f%n",
                cold / 1e6,
                Arrays.stream(steady).average().getAsDouble() / 1e6,
                steady[2242] / 1e6,
                steady[2359] / 1e6);
        assert plates > 5500;
    }

    @org.junit.Test
    public void receiverFiltersSplitTwoMaterials() {
        TestWorld world = new TestWorld();
        world.put(p, Factory.CRATE);
        FactoryBlock.Crate source = (FactoryBlock.Crate) world.getTileEntity(p);
        source.setInventorySlotContents(0, new ItemStack(Items.GOLD_INGOT, 7));
        source.setInventorySlotContents(1, new ItemStack(Items.IRON_INGOT, 5));
        world.setBlockState(
                p.east(),
                Factory.FILTER.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        BlockPos hub = p.east(2);
        world.put(hub, Factory.ITEM_PIPE);
        for (EnumFacing f : new EnumFacing[] {EnumFacing.NORTH, EnumFacing.SOUTH}) {
            world.put(hub.offset(f, 2), Factory.CRATE);
            world.setBlockState(
                    hub.offset(f),
                    Factory.FILTER
                            .getDefaultState()
                            .withProperty(FactoryBlock.FACE, f.getOpposite()),
                    3);
            FactoryBlock.Drive filter = (FactoryBlock.Drive) world.getTileEntity(hub.offset(f));
            filter.receiver = true;
            filter.sample =
                    new ItemStack(f == EnumFacing.NORTH ? Items.IRON_INGOT : Items.GOLD_INGOT);
        }
        world.step(120);
        assert source.isEmpty();
        assert ((FactoryBlock.Crate) world.getTileEntity(hub.north(2))).getStackInSlot(0).getCount()
                == 5;
        assert ((FactoryBlock.Crate) world.getTileEntity(hub.south(2))).getStackInSlot(0).getCount()
                == 7;
    }

    @org.junit.Test
    public void steamReserveUsesSurplusAndHoldsWhenDisconnected() {
        TestWorld world = new TestWorld();
        world.put(p, DustToStars.BOILER);
        world.put(p.east(), DustToStars.PIPE);
        world.put(p.east(2), DustToStars.MACHINES[0]);
        PrimitiveSteamBoiler.BoilerTile boiler =
                (PrimitiveSteamBoiler.BoilerTile) world.getTileEntity(p);
        boiler.steam.fillInternal(
                new net.minecraftforge.fluids.FluidStack(
                        net.minecraftforge.fluids.FluidRegistry.getFluid("steam"), 3000),
                true);
        world.step(200);
        SteamMachine.MachineTile machine =
                (SteamMachine.MachineTile) world.getTileEntity(p.east(2));
        assert machine.cycle.steam == 2000;
        assert boiler.steam.getFluidAmount() == 1000;
        world.put(p.east(), Blocks.AIR);
        machine.inventory.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 1));
        world.step(80);
        assert machine.cycle.steam == 1800;
        assert boiler.steam.getFluidAmount() == 1000;
    }

    @org.junit.Test
    public void automatedOreToWireLine() {
        MachineParts.init();
        TestWorld world = new TestWorld();
        world.put(p, Factory.CRATE);
        world.put(p.east(15), Factory.CRATE);
        for (int i = 0; i < 5; i++) {
            world.setBlockState(
                    p.east(i * 3 + 1),
                    Factory.FILTER
                            .getDefaultState()
                            .withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                    3);
            world.put(p.east(i * 3 + 2), Factory.ITEM_PIPE);
        }
        MachineKind[] line = {
            MachineKind.WASHER, MachineKind.FURNACE, MachineKind.ROLLER, MachineKind.CUTTER
        };
        for (int i = 0; i < 4; i++) {
            BlockPos machine = p.east((i + 1) * 3);
            world.put(machine, DustToStars.MACHINES[line[i].ordinal()]);
            BlockPos boiler = machine.south(2);
            world.put(boiler, DustToStars.BOILER);
            PrimitiveSteamBoiler.BoilerTile b =
                    (PrimitiveSteamBoiler.BoilerTile) world.getTileEntity(boiler);
            b.inventory.setStackInSlot(0, new ItemStack(Items.COAL, 4));
        }
        for (int i = 1; i <= 12; i++) world.put(p.east(i).south(), DustToStars.PIPE);
        world.put(p.south(), Factory.PUMP);
        world.put(p.south().down(), Blocks.WATER);
        ((FactoryBlock.Crate) world.getTileEntity(p))
                .setInventorySlotContents(0, new ItemStack(Blocks.IRON_ORE));
        world.step(2400);
        ItemStack wires = ((FactoryBlock.Crate) world.getTileEntity(p.east(15))).getStackInSlot(0);
        assert wires.getItem() == MachineParts.added.get("iron_wire") && wires.getCount() == 12
                : wires;
    }

    @org.junit.Test
    public void primitivePortsAndRules() {
        TestWorld w = new TestWorld();
        w.put(p, Factory.CRATE);
        w.put(p.east(4), Factory.CRATE);
        w.put(p.east(2), Factory.ITEM_PIPE);
        w.setBlockState(
                p.east(),
                Factory.EXTRACT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.EAST),
                3);
        w.setBlockState(
                p.east(3),
                Factory.INSERT.getDefaultState().withProperty(FactoryBlock.FACE, EnumFacing.WEST),
                3);
        FactoryBlock.Crate src = (FactoryBlock.Crate) w.getTileEntity(p);
        src.setInventorySlotContents(0, new ItemStack(Items.IRON_INGOT, 7));
        w.step(40);
        assert src.isEmpty();
        assert ((FactoryBlock.Crate) w.getTileEntity(p.east(4))).getStackInSlot(0).getCount() == 7;
        FactoryBlock.Drive f = new FactoryBlock.Drive();
        f.set(0, new ItemStack(Items.COAL));
        f.set(8, new ItemStack(Items.IRON_INGOT));
        assert f.accepts(new ItemStack(Items.IRON_INGOT));
        f.deny = true;
        FactoryBlock.Drive copy = new FactoryBlock.Drive();
        copy.readFromNBT(f.writeToNBT(new NBTTagCompound()));
        assert !copy.accepts(new ItemStack(Items.IRON_INGOT))
                && copy.accepts(new ItemStack(Items.GOLD_INGOT));
        for (Journal.Quest q : Journal.quests)
            assert Journal.item(q.target) != Items.AIR && Journal.item(q.reward) != Items.AIR
                    : q.target;
    }

    @org.junit.Test
    public void improvedSmelterPipeInputs() {
        for (int mode = 0; mode < 3; mode++) {
            TestWorld w = new TestWorld();
            for (BlockPos q : BlockPos.getAllInBox(p.add(-1, -1, -1), p.add(1, 1, 1)))
                if (!q.equals(p)) w.put(q, Factory.REINFORCED);
            w.put(p.north(), Factory.IMPROVED);
            EnumFacing f = mode == 0 ? EnumFacing.NORTH : EnumFacing.EAST;
            if (mode == 2)
                w.setBlockState(
                        p.east(2),
                        Factory.INPUT.getDefaultState().withProperty(FactoryBlock.FACE, f),
                        3);
            BlockPos end = p.offset(f, mode == 2 ? 3 : 2);
            w.setBlockState(
                    end, Factory.INSERT.getDefaultState().withProperty(FactoryBlock.FACE, f), 3);
            w.put(end.offset(f), Factory.ITEM_PIPE);
            w.setBlockState(
                    end.offset(f, 2),
                    Factory.EXTRACT
                            .getDefaultState()
                            .withProperty(FactoryBlock.FACE, f.getOpposite()),
                    3);
            BlockPos source = end.offset(f, 3);
            w.put(source, Factory.CRATE);
            FactoryBlock.Crate crate = (FactoryBlock.Crate) w.getTileEntity(source);
            crate.setInventorySlotContents(0, new ItemStack(Items.IRON_INGOT, 4));
            crate.setInventorySlotContents(1, new ItemStack(Blocks.DIRT, 8));
            crate.setInventorySlotContents(2, new ItemStack(DustToStars.COKE, 4));
            w.step(660);
            Kiln.KilnTile kiln = (Kiln.KilnTile) w.getTileEntity(p.north());
            assert kiln.inventory.getStackInSlot(2).getCount() == 4 : "no steel from route " + mode;
            assert crate.getStackInSlot(1).getCount() == 8;
            w.put(p.up(), Blocks.AIR);
            crate.setInventorySlotContents(0, new ItemStack(Items.IRON_INGOT, 4));
            w.step(50);
            assert crate.getStackInSlot(0).getCount() == 4;
        }
    }

    @org.junit.Test
    public void pipeFirstPlacementAndElbows() {
        for (EnumFacing side : EnumFacing.values()) {
            for (boolean bend : new boolean[] {false, true}) {
                TestWorld w = new TestWorld();
                EnumFacing source =
                        bend
                                ? (side.getAxis() == EnumFacing.Axis.Y
                                        ? EnumFacing.NORTH
                                        : EnumFacing.UP)
                                : side.getOpposite();
                BlockPos crate = p.offset(source), pipe = p.offset(side), dest = p.offset(side, 2);
                w.put(pipe, Factory.ITEM_PIPE);
                w.put(crate, Factory.CRATE);
                w.put(dest, Factory.CRATE);
                IBlockState placed =
                        Factory.EXTRACT.getStateForPlacement(
                                w,
                                p,
                                side.getOpposite(),
                                .5f,
                                .5f,
                                .5f,
                                0,
                                null,
                                EnumHand.MAIN_HAND);
                assert placed.getValue(FactoryBlock.FACE) == source.getOpposite();
                w.setBlockState(p, placed, 3);
                IBlockState actual = placed.getActualState(w, p);
                assert actual.getValue(FactoryBlock.Nozzle.links[side.getIndex()]) == bend;
                assert Factory.ITEM_PIPE
                        .getDefaultState()
                        .getBoundingBox(w, pipe)
                        .offset(pipe)
                        .intersects(new AxisAlignedBB(p).grow(.01));
                ((FactoryBlock.Crate) w.getTileEntity(crate))
                        .setInventorySlotContents(0, new ItemStack(Items.IRON_INGOT, 8));
                w.step(30);
                assert ((FactoryBlock.Crate) w.getTileEntity(dest)).getStackInSlot(0).getCount()
                                == 8
                        : side;
            }
        }
    }
}
