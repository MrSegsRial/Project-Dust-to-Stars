package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.block.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;

import org.junit.*;

public class HeavyTest {
    @BeforeClass
    public static void setup() throws Exception {
        ElectricalTest.setup();
    }

    DigitalTest rig = new DigitalTest();
    ElectricalTest.Circuit w = rig.w;
    BlockPos p = new BlockPos(7, 70, 7);

    @Before
    public void unlock() {
        FactoryWorld.discoveries(w).flags = -1;
    }

    Plant place(String name, EnumFacing f) {
        Heavy b = (Heavy) Block.getBlockFromItem(Journal.item(name));
        IBlockState state = b.getDefaultState().withProperty(BlockHorizontal.FACING, f);
        w.setBlockState(p, state, 3);
        Plant t = (Plant) w.getTileEntity(p);
        t.onLoad();
        b.onBlockPlacedBy(w, p, state, null, new ItemStack(b));
        return t;
    }

    void cycle(Plant t) {
        for (int n = 0; n < t.duration(); n++) {
            w.now++;
            t.power().energy = t.power().capacity;
            assertTrue(t.id() + " " + n, t.run(FactoryWorld.grid(w)));
        }
        assertEquals(0, t.progress);
    }

    @Test
    public void placementAndReaction() {
        for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
            Plant t = place("primitive_chemical_processor", f);
            assertTrue(t.structure());
            assertFalse(t.refining());
            assertEquals(2, t.choices());
            assertEquals(1, w.tiles.size());
            BlockPos side = p.offset(f.rotateY());
            assertTrue(w.getBlockState(side.up()).getBlock() instanceof Heavy.Cell);
            t.fluids[0] = 500;
            assertFalse(t.run(FactoryWorld.grid(w)));
            assertEquals(500, t.fluids[0]);
            for (int mode = 0; mode < 2; mode++) {
                t.selected = mode;
                t.fluids[2] = 200;
                FactoryWorld.discoveries(w).flags = ~Technology.required("plastic").bit;
                assertFalse(t.run(FactoryWorld.grid(w)));
                assertEquals(200, t.fluids[2]);
                FactoryWorld.discoveries(w).flags = -1;
                cycle(t);
                ItemStack out = t.slots.extractItem(8, 64, false);
                assertEquals(4, out.getCount());
                assertSame(t.recipe().item(), out.getItem());
            }
            Heavy h = (Heavy) t.getBlockType();
            h.release(w, p, w.getBlockState(p));
            assertSame(Blocks.AIR, w.getBlockState(side).getBlock());
            w.put(p, Blocks.AIR);
        }
    }

    @Test
    public void surfaceDrillingAndMigration() {
        BlockPos field = p.down(52);
        w.put(p.up(), Blocks.STONE);
        w.put(p, Block.getBlockFromItem(Journal.item("oil_extractor")));
        Plant old = (Plant) w.getTileEntity(p);
        NBTTagCompound n = old.writeToNBT(new NBTTagCompound());
        n.removeTag("Expanded");
        old.readFromNBT(n);
        assertTrue(old.structure());
        assertSame(Blocks.STONE, w.getBlockState(p.up()).getBlock());
        w.put(p.up(), Blocks.AIR);
        w.put(p, Blocks.AIR);
        Plant t = place("oil_extractor", EnumFacing.EAST);
        assertTrue(t.structure());
        IBlockState roof = w.getBlockState(p.up());
        assertEquals(
                .5, roof.getBoundingBox(w, p.up()).maxX - roof.getBoundingBox(w, p.up()).minX, 0);
        Reservoir.at(w).record(field, 1000);
        w.put(p.east().down(), Reservoir.seep);
        assertTrue(Reservoir.scan(w, p, true).contains("No oil"));
        w.put(field, Plant.deposit);
        w.put(field.east(), Plant.deposit);
        assertTrue(new Reservoir.Sensor().read(w, p).contains("Drill here"));
        assertEquals(field, t.tap());
        cycle(t);
        assertEquals(500, t.fluids[0]);
        assertTrue(Reservoir.access(w, field.east(), true));
        assertFalse(t.run(FactoryWorld.grid(w)));
        assertEquals(0, Reservoir.at(w).fields.get(Reservoir.key(field)).remaining);
        assertFalse(Reservoir.access(w, field, true));
        assertFalse(Reservoir.access(w, p.east().down(), true));
    }

    @Test
    public void blastFurnace() {
        for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
            Plant t = place("pebf_01", f);
            Heavy h = (Heavy) t.getBlockType();
            assertEquals(35, h.cells.size());
            assertFalse(t.structure());
            assertTrue(t.ports.insertItem(0, rig.item("tungsten_ore"), false).isEmpty());
            assertFalse(t.run(FactoryWorld.grid(w)));
            for (Heavy.Cell c : h.cells) w.put(c.at(p, f, 1), Factory.REINFORCED);
            assertTrue(t.structure());
            assertEquals(1, w.tiles.size());
            int before = w.lookups;
            for (int i = 0; i < 72000; i++) assertTrue(t.structure());
            assertEquals(before, w.lookups);
            FactoryWorld.discoveries(w).flags = ~Technology.required("pebf_01").bit;
            assertFalse(t.run(FactoryWorld.grid(w)));
            assertEquals(0, t.progress);
            FactoryWorld.discoveries(w).flags = -1;
            assertEquals(3200, t.power().limit);
            assertEquals(600, t.duration());
            cycle(t);
            assertTrue(t.slots.getStackInSlot(0).isEmpty());
            BlockPos hole = h.cells.get(10).at(p, f, 1);
            w.put(hole, Blocks.AIR);
            assertFalse(t.structure());
            for (Heavy.Cell c : h.cells) {
                BlockPos q = c.at(p, f, 1);
                assertSame(
                        q.equals(hole) ? Blocks.AIR : Factory.REINFORCED,
                        w.getBlockState(q).getBlock());
            }
            t.readFromNBT(t.writeToNBT(new NBTTagCompound()));
            ItemStack out = t.ports.extractItem(8, 64, false);
            assertEquals(1, out.getCount());
            assertSame(Journal.item("tungsten_ingot"), out.getItem());
            assertTrue(t.ports.extractItem(8, 64, false).isEmpty());
            w.put(p, Blocks.AIR);
        }
    }

    @Test
    public void unloadedHalfIsRepairedAfterReload() {
        p = new BlockPos(15, 65, 7);
        Plant t = place("pebf_01", EnumFacing.NORTH);
        Heavy h = (Heavy) t.getBlockType();
        for (Heavy.Cell c : h.cells) w.put(c.at(p, EnumFacing.NORTH, 1), Factory.REINFORCED);
        assertTrue(t.structure());
        w.border = true;
        FactoryWorld.boundary(FactoryWorld.get(w), new ChunkPos(1, 0), true);
        assertFalse(t.structure());
        h.release(w, p, w.getBlockState(p));
        Dismantling saved = new Dismantling("reload");
        saved.readFromNBT(Dismantling.get(w).writeToNBT(new NBTTagCompound()));
        w.border = false;
        w.put(p.east(), Blocks.STONE);
        saved.loaded(ChunkPos.asLong(1, 0));
        saved.drain(w);
        assertSame(Blocks.STONE, w.getBlockState(p.east()).getBlock());
        assertSame(Factory.REINFORCED, w.getBlockState(p.east().up()).getBlock());
    }

    @Test
    public void labelsAndCompatibility() {
        for (String key :
                new String[] {
                    "primitive_cable",
                    "industrial_cable",
                    "primitive_data_cable",
                    "item_filter",
                    "industrial_filter_pipe",
                    "item_pipe",
                    "industrial_item_pipe",
                    "insertion_pipe",
                    "industrial_insertion_pipe",
                    "extraction_pipe",
                    "industrial_extraction_pipe",
                    "steel_fluid_pipe",
                    "bronze_pipe",
                    "mechanical_conveyor"
                }) {
            Block b = Block.getBlockFromItem(Journal.item(key));
            assertNotSame(key, Blocks.AIR, b);
            String text = UnlockTooltip.transfer(key, b);
            assertNotNull(key, text);
            if (b instanceof PowerGrid.Cable)
                assertTrue(text.startsWith(((PowerGrid.Cable) b).watts() + " W"));
            if (key.contains("extraction") || key.contains("filter"))
                assertTrue(text.startsWith(key.startsWith("industrial") ? "32" : "16"));
        }
        for (String key :
                new String[] {"primitive_oil_processor", "industrial_ssd", "advanced_ssd"}) {
            Item item = Journal.item(key);
            assertNotSame(Items.AIR, item);
            assertNull(item.getCreativeTab());
        }
    }

    @Test
    public void secondaryStates() throws Exception {
        int count = 0;
        for (Block b : Factory.blocks)
            if (b instanceof Heavy)
                for (Heavy.Cell c : ((Heavy) b).cells) {
                    count++;
                    String file =
                            "/assets/dusttostars/blockstates/"
                                    + c.getRegistryName().getPath()
                                    + ".json";
                    com.google.gson.JsonObject variants =
                            new com.google.gson.JsonParser()
                                    .parse(
                                            new java.io.InputStreamReader(
                                                    getClass().getResourceAsStream(file), "UTF-8"))
                                    .getAsJsonObject()
                                    .getAsJsonObject("variants");
                    new net.minecraft.client.renderer.block.statemap.DefaultStateMapper()
                            .putStateModelLocations(c)
                            .forEach(
                                    (s, model) -> {
                                        assertTrue(
                                                model.toString(), variants.has(model.getVariant()));
                                        assertEquals(s, c.getStateFromMeta(c.getMetaFromState(s)));
                                        assertFalse(c.hasTileEntity(s));
                                    });
                }
        assertEquals(257, count);
    }

    @Test
    public void noShortcut() {
        for (String name : new String[] {"tungsten_ore", "tungsten_dust", "tungsten_ingot"}) {
            ItemStack s = rig.item(name);
            assertFalse(s.isEmpty());
            for (MachineKind k : MachineKind.values())
                assertTrue(MachineParts.result(k, s).isEmpty());
            assertTrue(FurnaceRecipes.instance().getSmeltingResult(s).isEmpty());
            assertTrue(w.machine(p, 3).process(s).isEmpty());
            assertEquals(-1, ManualAnvil.plate(s));
        }
        for (Electronics.Recipe r : Electronics.recipes) {
            assertFalse(r.output.endsWith("_ssd"));
            assertNotEquals("primitive_oil_processor", r.output);
            if (r.output.equals("pebf_01"))
                for (String key : r.inputs.keySet()) assertFalse(key.startsWith("tungsten"));
        }
        for (String key : Plant.machines.keySet())
            for (Electronics.Recipe r : Plant.machines.get(key)) {
                if (r.output.startsWith("tungsten_"))
                    assertEquals("tungsten", Technology.required(r.output).id);
                if (r.output.equals("tungsten_ingot")) assertEquals("pebf_01", key);
            }
    }

    @Test
    public void vesselsRotateAndRelease() {
        String[] names = {"oil_refinery", "chemical_mixer", "chemical_processor"};
        int[][] dims = {{2, 4, 2}, {3, 3, 3}, {3, 3, 2}};
        for (int i = 0; i < names.length; i++)
            for (EnumFacing f : EnumFacing.Plane.HORIZONTAL) {
                Plant t = place(names[i], f);
                assertTrue(t.structure());
                Heavy h = (Heavy) t.getBlockType();
                int[] d = dims[i];
                assertEquals(d[0] * d[1] * d[2] - 1, h.cells.size());
                for (Heavy.Cell c : h.cells) {
                    assertTrue(c.x < d[0] && c.y < d[1] && c.z < d[2]);
                    assertSame(c, w.getBlockState(c.at(p, f, 1)).getBlock());
                }
                assertEquals(1, w.tiles.size());
                h.release(w, p, w.getBlockState(p));
                for (Heavy.Cell c : h.cells)
                    assertSame(Blocks.AIR, w.getBlockState(c.at(p, f, 1)).getBlock());
                w.put(p, Blocks.AIR);
            }
    }
}
