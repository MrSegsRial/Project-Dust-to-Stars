package dusttostars;

import static org.junit.Assert.*;

import com.google.gson.*;

import net.minecraft.block.*;
import net.minecraft.client.renderer.block.statemap.DefaultStateMapper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

import java.io.*;
import java.util.*;

public class DigitalTest {
    @BeforeClass
    public static void bootstrap() throws Exception {
        FactoryIntegrationTest.bootstrap();
    }

    Random random = new Random(390);
    List<ItemStack> drops = new ArrayList<>();
    ElectricalTest.Circuit w =
            new ElectricalTest.Circuit() {
                @Override
                public BlockPos getSpawnPoint() {
                    return new BlockPos(0, 64, 0);
                }

                @Override
                public void removeTileEntity(BlockPos pos) {
                    net.minecraft.tileentity.TileEntity t = tiles.remove(pos);
                    if (t != null) t.invalidate();
                }

                @Override
                public boolean spawnEntity(Entity e) {
                    if (e instanceof EntityItem) drops.add(((EntityItem) e).getItem().copy());
                    return true;
                }
            };
    BlockPos p = new BlockPos(11, 64, 8);

    ItemStack item(String id) {
        Item i = Journal.item(id);
        assertNotSame(Items.AIR, i);
        ItemStack s = new ItemStack(i);
        if (i instanceof Hardware) ((Hardware) i).characterize(s, random);
        return s;
    }

    ComputerTile install(BlockPos at, int index) {
        ComputerTile c = (ComputerTile) w.machine(at, index);
        assertEquals(ComputerTile.Status.BOARD, c.status());
        assertTrue(c.parts.insertItem(0, item("primitive_motherboard"), false).isEmpty());
        assertEquals(ComputerTile.Status.PROCESSOR, c.status());
        c.parts.insertItem(1, item("p4_100"), false);
        assertEquals(ComputerTile.Status.RAM, c.status());
        c.parts.insertItem(3, item("m4_32"), false);
        assertEquals(ComputerTile.Status.PSU, c.status());
        c.parts.insertItem(7, item("primitive_power_supply"), false);
        assertEquals(ComputerTile.Status.OFF, c.status());
        return c;
    }

    @Test
    public void variantsMatchMinecraft() throws Exception {
        for (Block b : Factory.blocks)
            if (b instanceof Electrical) {
                String path =
                        "/assets/dusttostars/blockstates/"
                                + b.getRegistryName().getPath()
                                + ".json";
                JsonObject map =
                        new JsonParser()
                                .parse(
                                        new InputStreamReader(
                                                getClass().getResourceAsStream(path), "UTF-8"))
                                .getAsJsonObject()
                                .getAsJsonObject("variants");
                assertEquals(
                        b instanceof Electrical.Battery || b instanceof Heavy ? 16 : 8, map.size());
                new DefaultStateMapper()
                        .putStateModelLocations(b)
                        .forEach(
                                (s, model) -> {
                                    assertTrue(model.toString(), map.has(model.getVariant()));
                                    String name =
                                            map.getAsJsonObject(model.getVariant())
                                                    .get("model")
                                                    .getAsString()
                                                    .split(":")[1];
                                    assertNotNull(
                                            getClass()
                                                    .getResource(
                                                            "/assets/dusttostars/models/block/"
                                                                    + name
                                                                    + ".json"));
                                    assertEquals(s, b.getStateFromMeta(b.getMetaFromState(s)));
                                });
            }
    }

    @Test
    public void casingAndCableRecipes() throws Exception {
        for (String name :
                new String[] {
                    "computer_casing",
                    "server_casing",
                    "primitive_computer",
                    "primitive_server",
                    "primitive_data_cable"
                }) {
            String path = "/assets/dusttostars/recipes/" + name + ".json";
            try (Reader input =
                    new InputStreamReader(getClass().getResourceAsStream(path), "UTF-8")) {
                net.minecraft.item.crafting.ShapedRecipes recipe =
                        net.minecraft.item.crafting.ShapedRecipes.deserialize(
                                new JsonParser().parse(input).getAsJsonObject());
                assertSame(Journal.item(name), recipe.getRecipeOutput().getItem());
                assertEquals(
                        name.equals("primitive_data_cable") ? 8 : 1,
                        recipe.getRecipeOutput().getCount());
                assertNotSame(Items.AIR, recipe.getRecipeOutput().getItem());
                for (net.minecraft.item.crafting.Ingredient ing : recipe.getIngredients())
                    if (ing != net.minecraft.item.crafting.Ingredient.EMPTY)
                        assertFalse(ing.getMatchingStacks()[0].isEmpty());
            }
        }
    }

