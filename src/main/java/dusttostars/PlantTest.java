package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.ProcessFluid.*;
import static dusttostars.SteamTest.*;
import static dusttostars.SteamWorks.*;
import static dusttostars.SteamWorks.Kind.*;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.*;

import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.*;

@GameTestHolder(ID)
@PrefixGameTestTemplate(false)
public class PlantTest {
    static FluidStack stack(ProcessFluid f, int n) {
        return new FluidStack(f.fluid(), n);
    }

    @GameTest(template = "empty", timeoutTicks = 440)
    public static void wellToPolymers(GameTestHelper t) {
        t.setBlock(P.below(), OilField.deposit.get());
        var field = OilField.find(t.getLevel(), t.absolutePos(P), 0);
        t.assertTrue(field != null && field.remaining == 1000000, "No deposit");
        field.remaining = 1000;
        var well = put(t, P, EXTRACTOR);
        var heater = put(t, P.east(), HEATER);
        var ref = put(t, P.east(2), REFINERY);
        var chem = put(t, P.east(3), POLYMER);
        var bank = put(t, P.east(2).south(2), BANK);
        t.setBlock(P.east(2).south(), block("steel_fluid_pipe"));
        for (int i = 0; i < 4; i++) t.setBlock(P.east(i).above(), block("industrial_cable"));
        var battery = put(t, P.above(2), INDUSTRIAL_STORAGE);
        battery.power.energy = 1000000;
        t.runAfterDelay(
                390,
                () -> {
                    t.assertTrue(
                            chem.stack(2).is(item("plastic")) && chem.stack(2).getCount() == 4,
                            "Polymer output "
                                    + well.status
                                    + " "
                                    + heater.status
                                    + " "
                                    + ref.status
                                    + " "
                                    + chem.status);
                    t.assertTrue(
                            field.remaining == 0
                                    && well.plant.total() == 0
                                    && heater.plant.total() == 0
                                    && ref.plant.total() == 0,
                            "Reserve accounting");
                    field.load(field.saveWithoutMetadata());
                    t.assertTrue(
                            OilField.find(t.getLevel(), t.absolutePos(P), 0) == null,
                            "Depleted reserve returned");
                    t.assertTrue(
                            bank.plant.drain(stack(GASOLINE, 500), EXECUTE).getAmount() == 400
                                    && bank.plant.drain(stack(DIESEL, 500), EXECUTE).getAmount()
                                            == 350
                                    && chem.plant.total() == 50,
                            "Fractions lost");
                    t.assertTrue(
                            battery.power.energy
                                    == 1000000 - 80 * 320 - 700 * 100 - 800 * 100 - 40 * 320,
                            "Power mismatch " + battery.power.energy);
                    t.succeed();
                });
    }

