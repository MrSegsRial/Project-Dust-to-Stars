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
public class ResearchTest {
    @GameTest(template = "empty")
    public static void benchParts(GameTestHelper t) {
        var u = put(t, P, BENCH);
        for (int j = 0; j < Research.recipes.length; j++) {
            var r = Research.recipes[j];
            item(r.output());
            int i = 0;
            t.assertTrue(
                    u.console.button(u, (byte) (10 + j)) && u.console.selected == j,
                    "Menu packet range");
            for (var entry : r.inputs().entrySet()) {
                var s = new ItemStack(Research.ingredient(entry.getKey()), entry.getValue());
                t.assertTrue(
                        !s.isEmpty() && u.valid(i, s),
                        "Missing input " + r.output() + " " + entry.getKey());
                u.slots.setStackInSlot(i++, s);
            }
            if (r.output().equals("p4_100") || r.output().equals("p8_1000")) {
                int state = 0;
                for (int n = 0; n < r.clicks(); n++) state = u.console.craft(u);
                if (r.output().startsWith("p4")) {
                    var stack = u.ports.extractItem(8, 1, false);
                    t.assertTrue(
                            stack.is(item("p4_100")) && stack.getTag().getInt("Speed") >= 85,
                            "CPU rating");
                } else if (!Research.unlocked(u, r.output()))
                    t.assertTrue(state == 23 && u.stack(8).isEmpty(), "Locked processor");
            }
            for (int n = 0; n < 9; n++) u.slots.setStackInSlot(n, ItemStack.EMPTY);
        }
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void researchLine(GameTestHelper t) {
        var lab = put(t, P, LAB);
        var server = put(t, P.east(2), SERVER);
        t.setBlock(P.east(), block("primitive_data_cable"));
        for (int i = 0; i < 3; i++) t.setBlock(P.east(i).above(), block("industrial_cable"));
        put(t, P.above(2), BATTERY).power.energy = 500000;
        String[] parts = {"primitive_motherboard", "p4_100", "m4_32", "primitive_power_supply"};
        for (int i = 0; i < 4; i++) FrontierTest.feed(server, i, parts[i], 1);
        FrontierTest.feed(server, 6, "fh_01", 1);
        FrontierTest.feed(lab, 4, "fh_01", 1);
        lab.ports.insertItem(0, new ItemStack(Items.IRON_INGOT, 2), false);
        lab.console.button(lab, 0);
        t.runAfterDelay(
                15,
                () -> {
                    t.assertTrue(
                            lab.console.step > 0,
                            "No lab progress " + lab.status + " server " + server.status);
                    int before = lab.console.step;
                    lab.load(lab.saveWithoutMetadata());
                    t.setBlock(P.east(), Blocks.AIR);
                    t.runAfterDelay(
                            12,
                            () -> {
                                t.assertTrue(
                                        lab.console.step == before && lab.console.queue.size() == 1,
                                        "Stale path or lost queue");
                                t.setBlock(P.east(), block("primitive_data_cable"));
                                lab.console.step = Research.projects[0].seconds() * 2000 - 1;
                            });
                });
        t.runAfterDelay(
                50,
                () -> {
                    t.assertTrue(
                            lab.console.points(lab, 0) == 48
                                    && lab.stack(0).isEmpty()
                                    && lab.console.queue.isEmpty(),
                            "SD commit " + lab.status);
                    var r = new Research();
                    var p = Research.projects[7];
                    t.assertTrue(lab.console.ready(lab, p, r) == 1, "Tech not eligible");
                    lab.console.finish(lab, p, r);
                    var saved = Research.load(r.save(new net.minecraft.nbt.CompoundTag()));
                    lab.load(lab.saveWithoutMetadata());
                    t.assertTrue(
                            saved.known.contains("metals") && lab.console.points(lab, 0) == 16,
                            "Data spend or save");
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void hardware(GameTestHelper t) {
        var server = put(t, P, SERVER);
        t.assertTrue(!server.valid(1, partStack("primitive_motherboard")), "Board in CPU socket");
        FrontierTest.feed(server, 0, "octal_motherboard", 1);
        FrontierTest.feed(server, 1, "p4_400", 1);
        FrontierTest.feed(server, 2, "m8_2048", 1);
        FrontierTest.feed(server, 3, "industrial_psu", 1);
        t.assertTrue(server.computer.configure(server) == 20, "Mixed architectures");
        server.slots.setStackInSlot(1, partStack("p8_2000"));
        t.assertTrue(server.computer.configure(server) == 22, "Server without HDD");
        FrontierTest.feed(server, 6, "fh_03", 1);
        t.assertTrue(
                server.computer.configure(server) == 1
                        && server.computer.arch == 8
                        && server.computer.space == 2048,
                "Server stats");
        t.succeed();
    }
}
