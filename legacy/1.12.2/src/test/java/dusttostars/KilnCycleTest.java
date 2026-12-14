package dusttostars;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;
import static dusttostars.KilnCycle.State.*;

public class KilnCycleTest {
    @Test public void exactCycleLengths() {
        for (boolean steel : new boolean[]{false,true}) {
            KilnCycle cycle = new KilnCycle();
            for (int i = 1; i < (steel ? 600 : 300); i++)
                assertEquals(WORKING, cycle.tick(steel, true, true, steel, true));
            assertEquals(DONE, cycle.tick(steel, true, true, steel, true));
            assertEquals(0, cycle.progress);
        }
    }

    @Test public void holdsProgressUntilReady() {
        KilnCycle c = new KilnCycle();
        c.progress = 599;
        assertEquals(INCOMPLETE, c.tick(true,false,true,true,true));
        assertEquals(INPUT, c.tick(true,true,false,true,true));
        assertEquals(FUEL, c.tick(true,true,true,false,true));
        assertEquals(FULL, c.tick(true,true,true,true,false));
        assertEquals(599,c.progress);
        assertEquals(DONE, c.tick(true,true,true,true,true));
    }

    @Test public void requiresEmptyCoreAndAllWallsInEveryOrientation() {
        BlockPos center = new BlockPos(2,64,2);
        for (EnumFacing f : new EnumFacing[]{EnumFacing.NORTH,EnumFacing.SOUTH,EnumFacing.EAST,EnumFacing.WEST}) {
            BlockPos controller = center.offset(f);
            int[] walls = {0};
            assertTrue(KilnCycle.formed(controller,f,center::equals,p -> { walls[0]++; return true; }));
            assertEquals(25,walls[0]);
            assertFalse(KilnCycle.formed(controller,f,p -> false,p -> true));
            assertFalse(KilnCycle.formed(controller,f,center::equals,p -> !p.equals(center.up())));
        }
    }

    @Test public void crusherSuppliesBothFireclayPowders() {
        assertEquals("crushed_stone",MachineKind.CRUSHER.recipes.get("minecraft:cobblestone").name);
        assertEquals("coal_dust",MachineKind.CRUSHER.recipes.get("minecraft:coal").name);
    }
}
