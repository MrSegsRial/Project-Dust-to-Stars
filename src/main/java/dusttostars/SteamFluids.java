package dusttostars;

import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

final class SteamFluids implements IFluidHandler {
    final SteamUnit unit;

    SteamFluids(SteamUnit u) {
        unit = u;
    }

    @Override
    public int getTanks() {
        return unit.kind.water() && unit.kind != E_WASHER ? 2 : 1;
    }

    @Override
    public FluidStack getFluidInTank(int i) {
        if (unit.kind == TANK) return unit.tank.getFluid().copy();
        return i == 1 || unit.kind == E_WASHER
                ? new FluidStack(Fluids.WATER, unit.boiler.water)
                : new FluidStack(SteamWorks.steam.get(), unit.cycle.steam);
    }

    @Override
    public int getTankCapacity(int i) {
        if (unit.kind == TANK) return unit.structure() > 0 ? unit.tank.getCapacity() : 0;
        return i == 1 || unit.kind == E_WASHER ? unit.waterCapacity() : unit.capacity();
    }

    @Override
    public boolean isFluidValid(int i, FluidStack s) {
        if (unit.kind == TANK) return unit.tank.isEmpty() || unit.tank.getFluid().isFluidEqual(s);
        return !s.hasTag()
                && (i == 1 || unit.kind == E_WASHER
                        ? unit.kind.water() && s.getFluid() == Fluids.WATER
                        : s.getFluid() == SteamWorks.steam.get());
    }

    @Override
    public int fill(FluidStack s, FluidAction action) {
        if (unit.isRemoved()
                || s.isEmpty()
                || unit.getLevel() == null
                || unit.getLevel().isClientSide) return 0;
        if (unit.kind == TANK) return unit.structure() == 0 ? 0 : unit.tank.fill(s, action);
        if (s.hasTag()) return 0;
        if (s.getFluid() == Fluids.WATER) return unit.fillWater(s.getAmount(), action.simulate());
        return s.getFluid() == SteamWorks.steam.get()
                ? unit.fillSteam(s.getAmount(), action.simulate())
                : 0;
    }

    @Override
    public FluidStack drain(FluidStack s, FluidAction a) {
        if (s.isEmpty() || !s.isFluidEqual(getFluidInTank(0))) return FluidStack.EMPTY;
        return drain(s.getAmount(), a);
    }

    @Override
    public FluidStack drain(int n, FluidAction a) {
        if (n <= 0 || unit.isRemoved() || unit.getLevel() == null || unit.getLevel().isClientSide)
            return FluidStack.EMPTY;
        if (unit.kind == TANK)
            return unit.structure() == 0 ? FluidStack.EMPTY : unit.tank.drain(n, a);
        if (unit.kind != BOILER) return FluidStack.EMPTY;
        return new FluidStack(
                SteamWorks.steam.get(),
                a.simulate() ? Math.min(n, unit.cycle.steam) : unit.removeSteam(n));
    }
}
