package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamWorks.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.gametest.*;

import java.util.List;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class SteamTest {
    static final BlockPos P = new BlockPos(1, 2, 1);

    static SteamUnit put(GameTestHelper t, BlockPos p, Kind k) {
        t.setBlock(p, units.get(k).get());
        return (SteamUnit) t.getLevel().getBlockEntity(t.absolutePos(p));
    }

    static ItemStack partStack(String name) {
        return new ItemStack(item(name));
    }

    @GameTest(template = "empty", timeoutTicks = 210)
    public static void unattended(GameTestHelper t) {
        SteamUnit b = put(t, P, BOILER);
        t.setBlock(P.east(), block("bronze_pipe"));
        SteamUnit m = put(t, P.east(2), PRESS);
        b.boiler.heat = 100;
        b.boiler.water = 1000;
        b.slots.setStackInSlot(0, new ItemStack(Items.COAL));
        m.slots.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 2));
        t.runAfterDelay(
                150,
                () -> {
                    t.assertTrue(
                            m.stack(2).is(item("iron_plate")) && m.stack(2).getCount() == 2,
                            "No GUI production " + m.stack(2));
                    int produced = 1000 - b.boiler.water;
                    t.assertTrue(
                            produced >= 70 && b.cycle.steam + m.cycle.steam + 400 == produced * 10,
                            "Steam accounting");
                    t.assertTrue(b.stack(0).isEmpty() && b.boiler.burn[0] > 0, "Fuel accounting");
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void valveAndPump(GameTestHelper t) {
        SteamUnit pump = put(t, P, PUMP);
        t.setBlock(P.below(), Blocks.WATER);
        t.setBlock(P.east(), block("bronze_pipe"));
        t.setBlock(P.east(2), block("bronze_valve"));
        SteamUnit b = put(t, P.east(3), BOILER);
        SteamRoutes.pump(pump);
        var grid = SteamRoutes.grid(t.getLevel());
        long initial = grid.builds;
        SteamRoutes.pump(pump);
        t.assertTrue(grid.builds == initial && b.boiler.water == 1000, "Lost cached water route");
        BlockPos pos = t.absolutePos(P.east(2));
        var valve = block("bronze_valve");
        var player = t.makeMockPlayer();
        for (int i = 0; i < 2; i++) {
            valve.use(
                    t.getLevel().getBlockState(pos),
                    t.getLevel(),
                    pos,
                    player,
                    net.minecraft.world.InteractionHand.MAIN_HAND,
                    null);
            SteamRoutes.pump(pump);
            t.assertTrue(b.boiler.water == (i == 0 ? 1000 : 1500), "Valve flow");
        }
        b.boiler.water = 1000;
        t.setBlock(P.east(), Blocks.AIR);
        SteamRoutes.pump(pump);
        t.assertTrue(b.boiler.water == 1000, "Broken line delivered water");
        t.setBlock(P.east(), block("bronze_pipe"));
        SteamRoutes.pump(pump);
        t.assertTrue(b.boiler.water == 1500, "Reconnect");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void transport(GameTestHelper t) {
        SteamUnit src = put(t, P, CRATE), extract = put(t, P.east(), EXTRACT);
        t.setBlock(P.east(), extract.getBlockState().setValue(SteamBlock.FACE, Direction.WEST));
        t.setBlock(P.east(2), block("item_pipe"));
        SteamUnit filter = put(t, P.east(3), FILTER);
        t.setBlock(P.east(3), filter.getBlockState().setValue(SteamBlock.FACE, Direction.SOUTH));
        SteamUnit dest = put(t, P.east(3).south(), CRATE);
        filter.receiver = true;
        filter.rules.setStackInSlot(0, new ItemStack(Items.IRON_INGOT));
        src.slots.setStackInSlot(0, new ItemStack(Items.COAL, 12));
        src.slots.setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 10));
        SteamRoutes.move(extract);
        t.assertTrue(
                dest.stack(0).getCount() == 8
                        && src.stack(1).getCount() == 2
                        && src.stack(0).getCount() == 12,
                "Filtered delivery");
        filter.deny = true;
        SteamRoutes.move(extract);
        t.assertTrue(dest.stack(1).is(Items.COAL) && src.stack(0).getCount() == 4, "Block list");
        for (int i = 0; i < 54; i++) dest.slots.setStackInSlot(i, new ItemStack(Items.STONE, 64));
        SteamRoutes.move(extract);
        t.assertTrue(src.stack(0).getCount() == 4 && extract.stack(0).isEmpty(), "Backpressure");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void tank(GameTestHelper t) {
        for (BlockPos q : BlockPos.betweenClosed(P, P.offset(1, 1, 1)))
            t.setBlock(q, block("steam_tank_casing"));
        SteamUnit tank = put(t, P, TANK);
        var io = new SteamFluids(tank);
        t.assertTrue(tank.structure() == 2, "Small tank");
        t.assertTrue(
                io.fill(new FluidStack(Fluids.LAVA, 65000), FluidAction.EXECUTE) == 64000,
                "Small capacity");
        t.assertTrue(tank.removeSteam(100) == 0, "Lava became steam");
        var saved = tank.saveWithoutMetadata();
        tank.tank.setFluid(FluidStack.EMPTY);
        tank.load(saved);
        t.assertTrue(io.drain(64000, FluidAction.EXECUTE).getAmount() == 64000, "Tank reload");
        t.setBlock(P.east(), Blocks.AIR);
        t.assertTrue(tank.structure() == 0, "Broken tank");
        for (BlockPos q : BlockPos.betweenClosed(P, P.offset(2, 2, 2)))
            t.setBlock(q, q.equals(P.offset(1, 1, 1)) ? Blocks.AIR : block("steam_tank_casing"));
        tank = put(t, P, TANK);
        t.assertTrue(
                tank.structure() == 3
                        && tank.fillSteam(300000, false) == 256000
                        && tank.removeSteam(500) == 500,
                "Large tank");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void steel(GameTestHelper t) {
        BlockPos front = P.east(), center = front.south();
        for (BlockPos q : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1)))
            t.setBlock(q, q.equals(center) ? Blocks.AIR : block("reinforced_casing"));
        SteamUnit kiln = put(t, front, ADVANCED);
        SteamUnit hatch = put(t, center.south(2), IN);
        var port = new HatchPort(hatch);
        t.assertTrue(
                port.insertItem(0, new ItemStack(Items.IRON_INGOT, 4), false).isEmpty(),
                "Input hatch");
        t.assertTrue(
                port.insertItem(1, new ItemStack(item("coke"), 4), false).isEmpty(), "Coke input");
        for (int i = 0; i < 299; i++) kiln.fire();
        var save = kiln.saveWithoutMetadata();
        kiln.load(save);
        t.setBlock(center.east(), Blocks.AIR);
        kiln.fire();
        t.assertTrue(kiln.kiln.progress == 299, "Broken shell advanced");
        t.setBlock(center.east(), block("reinforced_casing"));
        for (int i = 0; i < 301; i++) kiln.fire();
        t.assertTrue(
                kiln.stack(2).is(item("steel_ingot"))
                        && kiln.stack(2).getCount() == 4
                        && kiln.stack(1).isEmpty(),
                "Steel batch");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void machineLine(GameTestHelper t) {
        for (Kind k : List.of(PRESS, ROLLER, CRUSHER, CUTTER, MIXER, COMPRESSOR, WASHER, FURNACE)) {
            SteamUnit m = put(t, P, k);
            m.cycle.steam = 2000;
            ItemStack input =
                    switch (k) {
                        case WASHER -> new ItemStack(Items.RAW_IRON);
                        case MIXER -> new ItemStack(item("copper_dust"), 3);
                        case CUTTER -> partStack("iron_rod");
                        case COMPRESSOR -> new ItemStack(item("iron_plate"), 4);
                        case FURNACE -> partStack("bronze_dust");
                        default -> new ItemStack(Items.IRON_INGOT);
                    };
            t.assertTrue(m.ports.insertItem(0, input, false).isEmpty(), "Invalid input " + k);
            if (k == MIXER) m.ports.insertItem(1, partStack("tin_dust"), false);
            if (k == WASHER) {
                t.assertTrue(!m.process(), "Dry washer");
                m.boiler.water = 250;
            }
            m.slots.setStackInSlot(2, new ItemStack(Items.DIRT, 64));
            t.assertTrue(!m.process() && m.cycle.steam == 2000, "Blocked output " + k);
            m.slots.setStackInSlot(2, ItemStack.EMPTY);
            for (int i = 0; i < k.machine.ticks; i++) m.process();
            t.assertTrue(
                    m.stack(0).isEmpty()
                            && !m.stack(2).isEmpty()
                            && m.cycle.steam == 2000 - k.machine.ticks * 5,
                    "Machine failed " + k);
        }
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void ash(GameTestHelper t) {
        SteamUnit b = put(t, P, BOILER);
        var io = new SteamFluids(b);
        t.assertTrue(
                io.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.SIMULATE) == 1000
                        && b.boiler.water == 0,
                "Simulation consumed water");
        io.fill(new FluidStack(Fluids.WATER, 4000), FluidAction.EXECUTE);
        for (int i = 0; i < 3; i++) b.ports.insertItem(i, new ItemStack(Items.STICK), false);
        for (int i = 0; i < 4; i++) b.boil();
        t.assertTrue(b.boiler.heat == 38, "Three burners");
        var save = b.saveWithoutMetadata();
        b.load(save);
        b.boil();
        t.assertTrue(b.stack(3).is(item("ash")) && b.stack(3).getCount() == 3, "Ash output");
        t.assertTrue(
                b.ports.insertItem(3, new ItemStack(Items.COAL), false).getCount() == 1,
                "Fuel in output");
        b.slots.setStackInSlot(3, new ItemStack(item("ash"), 64));
        b.slots.setStackInSlot(0, new ItemStack(Items.COAL));
        t.assertTrue(!b.boil() && b.stack(0).getCount() == 1, "Full ash slot consumed fuel");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void belts(GameTestHelper t) {
        var source = put(t, P, CRATE);
        var a = put(t, P.east(), BELT);
        t.setBlock(P.east(), a.getBlockState().setValue(SteamBlock.FACE, Direction.EAST));
        var b = put(t, P.east(2), BELT);
        t.setBlock(P.east(2), b.getBlockState().setValue(SteamBlock.FACE, Direction.SOUTH));
        var target = put(t, P.east(2).south(), CRATE);
        source.slots.setStackInSlot(0, new ItemStack(Items.GOLD_INGOT, 9));
        SteamRoutes.move(a);
        b.load(b.saveWithoutMetadata());
        SteamRoutes.move(b);
        t.assertTrue(
                target.stack(0).getCount() == 8
                        && source.stack(0).getCount() == 1
                        && b.stack(0).isEmpty(),
                "Conveyor turn");
        t.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void waking(GameTestHelper t) {
        var m = put(t, P, PRESS);
        m.cycle.steam = 2000;
        t.runAfterDelay(
                5,
                () -> {
                    t.assertTrue(
                            !t.getLevel()
                                    .getBlockTicks()
                                    .hasScheduledTick(
                                            m.getBlockPos(), m.getBlockState().getBlock()),
                            "Charged empty machine still ticking");
                    m.ports.insertItem(0, new ItemStack(Items.IRON_INGOT), false);
                });
        t.runAfterDelay(
                55,
                () -> {
                    t.assertTrue(
                            m.stack(2).is(item("iron_plate")) && m.cycle.steam == 1800,
                            "Did not wake on insert");
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void cokeAndSteel(GameTestHelper t) {
        var front = P.east();
        var center = front.south();
        for (Kind kind : List.of(COKE, STEEL)) {
            var mat = kind == COKE ? Blocks.BRICKS : block("refractory_bricks");
            for (var q : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1)))
                t.setBlock(q, q.equals(center) ? Blocks.AIR : mat);
            var k = put(t, front, kind);
            k.slots.setStackInSlot(0, new ItemStack(kind == COKE ? Items.COAL : Items.IRON_INGOT));
            if (kind == STEEL) k.slots.setStackInSlot(1, partStack("coke"));
            for (int i = 0; i < (kind == COKE ? 300 : 600); i++) k.fire();
            t.assertTrue(
                    k.stack(2).is(item(kind == COKE ? "coke" : "steel_ingot"))
                            && k.stack(0).isEmpty(),
                    "Kiln product " + kind);
            if (kind == COKE) t.assertTrue(k.stack(3).is(item("coke_residue")), "Missing residue");
        }
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void filterMenu(GameTestHelper t) {
        var player = t.makeMockPlayer();
        var f = put(t, P, FILTER);
        player.setPos(f.getBlockPos().getCenter());
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 21));
        var menu = new SteamMenu(2, player.getInventory(), f);
        menu.clicked(9, 0, net.minecraft.world.inventory.ClickType.PICKUP, player);
        t.assertTrue(
                player.getInventory().getItem(9).getCount() == 21
                        && f.rules.getStackInSlot(0).getCount() == 1
                        && !f.accepts(new ItemStack(Items.COAL)),
                "Filter copied an actual item");
        t.assertTrue(
                menu.clickMenuButton(player, 0) && menu.clickMenuButton(player, 1),
                "Cannot switch filter mode");
        f.load(f.saveWithoutMetadata());
        t.assertTrue(
                f.receiver
                        && f.deny
                        && f.accepts(new ItemStack(Items.COAL))
                        && !f.accepts(new ItemStack(Items.DIAMOND)),
                "Rule persistence");
        menu.clicked(0, 0, net.minecraft.world.inventory.ClickType.PICKUP, player);
        t.assertTrue(
                f.rules.getStackInSlot(0).isEmpty() && menu.getCarried().isEmpty(),
                "Ghost escaped");
        t.succeed();
    }
}