    @Test
    public void ratingsAndBoard() {
        for (String id : Hardware.PARTS)
            if (Journal.item(id) instanceof Hardware) {
                Hardware h = (Hardware) Journal.item(id);
                for (int i = 0; i < 18; i++) {
                    ItemStack s = item(id);
                    assertTrue(h.valid(s.getSubCompound("Hardware")));
                    ItemStack restored = new ItemStack(s.writeToNBT(new NBTTagCompound()));
                    h.characterize(restored, random);
                    assertTrue(ItemStack.areItemStacksEqual(s, restored));
                }
            }
        ComputerTile c = install(p, 6);
        assertFalse(c.parts.insertItem(5, item("m4_128"), false).isEmpty());
        assertTrue(c.parts.extractItem(0, 1, false).isEmpty());
        assertFalse(c.parts.insertItem(2, item("m4_32"), false).isEmpty());
        c.parts.insertItem(2, item("g4_100"), false);
        c.parts.insertItem(4, item("m4_128"), false);
        ItemStack cpu = c.parts.getStackInSlot(1), gpu = c.parts.getStackInSlot(2);
        cpu.getSubCompound("Hardware").setInteger("ClockKHz", 116);
        NBTTagCompound board = c.parts.getStackInSlot(0).getSubCompound("Hardware");
        board.setInteger("CpuPct", 80);
        board.setInteger("GpuPct", 90);
        board.setInteger("Penalty", 12);
        ItemStack original = cpu.copy();
        c.parts.insertItem(8, item("heatsink"), false);
        assertEquals(9280, c.stats().cpu);
        assertEquals(160, c.stats().bytes);
        assertEquals(gpu.getSubCompound("Hardware").getInteger("KFLOPS") * 90, c.stats().gpu);
        assertEquals(
                c.parts.getStackInSlot(3).getSubCompound("Hardware").getInteger("Latency") * 112,
                c.stats().latency);
        ComputerTile saved = new ComputerTile();
        saved.setWorld(w);
        saved.setPos(p);
        saved.readFromNBT(c.writeToNBT(new NBTTagCompound()));
        assertEquals(9280, saved.stats().cpu);
        assertTrue(ItemStack.areItemStacksEqual(original, saved.parts.extractItem(1, 1, false)));
        assertTrue(ItemStack.areItemStacksEqual(original, cpu));
        Electrical.server.breakBlock(w, p, w.getBlockState(p));
        assertEquals(7, drops.size());
        assertTrue(drops.stream().anyMatch(d -> ItemStack.areItemStacksEqual(d, original)));
    }

    @Test
    public void powerLossAndLimits() {
        ComputerTile c = install(p, 6);
        w.wire(p.west());
        ElectricTile bat = w.machine(p.west(2), 2);
        long cost = c.stats().watts;
        bat.power().energy = cost - 1;
        w.advance(1);
        assertFalse(c.online);
        assertEquals(cost - 1, bat.power().energy);
        bat.power().energy = cost * 2;
        w.advance(2);
        assertTrue(c.online);
        assertEquals(0, bat.power().energy);
        w.advance(1);
        assertFalse(c.online);
        bat.power().energy = 10000;
        c.parts.setStackInSlot(0, item("improved_primitive_motherboard"));
        for (int i = 3; i < 7; i++) c.parts.setStackInSlot(i, item("m4_128"));
        c.parts.setStackInSlot(1, item("p4_400"));
        c.parts.setStackInSlot(2, item("g4_500"));
        c.parts.setStackInSlot(8, item("cooling_fan"));
        for (int i = 1; i <= 6; i++) {
            ItemStack s = c.parts.getStackInSlot(i);
            s.getSubCompound("Hardware").setInteger("Watts", ((Hardware) s.getItem()).maxW);
        }
        assertEquals(512, c.stats().bytes);
        assertEquals(ComputerTile.Status.RATING, c.status());
        w.advance(1);
        assertEquals(10000, bat.power().energy);
        c.parts.setStackInSlot(7, item("improved_primitive_power_supply"));
        w.advance(1);
        assertTrue(c.online);
        assertEquals(10000 - c.stats().watts, bat.power().energy);
        long full = c.stats().cpu;
        assertFalse(c.stats().throttled);
        c.parts.extractItem(8, 1, false);
        assertEquals(full * 4 / 5, c.stats().cpu);
        assertTrue(c.stats().throttled);
        c.parts.setStackInSlot(1, new ItemStack(Journal.item("p4_400")));
        w.advance(1);
        assertEquals(ComputerTile.Status.BAD, c.status());
    }

