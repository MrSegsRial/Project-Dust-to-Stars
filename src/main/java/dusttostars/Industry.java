package dusttostars;

import static dusttostars.Petroleum.*;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.*;

/** A batch commits inputs and outputs together, after the last paid tick. */
final class Industry {
    static final int WATER = 16000, STEAM = 24000;

    static final class Batch {
        final int ticks;
        final String gate, ingredient;
        final int[] from, to;

        Batch(int ticks, String gate, String ingredient, int[] from, int... to) {
            this.ticks = ticks;
            this.gate = gate;
            this.ingredient = ingredient;
            this.from = from;
            this.to = to;
        }

        boolean accepts(ItemStack s) {
            return ingredient != null && !s.isEmpty() && s.getItem() == Journal.item(ingredient);
        }
    }

    static final Batch heat = new Batch(140, "thermal", null, new int[] {CRUDE, 1000}, HOT, 1000),
            tower = new Batch(100, "thermal", null, new int[] {CRUDE, 1000}, HOT, 1000),
            refine =
                    new Batch(
                            100,
                            "refining",
                            null,
                            new int[] {HOT, 1000},
                            GAS,
                            400,
                            DIESEL,
                            350,
                            FEED,
                            250);
    static final Batch[] mixes = {
        new Batch(200, "performance", "aether_g", new int[] {GAS, 900, FEED, 100}, PLUS, 1000),
        new Batch(200, "performance", "flux_d", new int[] {DIESEL, 900, FEED, 100}, HEAVY, 1000)
    };

    static Batch recipe(Plant t) {
        switch (t.id()) {
            case BOILER:
                return t.selected == 1 ? heat : null;
            case TOWER:
                return tower;
            case REFINERY:
                return refine;
            case MIXER:
                return mixes[Math.floorMod(t.selected, mixes.length)];
            default:
                return null;
        }
    }

    static boolean tick(Plant t, PowerGrid grid) {
        World w = t.getWorld();
        BlockPos p = t.getPos();
        t.stop = 0;
        if (t.id().equals(PUMP)) {
            if (!waterSource(w, p)) return stall(t, 12);
            if (water(w, p, 200, false) == 0) return stall(t, 13);
            if (!t.powerJob(grid)) {
                t.stop = 3;
                return false;
            }
            t.progress = 0;
            t.flow = water(w, p, 200, true);
            return true;
        }
        boolean boiler = t.id().equals(BOILER);
        if (boiler && t.vapor > 0 && (w.getTotalWorldTime() % 10 == 0 || t.vapor > STEAM - 60)) {
            int sent =
                    SteamRoute.send(
                            FactoryWorld.routes(w, p, PipeGraph.Use.STORE),
                            t.vapor,
                            (q, n) -> {
                                if (!w.isBlockLoaded(q)) return 0;
                                TileEntity target = w.getTileEntity(q);
                                if (!(target instanceof SteamTank.TankTile)) return 0;
                                return ((SteamTank.TankTile) target)
                                        .tank.fill(
                                                new FluidStack(FluidRegistry.getFluid("steam"), n),
                                                true);
                            });
            if (sent > 0) {
                t.vapor -= sent;
                t.markDirty();
            }
        }
        Batch b = recipe(t);
        if (boiler && t.fluids[HOT] > 0) t.store(HOT);
        if (b == null) {
            if (t.vapor > STEAM - 60) return stall(t, 7);
            if (t.water < 6) {
                for (PipeGraph.Port port : FactoryWorld.routes(w, p, PipeGraph.Use.WATER)) {
                    Plant tank = t.at(port);
                    if (tank == null || !tank.storageReady() || !tank.tank() || tank.water <= 0)
                        continue;
                    int n = Math.min(tank.water, 1200 - t.water);
                    tank.water -= n;
                    t.water += n;
                    tank.markDirty();
                    tank.indicate();
                    t.markDirty();
                    if (t.water >= 1200) break;
                }
            }
            if (t.water < 6) return stall(t, 4);
            if (!fire(t, 6000)) return stall(t, t.stop == 2 ? 2 : 8);
            t.water -= 6;
            t.vapor += 60;
            t.active(true);
            t.markDirty();
            return true;
        }
        if (!t.allowedTechnology(b.gate)) return stall(t, 14);
        for (int i = 0; i < b.to.length; i += 2) {
            int c = b.to[i];
            if (t.fluids[c] > 0 && (t.progress == 0 || w.getTotalWorldTime() % 20 == 0)) t.store(c);
            if (t.fluids[c] + b.to[i + 1] > 8000) return stall(t, 7);
        }
        if (b.ingredient != null && !b.accepts(t.slots.getStackInSlot(0))) return stall(t, 1);
        for (int i = 0; i < b.from.length; i += 2) {
            int c = b.from[i], qty = b.from[i + 1];
            t.pull(c, qty);
            if (t.intake[c] < qty) return stall(t, 6);
        }
        if (boiler) {
            if (!fire(t, 800)) return stall(t, t.stop == 2 ? 2 : 8);
            t.active(true);
            t.progress++;
            t.markDirty();
        } else if (!t.powerJob(grid)) {
            t.stop = 3;
            return false;
        }
        if (t.progress >= b.ticks) {
            for (int i = 0; i < b.from.length; i += 2) t.intake[b.from[i]] -= b.from[i + 1];
            for (int i = 0; i < b.to.length; i += 2) t.fluids[b.to[i]] += b.to[i + 1];
            if (b.ingredient != null) t.slots.extractItem(0, 1, false);
            t.progress = 0;
            t.markDirty();
        }
        return true;
    }

