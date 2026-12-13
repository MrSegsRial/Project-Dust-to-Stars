package dusttostars;

import static org.junit.Assert.*;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

public class QuarryTest {
    @BeforeClass
    public static void init() throws Exception {
        ElectricalTest.setup();
    }

    final RefinementTest rig = new RefinementTest();
    final ElectricalTest.Circuit w = rig.w;
    final BlockPos p = new BlockPos(4, 80, 5);
    ElectricTile battery;

    Quarry.Tile place(Quarry.Spec spec) {
        rig.unlock();
        w.put(p.west(), Block.getBlockFromItem(Journal.item("industrial_cable")));
        battery = rig.place(p.west(2), "industrial_energy_storage");
        battery.power().energy = 1000000;
        return (Quarry.Tile)
                rig.place(p, "star_quarry_" + spec.name().toLowerCase(java.util.Locale.ROOT));
    }

    @Test
    public void boundaries() {
        for (Quarry.Spec s : Quarry.Spec.values()) {
            assertEquals(s.width * s.width * 64, s.limit(p));
            assertEquals(16, s.target(p, EnumFacing.SOUTH, s.limit(p) - 1).getY());
            BlockPos low = p.down(73);
            assertEquals(0, s.target(low, EnumFacing.WEST, s.limit(low) - 1).getY());
            for (EnumFacing f : EnumFacing.HORIZONTALS) {
                java.util.Set<BlockPos> seen = new java.util.HashSet<>();
                for (int i = 0; i < s.width * s.width; i++) assertTrue(seen.add(s.target(p, f, i)));
            }
        }
    }

    @Test
    public void lastLayer() {
        Quarry.Spec s = Quarry.Spec.O1;
        Quarry.Tile t = place(s);
        t.cursor = s.limit(p) - 1;
        BlockPos last = s.target(p, EnumFacing.SOUTH, t.cursor);
        w.put(last, Blocks.STONE);
        w.put(last.down(), Blocks.STONE);
        w.advance(79);
        assertEquals(79, t.progress);
        w.advance(3);
        assertEquals(Blocks.AIR, w.getBlockState(last).getBlock());
        assertEquals(Blocks.STONE, w.getBlockState(last.down()).getBlock());
        assertEquals(1000000 - 80 * 2400, battery.power().energy);
        assertEquals(1, t.extraction.extractItem(0, 64, false).getCount());
    }

    @Test
    public void savePauseResume() {
        Quarry.Spec s = Quarry.Spec.S1;
        Quarry.Tile t = place(s);
        BlockPos first = s.target(p, EnumFacing.SOUTH, 0);
        w.put(first, Blocks.STONE);
        w.border = true;
        w.advance(22);
        assertEquals(0, t.cursor);
        w.border = false;
        battery.power().energy = 0;
        w.advance(22);
        assertEquals(0, t.progress);
        battery.power().energy = 48000;
        w.advance(35);
        assertEquals(10, t.progress);
        NBTTagCompound saved = t.writeToNBT(new NBTTagCompound());
        t.onChunkUnload();
        w.put(p, Blocks.AIR);
        t = place(s);
        t.readFromNBT(saved);
        t.onLoad();
        assertEquals(10, t.progress);
        for (int i = 0; i < 20; i++) t.output.setStackInSlot(i, new ItemStack(Blocks.DIRT, 64));
        w.advance(22);
        assertEquals(10, t.progress);
        assertEquals(64, t.extraction.extractItem(1, 64, false).getCount());
        w.advance(10);
        assertEquals(1, t.cursor);
        assertEquals(Blocks.AIR, w.getBlockState(first).getBlock());
        assertEquals(1, t.output.getStackInSlot(1).getCount());
        assertFalse(t.extraction.insertItem(1, new ItemStack(Blocks.STONE), false).isEmpty());
        w.advance(1);
        assertEquals(33, t.cursor);
    }
}