    @GameTest(template = "empty")
    public static void silicon(GameTestHelper t) {
        var crusher = put(t, P, ELECTRIC_CRUSHER);
        var furnace = put(t, P.east(), ELECTRIC_FURNACE);
        var washer = put(t, P.east(2), WASHER);
        var roller = put(t, P.east(3), ROLLER);
        crusher.ports.insertItem(0, new ItemStack(Items.QUARTZ), false);
        FrontierTest.cycle(crusher, 40);
        furnace.ports.insertItem(0, crusher.ports.extractItem(2, 1, false), false);
        FrontierTest.cycle(furnace, 60);
        washer.ports.insertItem(0, furnace.ports.extractItem(2, 1, false), false);
        washer.fillWater(250, false);
        washer.fillSteam(400, false);
        for (int i = 0; i < 80; i++) washer.work();
        furnace.ports.insertItem(0, washer.ports.extractItem(2, 1, false), false);
        FrontierTest.cycle(furnace, 60);
        roller.ports.insertItem(0, furnace.ports.extractItem(2, 1, false), false);
        roller.fillSteam(200, false);
        for (int i = 0; i < 40; i++) roller.work();
        t.assertTrue(
                roller.stack(2).is(item("silicon_wafer"))
                        && roller.stack(2).getCount() == 4
                        && washer.boiler.water == 0,
                "Silicon line");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void fieldFeature(GameTestHelper t) {
        var w = t.getLevel();
        var registry =
                w.registryAccess()
                        .registryOrThrow(
                                net.minecraft.core.registries.Registries.CONFIGURED_FEATURE);
        var feature = registry.get(id("oil_deposit"));
        t.assertTrue(
                feature != null
                        && feature.place(
                                w, w.getChunkSource().getGenerator(), w.random, t.absolutePos(P)),
                "Oil feature");
        var f = OilField.find(w, t.absolutePos(P.above()), 0);
        t.assertTrue(f != null && f.debit() && f.remaining == 999500, "Field not indexed");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void universalStorage(GameTestHelper t) {
        var u = put(t, P, VAULT);
        var a = new FluidStack(Fluids.WATER, 1000000);
        var b = new FluidStack(Fluids.LAVA, 40000);
        t.assertTrue(
                u.plant.fill(a, SIMULATE) == 1000000 && u.plant.total() == 0, "Simulation mutated");
        u.plant.fill(a, EXECUTE);
        t.assertTrue(
                u.plant.fill(b, EXECUTE) == 24000 && u.plant.amount(0) == 1000000,
                "Shared capacity");
        u.load(u.saveWithoutMetadata());
        t.assertTrue(
                u.plant.drain(b, EXECUTE).getAmount() == 24000 && u.plant.total() == 1000000,
                "Saved compartments");
        var bank = put(t, P.east(), BANK);
        t.assertTrue(
                bank.plant.fill(a, EXECUTE) == 320000
                        && bank.plant.drain(a, EXECUTE).getAmount() == 320000,
                "Ten cells");
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void fuels(GameTestHelper t) {
        var gas = put(t, P, PETROL);
        var diesel = put(t, P.east(), DIESEL_ENGINE);
        for (var f :
                new ProcessFluid[] {
                    GASOLINE, PERFORMANCE_GAS_FUEL, DIESEL, PERFORMANCE_DIESEL_FUEL
                }) {
            var u = f == GASOLINE || f == PERFORMANCE_GAS_FUEL ? gas : diesel;
            t.assertTrue(
                    (u == gas ? diesel : gas).plant.fill(stack(f, 10), SIMULATE) == 0,
                    "Wrong family");
            u.plant.credit = 0;
            u.power.energy = 0;
            u.plant.fill(stack(f, 1000), EXECUTE);
            for (int i = 0; i < 101; i++) {
                if (i == 17) u.load(u.saveWithoutMetadata());
                t.assertTrue(u.plant.engine() == 1, "Engine stalled");
            }
            t.assertTrue(
                    u.power.energy == 101 * u.power.limit
                            && u.plant.credit + u.power.energy + u.plant.amount(0) * f.unitsPerMb()
                                    == PowerGrid.units(f.joules),
                    "Fuel accounting " + f);
            u.plant.cells[0] = FluidStack.EMPTY;
        }
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void additive(GameTestHelper t) {
        var c = put(t, P, CHEM);
        var b = put(t, P.east(2), BLENDER);
        for (int mode = 0; mode < 2; mode++) {
            c.plant.mode = b.plant.mode = mode;
            c.plant.fill(stack(CHEMICAL_FEEDSTOCK, 200), EXECUTE);
            FrontierTest.feed(c, 0, "fuel_catalyst", 1);
            FrontierTest.feed(c, 1, mode == 0 ? "plastic" : "synthetic_rubber", 1);
            FrontierTest.cycle(c, 40);
            b.plant.fill(stack(mode == 0 ? GASOLINE : DIESEL, 900), EXECUTE);
            b.plant.fill(stack(CHEMICAL_FEEDSTOCK, 100), EXECUTE);
            b.work();
            t.assertTrue(b.status == 0 && b.plant.total() == 1000, "Upgraded without additive");
            b.ports.insertItem(0, c.ports.extractItem(2, 2, false), false);
            FrontierTest.cycle(b, 200);
            t.assertTrue(
                    b.stack(0).getCount() == 1
                            && b.plant
                                            .drain(
                                                    stack(
                                                            mode == 0
                                                                    ? PERFORMANCE_GAS_FUEL
                                                                    : PERFORMANCE_DIESEL_FUEL,
                                                            1000),
                                                    EXECUTE)
                                            .getAmount()
                                    == 1000,
                    "Blend");
            b.slots.setStackInSlot(0, ItemStack.EMPTY);
        }
        t.succeed();
    }

    @GameTest(template = "empty")
    public static void electrolysis(GameTestHelper t) {
        var pump = put(t, P, PUMP_E);
        t.setBlock(P.below(), Blocks.WATER);
        var s = put(t, P.east(), SPLITTER);
        FrontierTest.cycle(pump, 5);
        t.assertTrue(s.plant.amount(0) == 1000, "Pump rate");
        s.plant.produce(2, OXYGEN, 7500);
        s.work();
        t.assertTrue(s.status == 3 && s.plant.amount(0) == 1000, "Full oxygen");
        s.plant.drain(stack(OXYGEN, 7500), EXECUTE);
        s.work();
        t.assertTrue(s.status == 10 && s.cycle.progress == 0, "No electricity");
        FrontierTest.cycle(s, 600);
        t.assertTrue(
                s.plant.amount(0) == 0 && s.plant.amount(1) == 2000 && s.plant.amount(2) == 1000,
                "Gas accounting");
        t.succeed();
    }
}