    static boolean stall(Plant t, int reason) {
        t.stop = reason;
        t.flow = 0;
        return t.waitForInput();
    }

    static int burnTime(ItemStack s) {
        if (s.isEmpty()) return 0;
        return s.getItem() == Journal.item("coke") ? 3200 : TileEntityFurnace.getItemBurnTime(s);
    }

    static boolean fire(Plant t, int cost) {
        if (t.credit < cost) {
            ItemStack s = t.slots.getStackInSlot(0);
            int ticks = burnTime(s);
            if (ticks > 0) {
                ItemStack empty = s.getItem().getContainerItem(s);
                if (!empty.isEmpty() && !t.slots.getStackInSlot(8).isEmpty()) {
                    t.stop = 2;
                    return false;
                }
                t.slots.extractItem(0, 1, false);
                if (!empty.isEmpty()) t.slots.setStackInSlot(8, empty);
                t.credit += ticks * 400L;
                t.fuelChannel = -1;
                t.markDirty();
            }
        }
        return t.burn(cost);
    }

    static boolean waterSource(World w, BlockPos p) {
        BlockPos q = p.down();
        return w.isBlockLoaded(q)
                && w.getBlockState(q).getBlock() == Blocks.WATER
                && w.getBlockState(q).getValue(net.minecraft.block.BlockLiquid.LEVEL) == 0;
    }

    static int water(World w, BlockPos p, int amount, boolean commit) {
        int left = amount;
        for (PipeGraph.Port port : FactoryWorld.routes(w, p, PipeGraph.Use.WATER)) {
            if (!w.isBlockLoaded(port.pos)) continue;
            TileEntity t = w.getTileEntity(port.pos);
            if (t == null || t.isInvalid()) continue;
            int n;
            if (t instanceof PrimitiveSteamBoiler.BoilerTile) {
                BoilerCycle c = ((PrimitiveSteamBoiler.BoilerTile) t).cycle;
                n = Math.min(left, BoilerCycle.WATER_CAPACITY - c.water);
                if (commit) c.water += n;
            } else if (t instanceof Plant) {
                Plant dest = (Plant) t;
                if (dest.washer()) {
                    n = Math.min(left, 2000 - dest.steam);
                    if (commit) dest.steam += n;
                } else if (dest.tank()) {
                    n = Math.min(left, dest.storageReady() ? dest.remaining(-1) : 0);
                    if (commit && n > 0) {
                        dest.water += n;
                        dest.indicate();
                    }
                } else if (dest.id().equals(BOILER) || dest.id().equals(Fabrication.GAS)) {
                    n = Math.min(left, WATER - dest.water);
                    if (commit) dest.water += n;
                } else continue;
                if (commit && n > 0 && !dest.tank()) dest.wake();
            } else if (t instanceof SteamMachine.MachineTile) {
                SteamMachine.MachineTile dest = (SteamMachine.MachineTile) t;
                n = Math.min(left, 2000 - dest.water);
                if (commit) dest.water += n;
            } else continue;
            if (commit && n > 0) t.markDirty();
            left -= n;
            if (left <= 0) break;
        }
        return amount - left;
    }
}
