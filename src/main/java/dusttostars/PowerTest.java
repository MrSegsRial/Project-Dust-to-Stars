package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamTest.*;
import static dusttostars.SteamWorks.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class PowerTest {
    @GameTest(template = "empty", timeoutTicks = 180)
    public static void turbineLine(GameTestHelper t) {
        SteamUnit b = put(t, P, BOILER);
        b.cycle.steam = 2000;
        t.setBlock(P.east(), block("bronze_pipe"));
        SteamUnit g = put(t, P.east(2), TURBINE);
        t.setBlock(P.east(2).south(), block("primitive_cable"));
        SteamUnit battery = put(t, P.east().south(), BATTERY);
        SteamUnit f = put(t, P.east(2).south(2), ELECTRIC_FURNACE);
        f.ports.insertItem(0, new ItemStack(Items.RAW_IRON, 2), false);
        t.runAfterDelay(
                145,
                () -> {
                    t.assertTrue(
                            f.stack(2).is(Items.IRON_INGOT) && f.stack(2).getCount() == 2,
                            "Furnace starved");
                    long total =
                            g.power.energy + f.power.energy + battery.power.energy + 2 * 480 * 20;
                    t.assertTrue(
                            battery.power.energy > 0
                                    && total == (2000 - b.cycle.steam - g.cycle.steam) * 40L,
                            "Steam or power mismatch " + total);
                    t.succeed();
                });
    }

    @GameTest(template = "empty", timeoutTicks = 1250)
    public static void coalWithoutScreen(GameTestHelper t) {
        SteamUnit g = put(t, P, COAL);
        t.setBlock(P.east(), block("industrial_cable"));
        SteamUnit b = put(t, P.east(2), INDUSTRIAL_STORAGE);
        t.assertTrue(
                g.ports.insertItem(0, new ItemStack(Items.COAL, 4), false).isEmpty(), "Fuel input");
        t.runAfterDelay(
                1201,
                () -> {
                    long total = g.power.energy + b.power.energy;
                    t.assertTrue(
                            g.stack(0).isEmpty()
                                    && b.power.energy > 0
                                    && total + 600L * g.boiler.burn[0] == 720000,
                            "Coal energy " + total);
                    t.assertTrue(b.power.energy == 720000, "Charging stalled " + b.power.energy);
                    t.succeed();
                });
    }

    @GameTest(template = "empty", timeoutTicks = 150)
    public static void reconnect(GameTestHelper t) {
        SteamUnit b = put(t, P, BATTERY);
        b.power.energy = 12000;
        t.setBlock(P.east(), block("primitive_cable"));
        SteamUnit f = put(t, P.east(2), ELECTRIC_CRUSHER);
        f.ports.insertItem(0, new ItemStack(Items.RAW_IRON), false);
        t.runAfterDelay(
                14,
                () -> {
                    int progress = f.cycle.progress;
                    t.assertTrue(progress > 0, "No initial progress");
                    t.setBlock(P.east(), Blocks.AIR);
                    var tag = f.saveWithoutMetadata();
                    f.load(tag);
                    t.runAfterDelay(
                            25,
                            () -> {
                                t.assertTrue(
                                        progress == f.cycle.progress,
                                        "Stale cable or lost progress");
                                t.setBlock(P.east(), block("primitive_cable"));
                            });
                });
        t.runAfterDelay(
                105,
                () -> {
                    t.assertTrue(
                            f.stack(2).is(item("iron_dust"))
                                    && f.stack(2).getCount() == 2
                                    && b.power.energy == 5600,
                            "Reconnect failure");
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void blockedOutput(GameTestHelper t) {
        SteamUnit f = put(t, P, ELECTRIC_FURNACE);
        f.power.energy = 19200;
        f.slots.setStackInSlot(2, new ItemStack(Items.IRON_INGOT, 64));
        f.ports.insertItem(0, new ItemStack(Items.RAW_IRON), false);
        t.runAfterDelay(
                5,
                () -> {
                    t.assertTrue(
                            f.power.energy == 19200 && f.cycle.progress == 0 && f.status == 3,
                            "Spent power into blocked output");
                    f.ports.extractItem(2, 1, false);
                });
        t.runAfterDelay(
                75,
                () -> {
                    t.assertTrue(
                            f.power.energy == 9600
                                    && f.stack(2).getCount() == 64
                                    && f.stack(0).isEmpty(),
                            "Output removal failed to wake machine");
                    t.succeed();
                });
    }

    @GameTest(template = "empty", timeoutTicks = 470)
    public static void slowCable(GameTestHelper t) {
        SteamUnit g = put(t, P, COAL);
        t.setBlock(P.east(), block("primitive_cable"));
        SteamUnit battery = put(t, P.east(2), BATTERY);
        g.ports.insertItem(0, new ItemStack(item("coke")), false);
        t.runAfterDelay(
                420,
                () -> {
                    long stored = battery.power.energy;
                    t.assertTrue(
                            stored >= 419 * 400
                                    && stored <= 421 * 400
                                    && stored + g.power.energy + 600L * g.boiler.burn[0] == 360000,
                            "Throttle accounting " + stored);
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void storageRoundTrip(GameTestHelper t) {
        SteamUnit battery = put(t, P, INDUSTRIAL_STORAGE);
        battery.power.energy = 11999999;
        var n = battery.saveWithoutMetadata();
        battery.power.energy = 0;
        battery.load(n);
        t.assertTrue(battery.power.energy == 11999999, "Fractional charge lost");
        SteamUnit g = put(t, P.south(), COAL);
        g.power.energy = g.power.capacity;
        g.ports.insertItem(0, new ItemStack(Items.COAL), false);
        t.runAfterDelay(
                12,
                () -> {
                    t.assertTrue(
                            g.stack(0).getCount() == 1 && g.boiler.burn[0] == 0,
                            "Burned fuel while full");
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void sharedSegment(GameTestHelper t) {
        SteamUnit g = put(t, P, COAL);
        t.setBlock(P.east(), block("primitive_cable"));
        t.setBlock(P.east(2), block("industrial_cable"));
        SteamUnit a = put(t, P.east(3), BATTERY), b = put(t, P.east(2).south(), BATTERY);
        g.power.energy = 10000;
        var grid = PowerGrid.grid(t.getLevel());
        long n = grid.exchange(t.getLevel(), g.getBlockPos(), g.power, PowerGrid.Role.STORAGE, 300);
        n += grid.exchange(t.getLevel(), g.getBlockPos(), g.power, PowerGrid.Role.STORAGE, 300);
        t.assertTrue(
                n == 400 && a.power.energy + b.power.energy == 400 && g.power.energy == 9600,
                "Cable budget");
        t.succeed();
    }
}
