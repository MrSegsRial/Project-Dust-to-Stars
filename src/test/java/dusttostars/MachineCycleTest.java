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
        for (String m : new String[]{"iron","gold","copper","tin","lead","tungsten"})
            check(CRUSHER, base(m) + "_ore", m + "_dust", 2);
        assertFalse(CRUSHER.recipes.containsKey("dusttostars:bronze_ore"));
        assertFalse(CRUSHER.recipes.containsKey("dusttostars:steel_ore"));
    }

    @Test public void exactSteamCostPerJob() {
        for (MachineKind kind : MachineKind.values()) {
            int[] used = {0};
            for (int i = 1; i <= kind.ticks; i++) {
                MachineCycle.State status = cycle.tick(kind, "input", true, request -> {
                    assertTrue(request <= 100);
                    used[0] += request;
                    return request;
                });
                assertEquals(i == kind.ticks ? FINISHED : RUNNING, status);
            }
            assertEquals(kind.ticks * 5, used[0]);
            assertEquals(0, cycle.steam);
            assertEquals(0, cycle.progress);
        }
    }

    @Test public void partialSupplyAndOutputBackpressurePreserveWork() {
        assertEquals(IDLE, cycle.tick(PRESS, "", true, n -> { throw new AssertionError(); }));
        assertEquals(RUNNING, cycle.tick(PRESS, "iron", true, n -> 7));
        assertEquals(2, cycle.steam);
        assertEquals(NO_STEAM, cycle.tick(PRESS, "iron", true, n -> 0));
        assertEquals(BLOCKED, cycle.tick(PRESS, "iron", false, n -> { throw new AssertionError(); }));
        assertEquals(1, cycle.progress);
        assertEquals(2, cycle.steam);
        assertEquals(RUNNING, cycle.tick(PRESS, "iron", true, n -> 3));
        assertEquals(2, cycle.progress);
        assertEquals(0, cycle.steam);
    }

    @Test public void swappingInputsCannotTransferProgress() {
        cycle.tick(ROLLER, "ingot", true, n -> n);
        cycle.tick(ROLLER, "ingot", true, n -> n);
        assertEquals(2, cycle.progress);
        cycle.tick(ROLLER, "plate", true, n -> n);
        assertEquals(1, cycle.progress);
        assertEquals(85, cycle.steam);
    }
}
