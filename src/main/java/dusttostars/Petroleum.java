package dusttostars;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.*;

import java.util.*;

/**
 * The first three indices are the v0.2.4-6 save format. Industrial fuel and gasoline have identical
 * energy.
 */
final class Petroleum {
    static final int CRUDE = 0,
            GAS = 1,
            FEED = 2,
            HOT = 3,
            DIESEL = 4,
            PLUS = 5,
            HEAVY = 6,
            HYDROGEN = 7,
            OXYGEN = 8,
            COUNT = 9;
    static final String[] names = {
        "Crude Oil",
        "Gasoline",
        "Chemical Feedstock",
        "Heated Crude Oil",
        "Diesel",
        "Performance Gas Fuel",
        "Performance Diesel Fuel",
        "Hydrogen",
        "Oxygen"
    };
    static final int[] colors = {
        0x76503a, 0xf3bd54, 0x44cbbe, 0xf47334, 0xb4c95a, 0xf494cb, 0xaba2fa, 0x69dafa, 0x9cafe9
    };
    static final Fluid[] fluids = new Fluid[COUNT];
    static final String A = "crude_oil_generator",
            B = "diesel_generator",
            BOILER = "industrial_boiler",
            PUMP = "industrial_pump",
            TOWER = "heating_tower",
            REFINERY = "oil_refinery",
            MIXER = "chemical_mixer";

    static void register() {
        for (int i = 0; i < COUNT; i++) {
            String key = "dusttostars_" + names[i].toLowerCase(Locale.ROOT).replace(' ', '_');
            if (!FluidRegistry.isFluidRegistered(key))
                FluidRegistry.registerFluid(
                        new Fluid(
                                        key,
                                        new ResourceLocation("blocks/water_still"),
                                        new ResourceLocation("blocks/water_flow"))
                                .setColor(0xff000000 | colors[i]));
            fluids[i] = FluidRegistry.getFluid(key);
        }
    }

    enum Family {
        GASOLINE,
        DIESEL
    }

    enum Fuel {
        PETROL(GAS, 60000, Family.GASOLINE),
        OIL(DIESEL, 150000, Family.DIESEL),
        BOOST(PLUS, 90000, Family.GASOLINE),
        PREMIUM(HEAVY, 225000, Family.DIESEL);
        final int channel, joules;
        final Family family;

        Fuel(int c, int j, Family f) {
            channel = c;
            joules = j;
            family = f;
        }

        boolean accepts(String machine) {
            return BOILER.equals(machine) || (family == Family.GASOLINE ? A : B).equals(machine);
        }

        long units(int mb) {
            return (long) joules * mb * PowerGrid.HZ / 1000;
        }

        String tooltip() {
            return names[channel]
                    + "  /  "
                    + joules
                    + " J per bucket  /  "
                    + (family == Family.GASOLINE ? "01A" : "01B")
                    + " + boiler";
        }
    }

    static final Fuel[] fuels = Fuel.values();

    static Fuel fuel(int c) {
        for (Fuel f : fuels) if (f.channel == c) return f;
        return null;
    }

    static boolean engine(String id) {
        return id.equals(A) || id.equals(B);
    }

    static boolean special(String id) {
        return id.equals(BOILER)
                || id.equals(TOWER)
                || id.equals(PUMP)
                || id.equals(REFINERY)
                || id.equals(MIXER);
    }

    static int watts(String id) {
        switch (id) {
            case Fabrication.PHOTO:
                return 2400;
            case Fabrication.ION:
                return 1800;
            case Fabrication.DICE:
                return 960;
            case Fabrication.GAS:
                return 1600;
            case A:
                return 1200;
            case B:
                return 1800;
            case PUMP:
                return 160;
            case TOWER:
                return 700;
            case REFINERY:
                return 800;
            case MIXER:
                return 640;
            case BOILER:
                return 1; // excluded from electrical routing
            case "coal_generator":
                return 600;
            case "industrial_steam_turbine":
                return 2400;
            case "pebf_01":
                return 3200;
            default:
                return 320;
        }
    }

    // The metal tank bridges the internal, cached channel network to Forge fluid automation.
    static final class Tank implements IFluidHandler {
        final Plant t;

        Tank(Plant t) {
            this.t = t;
        }

