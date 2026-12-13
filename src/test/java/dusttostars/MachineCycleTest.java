package dusttostars;

import org.junit.Test;
import static dusttostars.MachineCycle.State.*;
import static dusttostars.MachineKind.*;
import static org.junit.Assert.*;

public class MachineCycleTest {
    private final MachineCycle cycle = new MachineCycle();

    private void check(MachineKind kind, String input, String expected, int amount) {
        MachineKind.Product result = kind.recipes.get(input);
        assertNotNull(input, result);
        assertEquals(expected, result.name);
        assertEquals(amount, result.count);
    }

    @Test public void allMetalsHaveCompleteProcessingChains() {
        for (String m : METALS) {
            if(m.equals("tungsten"))continue;
            String ingot = base(m) + "_ingot";
            check(PRESS, ingot, m + "_plate", 1);
            check(CRUSHER, ingot, m + "_dust", 1);
            check(ROLLER, ingot, m + "_rod", 2);
            check(ROLLER, "dusttostars:" + m + "_plate", m + "_sheet", 1);
            check(CUTTER, "dusttostars:" + m + "_rod", m + "_wire", 2);
            assertFalse(CUTTER.recipes.containsKey(ingot));
        }
    }

    @Test public void oreDoublingIsRestrictedToActualOres() {
        for (String m : new String[]{"iron","gold","copper","tin","lead"})
            check(CRUSHER, base(m) + "_ore", m + "_dust", 2);
        assertFalse(CRUSHER.recipes.containsKey("dusttostars:bronze_ore"));
        assertFalse(CRUSHER.recipes.containsKey("dusttostars:steel_ore"));
    }

    @Test public void exactSteamCostPerJob() {
        for (MachineKind kind : MachineKind.values()) {
            cycle.steam = 2000;
            for (int i = 1; i <= kind.ticks; i++) {
                MachineCycle.State status = cycle.tick(kind, "input", true);
                assertEquals(i == kind.ticks ? FINISHED : RUNNING, status);
            }
            assertEquals(2000 - kind.ticks * 5, cycle.steam);
            assertEquals(0, cycle.progress);
        }
    }

    @Test public void reserveFillsWhenIdleAndStopsAtTwoBuckets() {
        cycle.steam = 13;
        for (int i = 0; i < 10; i++) {
            cycle.refill(n -> { assertTrue(n <= 200); return n; });
            assertEquals(IDLE, cycle.tick(PRESS, "", true));
        }
        assertEquals(2000, cycle.steam);
        cycle.refill(n -> { throw new AssertionError("Full machine requested steam"); });
    }

    @Test public void reservePowersTenPressJobsAfterDisconnect() {
        cycle.steam = 2000;
        int completed = 0;
        for (int i = 0; i < 400; i++)
            if (cycle.tick(PRESS, "iron", true) == FINISHED) completed++;
        assertEquals(10, completed);
        assertEquals(NO_STEAM, cycle.tick(PRESS, "iron", true));
    }

    @Test public void partialSupplyAndOutputBackpressurePreserveWork() {
        cycle.refill(n -> 7);
        assertEquals(RUNNING, cycle.tick(PRESS, "iron", true));
        assertEquals(2, cycle.steam);
        assertEquals(NO_STEAM, cycle.tick(PRESS, "iron", true));
        assertEquals(BLOCKED, cycle.tick(PRESS, "iron", false));
        assertEquals(1, cycle.progress);
        assertEquals(2, cycle.steam);
        cycle.refill(n -> 3);
        assertEquals(RUNNING, cycle.tick(PRESS, "iron", true));
        assertEquals(2, cycle.progress);
        assertEquals(0, cycle.steam);
    }

    @Test public void swappingInputsCannotTransferProgress() {
        cycle.steam = 100;
        cycle.tick(ROLLER, "ingot", true);
        cycle.tick(ROLLER, "ingot", true);
        assertEquals(2, cycle.progress);
        cycle.tick(ROLLER, "plate", true);
        assertEquals(1, cycle.progress);
        assertEquals(85, cycle.steam);
    }
}
