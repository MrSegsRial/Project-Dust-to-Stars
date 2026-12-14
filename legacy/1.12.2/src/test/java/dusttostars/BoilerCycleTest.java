package dusttostars;

import org.junit.Test;
import static org.junit.Assert.*;

public class BoilerCycleTest {
    private final BoilerCycle cycle = new BoilerCycle();
    private int ash;

    @Test public void eachSlotAddsThreeDegreesOverTwoSeconds() {
        cycle.addBucket();
        for (int i = 0; i < 3; i++) {
            cycle.burn[i] = 80;
            int before = cycle.heat;
            assertTrue(cycle.advance(0, 64, slot -> 0, () -> ash++));
            assertTrue(cycle.advance(0, 64, slot -> 0, () -> ash++));
            assertEquals(3 * (i + 1), cycle.heat - before);
        }
        assertEquals(1000, cycle.water);
    }

    @Test public void pausedBoilerUsesNoFuel() {
        cycle.burn[0] = 1;
        assertFalse(cycle.advance(0, 64, i -> 0, () -> ash++));
        for (int i = 0; i < 4; i++) assertTrue(cycle.addBucket());
        assertFalse(cycle.addBucket());
        assertFalse(cycle.advance(7901, 64, i -> 0, () -> ash++));
        assertFalse(cycle.advance(0, 0, i -> 0, () -> ash++));
        assertEquals(1, cycle.burn[0]);
        assertEquals(0, ash);
        assertEquals(4000, cycle.water);
    }

    @Test public void ashCannotOverflowOrDisappear() {
        cycle.addBucket();
        cycle.advance(0, 2, i -> 1, () -> ash++);
        assertEquals(2, ash);
        cycle.advance(0, 64, i -> i == 2 ? 1 : 0, () -> ash++);
        assertEquals(3, ash);
    }

    @Test public void fuelsOfDifferentDurationsEachLeaveOneAsh() {
        cycle.addBucket();
        int[] fuel = {2, 3, 4};
        for (int t = 0; t < 5; t++) {
            cycle.advance(0, 64, i -> {
                int seconds = fuel[i];
                fuel[i] = 0;
                return seconds;
            }, () -> ash++);
        }
        assertEquals(3, ash);
    }

    @Test public void boilingUsesOneBurnerAndTenWater() {
        cycle.addBucket();
        cycle.heat = 100;
        cycle.burn[2] = 1;
        assertTrue(cycle.advance(7900, 64, slot -> { fail("Started an extra fuel"); return 0; }, () -> ash++));
        assertEquals(990, cycle.water);
        assertEquals(1, ash);
        assertFalse(cycle.advance(0, 64, i -> 0, () -> ash++));
        assertEquals(100, cycle.heat);
    }

    @Test public void heatKeepsRisingWhileProducingSteam() {
        cycle.addBucket();
        cycle.heat = 99;
        for (int i = 0; i < 75; i++) assertTrue(cycle.advance(0, 64, slot -> 80, () -> ash++));
        assertEquals(200, cycle.heat);
        assertEquals(250, cycle.water);
    }
}