        public IFluidTankProperties[] getTankProperties() {
            if (t.id().equals(Fabrication.GAS)) {
                return new IFluidTankProperties[] {
                    water(Industry.WATER, false),
                    new FluidTankProperties(
                            t.fluids[HYDROGEN] == 0
                                    ? null
                                    : new FluidStack(fluids[HYDROGEN], t.fluids[HYDROGEN]),
                            8000,
                            false,
                            true),
                    new FluidTankProperties(
                            t.fluids[OXYGEN] == 0
                                    ? null
                                    : new FluidStack(fluids[OXYGEN], t.fluids[OXYGEN]),
                            8000,
                            false,
                            true)
                };
            }
            if (!t.tank()) {
                java.util.List<IFluidTankProperties> entries = new ArrayList<>();
                for (Fuel f : fuels)
                    if (f.accepts(t.id())) {
                        int level = t.intake[f.channel];
                        entries.add(
                                new FluidTankProperties(
                                        level == 0
                                                ? null
                                                : new FluidStack(fluids[f.channel], level),
                                        t.capacity() - t.fuelVolume() + level,
                                        true,
                                        false));
                    }
                return entries.toArray(new IFluidTankProperties[0]);
            }
            IFluidTankProperties[] a = new IFluidTankProperties[COUNT + 1];
            a[COUNT] = water(t.remaining(-1) + t.water, true);
            for (int i = 0; i < COUNT; i++)
                a[i] =
                        new FluidTankProperties(
                                t.fluids[i] == 0 ? null : new FluidStack(fluids[i], t.fluids[i]),
                                t.remaining(i) + t.fluids[i]);
            return a;
        }

        private IFluidTankProperties water(int cap, boolean drain) {
            return new FluidTankProperties(
                    t.water == 0 ? null : new FluidStack(FluidRegistry.WATER, t.water),
                    cap,
                    true,
                    drain);
        }

        boolean ready() {
            return t.getWorld() != null
                    && !t.getWorld().isRemote
                    && !t.isInvalid()
                    && t.allowed(t.id())
                    && t.storageReady();
        }

        public int fill(FluidStack s, boolean commit) {
            if (!ready() || s == null || s.amount <= 0 || s.tag != null) return 0;
            boolean gas = t.id().equals(Fabrication.GAS);
            if ((gas || t.tank()) && s.getFluid() == FluidRegistry.WATER) {
                int n = Math.min(s.amount, gas ? Industry.WATER - t.water : t.remaining(-1));
                if (commit && n > 0) {
                    t.water += n;
                    t.markDirty();
                    if (gas) t.wake();
                    else t.indicate();
                }
                return n;
            }
            if (gas) return 0;
            for (int i = 0; i < COUNT; i++)
                if (s.getFluid() == fluids[i]) {
                    if (!t.tank()) {
                        Fuel f = fuel(i);
                        if (f == null || !t.acceptsSupply(f)) return 0;
                        int accepted = Math.min(s.amount, t.capacity() - t.fuelVolume());
                        if (commit && accepted > 0) {
                            t.intake[i] += accepted;
                            t.fuelChannel = i;
                            t.markDirty();
                            t.wake();
                        }
                        return accepted;
                    }
                    int n = Math.min(s.amount, t.remaining(i));
                    if (commit && n > 0) {
                        t.fluids[i] += n;
                        t.indicate();
                        t.markDirty();
                    }
                    return n;
                }
            return 0;
        }

        public FluidStack drain(FluidStack s, boolean commit) {
            boolean gas = t.id().equals(Fabrication.GAS);
            if ((!t.tank() && !gas) || !ready() || s == null || s.amount <= 0 || s.tag != null)
                return null;
            if (t.tank() && s.getFluid() == FluidRegistry.WATER && t.water > 0) {
                int n = Math.min(s.amount, t.water);
                if (commit) {
                    t.water -= n;
                    t.markDirty();
                    t.indicate();
                }
                return new FluidStack(FluidRegistry.WATER, n);
            }
            for (int i = 0; i < COUNT; i++)
                if (s.getFluid() == fluids[i] && t.fluids[i] > 0) {
                    int n = Math.min(s.amount, t.fluids[i]);
                    if (commit) {
                        t.fluids[i] -= n;
                        if (gas) t.wake();
                        else t.indicate();
                        t.markDirty();
                    }
                    return new FluidStack(fluids[i], n);
                }
            return null;
        }

        public FluidStack drain(int n, boolean commit) {
            for (int i = 0; i < COUNT; i++)
                if (t.fluids[i] > 0) return drain(new FluidStack(fluids[i], n), commit);
            if (t.tank() && t.water > 0)
                return drain(new FluidStack(FluidRegistry.WATER, n), commit);
            return null;
        }
    }
}
