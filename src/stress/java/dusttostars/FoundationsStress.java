package dusttostars;

import static dusttostars.DustToStars.*;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.*;
import net.minecraftforge.gametest.*;

import java.io.*;
import java.util.Arrays;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class FoundationsStress {
    private static final int WAVES = 64, JOBS = 4096;

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void jobPersistence(GameTestHelper test) throws IOException {
        long[] saveTime = new long[WAVES];
        int plates = 0, returns = 0;
        long start = System.nanoTime();
        ManualAnvil.Jobs jobs = new ManualAnvil.Jobs();
        long[] positions = new long[JOBS];
        for (int i = 0; i < JOBS; i++)
            positions[i] = new BlockPos(i % 64 - 32, 64, i / 64 - 32).asLong();
        for (int wave = 0; wave < WAVES; wave++) {
            long now = 200L * wave;
            for (int i = 0; i < JOBS; i++) {
                long pos = positions[i];
                ItemStack input = new ItemStack(item("bronze_ingot"), 2);
                test.assertTrue(
                        jobs.insert(pos, input, false)
                                && !jobs.insert(pos, input, false)
                                && input.getCount() == 1,
                        "Double insertion");
                for (int hit = 0; hit < 4; hit++)
                    test.assertTrue(
                            jobs.strike(pos, 0, now + hit * 14).isEmpty(), "Premature output");
            }
            long before = System.nanoTime();
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            NbtIo.writeCompressed(jobs.save(new CompoundTag()), bytes);
            jobs =
                    ManualAnvil.Jobs.load(
                            NbtIo.readCompressed(new ByteArrayInputStream(bytes.toByteArray())));
            saveTime[wave] = System.nanoTime() - before;
            test.assertTrue(jobs.orders.size() == JOBS, "Lost job on reload");
            for (int i = 0; i < JOBS; i++) {
                long pos = positions[i];
                test.assertTrue(jobs.strike(pos, 0, now + 43) == null, "Cooldown lost");
                if ((i + wave) % 8 == 0) {
                    ItemStack returned = jobs.cancel(pos);
                    test.assertTrue(
                            returned.is(item("bronze_ingot")) && returned.getCount() == 1,
                            "Bad refund");
                    returns++;
                } else {
                    for (int hit = 4; hit < 7; hit++)
                        test.assertTrue(
                                jobs.strike(pos, 0, now + hit * 14).isEmpty(), "Premature output");
                    ItemStack result = jobs.strike(pos, 0, now + 98);
                    test.assertTrue(
                            result.is(item("bronze_plate")) && result.getCount() == 1, "Bad plate");
                    plates++;
                }
                test.assertTrue(
                        jobs.cancel(pos).isEmpty() && jobs.strike(pos, 0, now + 115) == null,
                        "Duplicate output");
            }
            test.assertTrue(jobs.orders.isEmpty(), "Orphaned order");
        }
        Arrays.sort(saveTime);
        System.out.println(
                "APEX_PORT jobCount="
                        + (JOBS * WAVES)
                        + " plates="
                        + plates
                        + " refunds="
                        + returns
                        + " totalMs="
                        + (System.nanoTime() - start) / 1e6
                        + " nbtMedianMs="
                        + saveTime[31] / 1e6
                        + " nbtP95Ms="
                        + saveTime[60] / 1e6
                        + " nbtMaxMs="
                        + saveTime[63] / 1e6);
        test.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 1200)
    public static void repeatedCrafting(GameTestHelper test) {
        var level = test.getLevel();
        BlockPos pos = test.absolutePos(new BlockPos(1, 1, 1));
        var ores =
                new Block[] {
                    Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Block.byItem(item("tin_ore"))
                };
        int[] counts = new int[3];
        long start = System.nanoTime();
        var input =
                FoundationsTest.grid(
                        new ItemStack(item("stone_hammer")), new ItemStack(Items.COPPER_INGOT));
        int broken = 0;
        for (int i = 0; i < 65536; i++) {
            var ore = ores[i % 3];
            var drops =
                    Block.getDrops(
                            ore.defaultBlockState(), level, pos, null, null, input.getItem(0));
            test.assertTrue(
                    drops.size() == 1
                            && drops.get(0).is(item(i % 3 == 2 ? "tin_dust" : "copper_dust")),
                    "Unexpected mining result");
            counts[drops.get(0).getCount() - 1]++;
            var recipe =
                    level.getRecipeManager()
                            .getRecipeFor(RecipeType.CRAFTING, input, level)
                            .orElseThrow();
            ItemStack output = recipe.assemble(input, level.registryAccess());
            test.assertTrue(
                    output.is(item("copper_dust")) && output.getCount() == 1,
                    "Unexpected recipe result");
            ItemStack next = recipe.getRemainingItems(input).get(0);
            test.assertTrue(next.isEmpty() == (i % 64 == 63), "Unexpected hammer lifetime");
            if (next.isEmpty()) {
                broken++;
                next = new ItemStack(item("stone_hammer"));
            }
            input.setItem(0, next);
        }
        System.out.println(
                "APEX_PORT crafts=65536 broken="
                        + broken
                        + " drops="
                        + Arrays.toString(counts)
                        + " totalMs="
                        + (System.nanoTime() - start) / 1e6);
        test.succeed();
    }
}
