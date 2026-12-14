package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamTest.*;
import static dusttostars.SteamWorks.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

import java.util.*;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class FrontierTest {
    static void feed(SteamUnit u, int slot, String key, int count) {
        var remainder = u.ports.insertItem(slot, new ItemStack(item(key), count), false);
        if (!remainder.isEmpty()) throw new AssertionError("Rejected " + key);
    }

    static void cycle(SteamUnit unit, int ticks) {
        for (int i = 0; i < ticks; i++) {
            unit.power.energy = unit.power.limit;
            unit.work();
            if (unit.status != 1 || unit.power.energy != 0)
                throw new AssertionError("Stopped " + unit.kind + " " + unit.status);
        }
    }

    static ItemStack wafer(String model, int density) {
        var s = partStack("functional_" + model);
        var tag = s.getOrCreateTag();
        tag.putUUID("Lot", new UUID(0, 1));
        tag.putString("DieModel", model);
        tag.putInt("Density", density);
        return s;
    }

    @GameTest(template = "empty")
    public static void fabrication(GameTestHelper t) {
        var photo = put(t, P, PHOTO);
        var ion = put(t, P.east(), ION);
        var dice = put(t, P.east(2), DICE);
        feed(photo, 0, "silicon_wafer", 1);
        feed(photo, 1, "print_p16_200", 1);
        feed(photo, 2, "photoresist_chemical", 1);
        photo.density = 2;
        cycle(photo, 50);
        photo.load(photo.saveWithoutMetadata());
        cycle(photo, 51);
        var printed = photo.ports.extractItem(3, 1, false);
        t.assertTrue(
                printed.is(item("printed_p16_200"))
                        && !photo.stack(1).isEmpty()
                        && photo.stack(0).isEmpty(),
                "Reusable mask");
        UUID lot = printed.getTag().getUUID("Lot");
        ion.ports.insertItem(0, printed, false);
        feed(ion, 1, "sulfuric_acid", 1);
        ion.ports.insertItem(2, new ItemStack(Items.REDSTONE), false);
        cycle(ion, 101);
        dice.ports.insertItem(0, ion.ports.extractItem(3, 1, false), false);
        feed(dice, 1, "chip_casing", 1);
        dice.work();
        t.assertTrue(dice.status == 0 && dice.cycle.progress == 0, "Casing count");
        feed(dice, 1, "chip_casing", 1);
        cycle(dice, 101);
        for (int i = 0; i < 2; i++) {
            var out = dice.stack(3 + i);
            var tag = out.getTag();
            t.assertTrue(
                    out.is(item("p16_200"))
                            && tag.getUUID("Lot").equals(lot)
                            && tag.getInt("Index") == i
                            && tag.getInt("Quality") >= 60
                            && tag.getInt("Quality") <= 75,
                    "Wrong chip");
        }
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void repeatableDies(GameTestHelper t) {
        var d = put(t, P, DICE);
        d.slots.setStackInSlot(0, wafer("g16_400", 2));
        feed(d, 1, "chip_casing", 2);
        var saved = d.saveWithoutMetadata();
        cycle(d, 101);
        var a = d.stack(3).copy();
        var b = d.stack(4).copy();
        t.assertTrue(
                a.getTag().getBoolean("Defective") != b.getTag().getBoolean("Defective"),
                "Expected mixed lot");
        d.load(saved);
        cycle(d, 101);
        t.assertTrue(
                ItemStack.matches(a, d.stack(3)) && ItemStack.matches(b, d.stack(4)), "Rerolled");
        d.slots.setStackInSlot(0, wafer("m16_16384", 4));
        feed(d, 1, "chip_casing", 4);
        d.work();
        t.assertTrue(d.status == 3 && d.stack(1).getCount() == 4, "Blocked dicer");
        d.ports.extractItem(3, 1, false);
        cycle(d, 103);
        t.assertTrue(
                d.stack(3).is(item("die_m16_16384")) && d.stack(3).getCount() == 4, "DRAM count");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void drills(GameTestHelper t) {
        var u = put(t, P, ASSEMBLY);
        for (var recipe : Assembly.JOBS) {
            u.job = recipe;
            for (int i = 0; i < recipe.costs.length; i++)
                u.ports.insertItem(i, new ItemStack(recipe.input(i), recipe.costs[i]), false);
            cycle(u, 100);
            var stack = u.ports.extractItem(3, 64, false);
            t.assertTrue(
                    stack.is(item(recipe.product))
                            && stack.getCount() == recipe.amount
                            && u.stack(0).isEmpty(),
                    "Assembly recipe");
        }
        t.succeed();
    }

    static SteamUnit computer(GameTestHelper t) {
        var host = put(t, P.east(2), HOST);
        feed(host, 0, "word_motherboard", 1);
        var cpu = partStack("p16_100");
        var tag = cpu.getOrCreateTag();
        tag.putString("DieModel", "p16_100");
        tag.putInt("Speed", 8000);
        tag.putBoolean("Defective", true);
        t.assertTrue(!host.ports.insertItem(1, cpu, true).isEmpty(), "Defective CPU accepted");
        tag.putBoolean("Defective", false);
        host.ports.insertItem(1, cpu, false);
        feed(host, 2, "m16_16384", 1);
        feed(host, 3, "frontier_psu", 1);
        t.setBlock(P.east(2).above(), block("primitive_cable"));
        put(t, P.east(2).above(2), BATTERY).power.energy = 100000;
        return host;
    }

    @GameTest(template = "empty", timeoutTicks = 112)
    public static void mine(GameTestHelper t) {
        var q = put(t, P, S1);
        q.quarry.cursor = 8;
        var host = computer(t);
        var pos = P.south().below();
        t.setBlock(pos, Blocks.STONE);
        t.setBlock(P.east(), block("primitive_data_cable"));
        t.setBlock(P.above(), block("industrial_cable"));
        var battery = put(t, P.above(2), INDUSTRIAL_STORAGE);
        battery.power.energy = 96000;
        t.runAfterDelay(
                16,
                () -> {
                    t.assertTrue(
                            q.cycle.progress > 0 && q.cycle.progress < 20,
                            "Quarry startup " + q.status);
                    int progress = q.cycle.progress;
                    q.load(q.saveWithoutMetadata());
                    t.setBlock(P.east(), Blocks.AIR);
                    t.runAfterDelay(
                            14,
                            () -> {
                                t.assertTrue(
                                        q.status == 12
                                                && q.cycle.progress == progress
                                                && q.quarry.cursor == 8,
                                        "Lost position or stale data");
                                t.setBlock(P.east(), block("primitive_data_cable"));
                            });
                });
        t.runAfterDelay(
                74,
                () -> {
                    t.assertTrue(
                            battery.power.energy == 0
                                    && q.ports.extractItem(0, 1, false).is(Items.COBBLESTONE)
                                    && q.stack(0).isEmpty(),
                            "Mining accounting " + q.status);
                    t.assertBlockPresent(Blocks.AIR, pos);
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void blockedPlan(GameTestHelper t) {
        var q = put(t, P, K1);
        q.quarry.cursor = 12;
        var host = computer(t);
        t.setBlock(P.east(), block("primitive_data_cable"));
        var pos = P.south().below();
        t.setBlock(pos, Blocks.STONE);
        for (int i = 0; i < 20; i++) q.slots.setStackInSlot(i, new ItemStack(Items.DIRT, 64));
        host.online = t.getLevel().getGameTime();
        q.power.energy = 3200;
        q.work();
        t.assertTrue(q.status == 3 && q.power.energy == 3200, "Full quarry drew energy");
        q.ports.extractItem(19, 1, false);
        cycle(q, 39);
        q.power.energy = 3200;
        q.work();
        t.assertTrue(
                q.status == 3 && q.quarry.drops != null && q.power.energy == 0,
                "Missing blocked plan");
        t.assertBlockPresent(Blocks.STONE, pos);
        var saved = q.saveWithoutMetadata();
        q.quarry.drops = null;
        q.load(saved);
        t.assertTrue(
                q.quarry.drops.size() == 1 && q.quarry.drops.get(0).is(Items.COBBLESTONE),
                "Lost saved drops");
        q.ports.extractItem(19, 64, false);
        q.work();
        t.assertTrue(
                q.stack(19).is(Items.COBBLESTONE)
                        && q.stack(19).getCount() == 1
                        && q.quarry.cursor == 13
                        && q.power.energy == 0,
                "Pending drops were charged twice or lost");
        t.assertBlockPresent(Blocks.AIR, pos);
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void bounds(GameTestHelper t) {
        for (Kind k : List.of(O1, K1, S1)) {
            int w = k.width();
            var first = Quarry.cell(P, Direction.SOUTH, w, 0);
            var last = Quarry.cell(P, Direction.SOUTH, w, w * w * 64 - 1);
            t.assertTrue(
                    first.getY() == P.getY() - 1
                            && last.getY() == P.getY() - 64
                            && last.getZ() == P.getZ() + w
                            && first.getX() == last.getX(),
                    "Bounds");
        }
        var q = put(t, P, O1);
        var b = put(t, P.east(2), INDUSTRIAL_STORAGE);
        b.power.energy = 100000;
        t.setBlock(P.east(), block("primitive_cable"));
        t.assertTrue(
                !q.charged() && b.power.energy == 100000 && q.power.energy == 0,
                "Weak cable leaked power");
        t.succeed();
    }
}
