package dusttostars;

import net.minecraft.world.level.material.*;
import net.minecraftforge.fluids.*;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

enum ProcessFluid {
    CRUDE_OIL(0x76503a),
    HEATED_CRUDE_OIL(0xf47334),
    GASOLINE(0xf3bd54, 60000),
    DIESEL(0xb4c95a, 150000),
    CHEMICAL_FEEDSTOCK(0x44cbbe),
    PERFORMANCE_GAS_FUEL(0xf494cb, 90000),
    PERFORMANCE_DIESEL_FUEL(0xaba2fa, 225000),
    HYDROGEN(0x69dafa),
    OXYGEN(0x9cafe9);
    final int joules, tint;
    RegistryObject<FluidType> type;
    RegistryObject<FlowingFluid> source, flow;

    ProcessFluid(int rgb) {
        this(rgb, 0);
    }

    ProcessFluid(int rgb, int energy) {
        tint = rgb | 0xff000000;
        joules = energy;
    }

    static void register() {
        for (var f : values()) {
            String key = f.name().toLowerCase(Locale.ROOT);
            f.type =
                    SteamWorks.types.register(
                            key,
                            () ->
                                    new SteamType(
                                            key,
                                            f.tint,
                                            f == HYDROGEN || f == OXYGEN ? -100 : 1000));
            f.source =
                    SteamWorks.fluids.register(
                            key, () -> new ForgeFlowingFluid.Source(f.properties()));
            f.flow =
                    SteamWorks.fluids.register(
                            "flowing_" + key, () -> new ForgeFlowingFluid.Flowing(f.properties()));
        }
    }

    ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(type, source, flow);
    }

    Fluid fluid() {
        return source.get();
    }

    long unitsPerMb() {
        return PowerGrid.units(joules) / 1000;
    }
}
