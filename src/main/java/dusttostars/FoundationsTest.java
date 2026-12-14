package dusttostars;

import static dusttostars.DustToStars.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.*;
import net.minecraftforge.gametest.*;

import java.util.List;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class FoundationsTest {
    private static ItemStack stack(String name) {
        return new ItemStack(item(name));
    }

    private static CraftingContainer grid(ItemStack... stacks) {
        CraftingContainer grid =
                new TransientCraftingContainer(
                        new AbstractContainerMenu(null, 0) {
                            @Override
                            public boolean stillValid(Player p) {
                                return true;
                            }

                            @Override
                            public ItemStack quickMoveStack(Player p, int i) {
                                return ItemStack.EMPTY;
                            }
                        },
                        3,
                        3);
        for (int i = 0; i < stacks.length; i++) grid.setItem(i, stacks[i]);
        return grid;
    }

    @GameTest(template = "empty")
    public static void bronze(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        CraftingContainer grid =
                grid(
                        stack("copper_dust"),
                        stack("copper_dust"),
                        stack("tin_dust"),
                        stack("copper_dust"));
        ItemStack alloy =
                level.getRecipeManager()
                        .getRecipeFor(RecipeType.CRAFTING, grid, level)
                        .orElseThrow()
                        .assemble(grid, level.registryAccess());
        test.assertTrue(
                alloy.is(item("bronze_dust")) && alloy.getCount() == 4,
                "3 copper and 1 tin must yield 4 dust");
        SimpleContainer furnace = new SimpleContainer(alloy);
        ItemStack bronze =
                level.getRecipeManager()
                        .getRecipeFor(RecipeType.SMELTING, furnace, level)
                        .orElseThrow()
                        .assemble(furnace, level.registryAccess());
        test.assertTrue(bronze.is(item("bronze_ingot")), "Smelting did not return bronze");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void grinding(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        ItemStack hammer = stack("stone_hammer");
        CraftingContainer input = grid(hammer, new ItemStack(Items.COPPER_INGOT));
        var crush =
                level.getRecipeManager()
                        .getRecipeFor(RecipeType.CRAFTING, input, level)
                        .orElseThrow();
        test.assertTrue(
                crush.assemble(input, level.registryAccess()).is(item("copper_dust")),
                "Vanilla copper input");
        test.assertTrue(crush.getRemainingItems(input).get(0).getDamageValue() == 4, "Hammer wear");
        hammer.setDamageValue(hammer.getMaxDamage() - 4);
        test.assertTrue(crush.getRemainingItems(input).get(0).isEmpty(), "Broken hammer returned");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void mining(GameTestHelper test) {
        ServerLevel level = test.getLevel();
        BlockPos pos = test.absolutePos(new BlockPos(1, 1, 1));
        for (String key : List.of("tin_ore", "lead_ore", "sulfur_ore", "tungsten_ore")) {
            var feature =
                    level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).get(id(key));
            test.assertTrue(feature != null, "Missing placed feature " + key);
        }
        for (Block ore :
                List.of(
                        Blocks.COPPER_ORE,
                        Blocks.DEEPSLATE_COPPER_ORE,
                        Block.byItem(item("tin_ore")))) {
            var state = ore.defaultBlockState();
            ItemStack hammer = stack("iron_hammer");
            test.assertTrue(hammer.isCorrectToolForDrops(state), "Hammer cannot mine " + ore);
            var drops = Block.getDrops(state, level, pos, null, null, hammer);
            Item expected = item(ore == Block.byItem(item("tin_ore")) ? "tin_dust" : "copper_dust");
            test.assertTrue(
                    drops.size() == 1 && drops.get(0).is(expected) && drops.get(0).getCount() <= 3,
                    "Hammer drops " + drops);
            var normal =
                    Block.getDrops(
                            state, level, pos, null, null, new ItemStack(Items.IRON_PICKAXE));
            test.assertTrue(
                    !normal.isEmpty() && normal.stream().noneMatch(s -> s.is(expected)),
                    "Pickaxe drop changed");
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void savedAnvil(GameTestHelper test) {
        ManualAnvil.Jobs jobs = new ManualAnvil.Jobs();
        ItemStack input = stack("bronze_ingot");
        input.setCount(2);
        test.assertTrue(
                jobs.insert(1, input, false)
                        && !jobs.insert(1, input, false)
                        && input.getCount() == 1,
                "Reservation failed");
        jobs.strike(1, 0, 0);
        test.assertTrue(jobs.strike(1, 0, 1) == null, "Cooldown ignored");
        jobs = ManualAnvil.Jobs.load(jobs.save(new CompoundTag()));
        for (int i = 1; i < 7; i++)
            test.assertTrue(jobs.strike(1, 0, i * 14).isEmpty(), "Plate too early");
        test.assertTrue(jobs.strike(1, 0, 98).is(item("bronze_plate")), "Eighth strike");
        test.assertTrue(
                jobs.cancel(1).isEmpty() && jobs.strike(1, 0, 112) == null, "Duplicate output");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void assembly(GameTestHelper test) {
        var l = test.getLevel();
        ItemStack b = stack("bronze_bearing"), empty = ItemStack.EMPTY;
        CraftingContainer input =
                grid(
                        empty,
                        stack("bronze_gear"),
                        empty,
                        b,
                        stack("bronze_piston"),
                        b.copy(),
                        empty,
                        stack("bronze_plate"),
                        empty);
        var recipe = l.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, l).orElseThrow();
        test.assertTrue(
                recipe.assemble(input, l.registryAccess()).is(item("bronze_assembly")),
                "Assembly recipe");
        test.succeed();
    }
}