    @Test
    public void networkLoopsAndReconnect() {
        ComputerTile screen = install(p, 5),
                server = install(p.east(2), 6),
                server2 = install(p.east(4), 6),
                other = install(p.east(6), 5);
        for (int i = 0; i < 7; i++) {
            w.wire(p.east(i).down());
            w.put(p.east(i).up(), Electrical.dataCable);
        }
        w.put(p.up().east().north(), Electrical.dataCable);
        w.put(p.up().east(2).north(), Electrical.dataCable);
        w.put(p.up().east(3).north(), Electrical.dataCable);
        ElectricTile bat = w.machine(p.down(2), 2);
        bat.power().energy = PowerGrid.units(1000);
        w.advance(1);
        DataBus bus = FactoryWorld.bus(w);
        DataBus.Pool totals = bus.totals(w, p);
        assertTrue(screen.online && other.online);
        assertEquals(2, totals.connected);
        assertEquals(2, totals.online);
        assertEquals(server.stats().cpu + server2.stats().cpu, totals.cpu);
        assertEquals(64, totals.bytes);
        assertSame(totals, bus.totals(w, other.getPos()));
        server.parts.insertItem(2, item("g4_100"), false);
        w.advance(1);
        assertEquals(server.stats().gpu, bus.totals(w, p).gpu);
        w.put(p.east(3).down(), Blocks.AIR);
        w.advance(1);
        assertEquals(1, bus.totals(w, p).online);
        w.wire(p.east(3).down());
        w.advance(1);
        assertEquals(2, bus.totals(w, p).online);
        w.put(p.up().east(3), Blocks.AIR);
        assertEquals(1, bus.totals(w, p).connected);
        w.put(p.up().east(3), Electrical.dataCable);
        assertEquals(2, bus.totals(w, p).online);
        w.border = true;
        bus.chunk(net.minecraft.util.math.ChunkPos.asLong(1, 0));
        assertEquals(2, bus.totals(w, p).connected);
        w.border = false;
        bus.chunk(net.minecraft.util.math.ChunkPos.asLong(1, 0));
        assertSame(bus.totals(w, p), bus.totals(w, other.getPos()));
    }

    @Test
    public void boundaryServer() {
        install(p, 5);
        install(p.east(6), 6);
        for (int i = 1; i < 6; i++) w.put(p.east(i), Electrical.dataCable);
        DataBus bus = FactoryWorld.bus(w);
        assertEquals(1, bus.totals(w, p).connected);
        w.border = true;
        Electrical.dataCable.getActualState(w.getBlockState(p.east(4)), w, p.east(4));
        bus.chunk(net.minecraft.util.math.ChunkPos.asLong(1, 0));
        assertEquals(0, bus.totals(w, p).connected);
        w.border = false;
        bus.chunk(net.minecraft.util.math.ChunkPos.asLong(1, 0));
        assertEquals(1, bus.totals(w, p).connected);
    }

    @Test
    public void selectionAndTransfer() {
        assertEquals(3, Electronics.search("G4-", r -> r.output.replace('_', '-')).size());
        assertEquals(2, Electronics.search("Motherboard", r -> r.output).size());
        w.put(p, Electronics.BENCH);
        Electronics.Bench b = (Electronics.Bench) w.getTileEntity(p);
        int index = Electronics.search("g4 500", r -> r.output).get(0);
        Electronics.Recipe r = Electronics.recipes[index];
        List<ItemStack> inv = new ArrayList<>();
        for (int i = 0; i < 7; i++) inv.add(r.part(i).copy());
        assertFalse(BenchMenu.transfer(b, inv, index, true));
        assertEquals(0, b.selected);
        inv.add(r.part(7).copy());
        assertTrue(BenchMenu.transfer(b, inv, index, false));
        assertFalse(b.ready());
        assertTrue(BenchMenu.transfer(b, inv, index, true));
        assertTrue(b.ready());
        assertTrue(inv.stream().allMatch(ItemStack::isEmpty));
        assertTrue(b.inv.getStackInSlot(8).isEmpty());
        assertEquals(0, b.progress);
    }

    @Test
    public void optionalClasspath() throws Exception {
        if (Boolean.getBoolean("dust.noJei")) {
            try {
                Class.forName("mezz.jei.api.IModPlugin");
                fail();
            } catch (ClassNotFoundException good) {
            }
        }
        assertNotNull(Electrical.server);
        assertNotNull(Electronics.BENCH);
    }
}
