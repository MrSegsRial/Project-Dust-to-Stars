package dusttostars;

import static dusttostars.DustToStars.item;
import static dusttostars.ProcessFluid.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.Arrays;

/**
 * Fixed process ports and dynamically assigned storage compartments share the same Forge interface.
 */
final class Plant implements IFluidHandler {
    final SteamUnit unit;
    final SteamWorks.Kind kind;
    final FluidStack[] cells;
    final int firstOutput;
    int mode;
    long credit, nextTransfer;
    OilField field;
    int nextCell;

    Plant(SteamUnit owner) {
        unit = owner;
        kind = owner.kind;
        cells =
                new FluidStack
                        [switch (kind) {
                            case BANK, VAULT -> 10;
                            case REFINERY, BLENDER -> 4;
                            case SPLITTER -> 3;
                            case HEATER -> 2;
                            default -> 1;
                        }];
        Arrays.fill(cells, FluidStack.EMPTY);
        firstOutput =
                switch (kind) {
                    case BANK, VAULT, EXTRACTOR, PUMP_E -> 0;
                    case BLENDER -> 3;
                    default -> 1;
                };
    }

    int duration() {
        return switch (kind) {
            case REFINERY, HEATER -> 100;
            case BLENDER -> 200;
            case SPLITTER -> 600;
            default -> 40;
        };
    }

    int modes() {
        return kind.reservoir() || kind.engine() || kind.chemistry() ? 2 : 1;
    }

    void save(CompoundTag n) {
        n.putInt("Mode", mode);
        n.putLong("Credit", credit);
        for (int i = 0; i < cells.length; i++)
            if (!cells[i].isEmpty()) n.put("Cell" + i, cells[i].writeToNBT(new CompoundTag()));
    }

    void load(CompoundTag n) {
        mode = Math.floorMod(n.getInt("Mode"), modes());
        credit = Math.max(0, n.getLong("Credit"));
        field = null;
        for (int i = 0; i < cells.length; i++)
            cells[i] =
                    n.contains("Cell" + i)
                            ? FluidStack.loadFluidStackFromNBT(n.getCompound("Cell" + i))
                            : FluidStack.EMPTY;
    }

    int amount(int i) {
        return cells[i].getAmount();
    }

    int total() {
        int n = 0;
        for (var s : cells) n += s.getAmount();
        return n;
    }

    public int getTanks() {
        return cells.length;
    }

    public FluidStack getFluidInTank(int i) {
        return cells[i].copy();
    }

    public int getTankCapacity(int i) {
        return switch (kind) {
            case BANK -> 32000;
            case VAULT -> 1024000;
            case DIESEL_ENGINE -> 12000;
            default -> 8000;
        };
    }

    public boolean isFluidValid(int i, FluidStack s) {
        if (i < 0
                || i >= cells.length
                || s.isEmpty()
                || !cells[i].isEmpty() && !cells[i].isFluidEqual(s)) return false;
        if (kind.reservoir()) return true;
        if (i >= firstOutput || s.hasTag()) return false;
        var f = s.getFluid();
        return switch (kind) {
            case HEATER -> f == CRUDE_OIL.fluid();
            case REFINERY -> f == HEATED_CRUDE_OIL.fluid();
            case POLYMER, CHEM -> f == CHEMICAL_FEEDSTOCK.fluid();
            case BLENDER -> i == 0
                    ? f == CHEMICAL_FEEDSTOCK.fluid()
                    : i == mode + 1 && f == (mode == 0 ? GASOLINE : DIESEL).fluid();
            case SPLITTER -> f == Fluids.WATER;
            case PETROL -> mode == 0 && f == GASOLINE.fluid() || f == PERFORMANCE_GAS_FUEL.fluid();
            case DIESEL_ENGINE -> mode == 0 && f == DIESEL.fluid()
                    || f == PERFORMANCE_DIESEL_FUEL.fluid();
            default -> false;
        };
    }

    private void add(int i, FluidStack s, int n) {
        if (cells[i].isEmpty()) cells[i] = new FluidStack(s, n);
        else cells[i].grow(n);
    }

    private void take(int i, int n) {
        if (n == amount(i)) cells[i] = FluidStack.EMPTY;
        else cells[i].shrink(n);
    }

    private void changed() {
        unit.setChanged();
        if (!kind.reservoir() || mode == 1) unit.wake();
    }

    public int fill(FluidStack s, FluidAction action) {
        if (unit.isRemoved()
                || s.isEmpty()
                || unit.getLevel() == null
                || unit.getLevel().isClientSide) return 0;
        int left = s.getAmount();
        if (kind == VAULT) left = Math.min(left, 1024000 - total());
        int start = left;
        for (int pass = 0; pass < 2 && left > 0; pass++)
            for (int i = 0; i < cells.length && left > 0; i++) {
                if (cells[i].isEmpty() != (pass == 1) || !isFluidValid(i, s)) continue;
                int n = Math.min(left, getTankCapacity(i) - amount(i));
                if (n <= 0) continue;
                if (action.execute()) add(i, s, n);
                left -= n;
            }
        if (start != left && action.execute()) changed();
        return start - left;
    }

    public FluidStack drain(int n, FluidAction a) {
        if (n <= 0) return FluidStack.EMPTY;
        for (int i = firstOutput; i < cells.length; i++)
            if (!cells[i].isEmpty()) return drain(new FluidStack(cells[i], n), a);
        return FluidStack.EMPTY;
    }

    public FluidStack drain(FluidStack s, FluidAction a) {
        if (s.isEmpty()
                || unit.isRemoved()
                || unit.getLevel() == null
                || unit.getLevel().isClientSide) return FluidStack.EMPTY;
        int left = s.getAmount();
        for (int i = firstOutput; i < cells.length && left > 0; i++)
            if (cells[i].isFluidEqual(s)) {
                int n = Math.min(left, amount(i));
                if (a.execute()) take(i, n);
                left -= n;
            }
        if (left == s.getAmount()) return FluidStack.EMPTY;
        if (a.execute()) changed();
        return new FluidStack(s, s.getAmount() - left);
    }

    // Producers serve processors before passive storage. Sending tanks never feed each other.
    int send(FluidStack stack, int limit, FluidAction action) {
        int left = limit;
        var ports = SteamRoutes.ports(unit);
        for (int pass = 0; pass < 2; pass++)
            for (var port : ports) {
                var target = SteamRoutes.unit(unit.getLevel(), port.pos());
                if (target == null
                        || target.plant == null
                        || target.kind.reservoir() != (pass == 1)
                        || target.kind.reservoir() && target.plant.mode == 1) continue;
                left -= target.plant.fill(new FluidStack(stack, left), action);
                if (left == 0) return limit;
            }
        return limit - left;
    }

    void export() {
        int budget = 1000;
        int count = cells.length - firstOutput;
        for (int offset = 0; offset < count && budget > 0; offset++) {
            int i = firstOutput + (offset + nextCell) % count;
            if (!cells[i].isEmpty()) {
                int sent = send(cells[i], Math.min(amount(i), budget), FluidAction.EXECUTE);
                if (sent > 0) {
                    take(i, sent);
                    budget -= sent;
                    unit.setChanged();
                }
            }
        }
        if (count > 1) nextCell = (nextCell + 1) % count;
    }

    boolean valid(int slot, ItemStack s) {
        if (kind == BLENDER) return slot == 0 && s.is(item(mode == 0 ? "aether_g" : "flux_d"));
        return kind == CHEM
                && (slot == 0 && s.is(item("fuel_catalyst"))
                        || slot == 1 && s.is(item(mode == 0 ? "plastic" : "synthetic_rubber")));
    }

    int delay() {
        if (kind.reservoir()) return mode == 0 || total() == 0 ? 0 : 10;
        if (kind.engine() && unit.power.energy > 0 && unit.status != 1) return 0;
        if (unit.status == 1) return 1;
        if (kind.engine() && unit.status == 2) return 0;
        if (unit.status == 0
                || unit.status == 17
                || unit.status == 19
                || unit.status == 3 && (kind == POLYMER || kind == CHEM)) {
            for (int i = firstOutput; i < cells.length; i++) if (!cells[i].isEmpty()) return 10;
            return 0;
        }
        return 10;
    }

    int engine() {
        var p = unit.power;
        int state = 11;
        if (p.capacity - p.energy >= p.limit) {
            if (credit < p.limit && !cells[0].isEmpty()) {
                var basic = kind == PETROL ? GASOLINE : DIESEL;
                var premium = kind == PETROL ? PERFORMANCE_GAS_FUEL : PERFORMANCE_DIESEL_FUEL;
                long rate = (cells[0].getFluid() == basic.fluid() ? basic : premium).unitsPerMb();
                int n = (int) Math.min(amount(0), (p.limit - credit + rate - 1) / rate);
                credit += n * rate;
                take(0, n);
                unit.setChanged();
            }
            if (credit >= p.limit) {
                credit -= p.limit;
                p.energy += p.limit;
                unit.setChanged();
                state = 1;
            } else state = 2;
        }
        if (p.energy > 0) PowerGrid.grid(unit.getLevel()).pending.add(unit.getBlockPos());
        return state;
    }

    int pump(ServerLevel world) {
        var below = unit.getBlockPos().below();
        if (!world.getFluidState(below).isSourceOfType(Fluids.WATER)) return 4;
        var water = new FluidStack(Fluids.WATER, 200);
        int n = send(water, 200, FluidAction.SIMULATE);
        if (n == 0) return 3;
        if (!unit.charged()) return 10;
        send(water, n, FluidAction.EXECUTE);
        unit.power.energy -= unit.power.limit;
        unit.setChanged();
        return 1;
    }

    int tick(ServerLevel world) {
        if (kind.engine()) return engine();
        if (kind == PUMP_E) return pump(world);
        if ((!kind.reservoir() || mode == 1) && world.getGameTime() >= nextTransfer) {
            export();
            nextTransfer = world.getGameTime() + 10;
        }
        if (kind.reservoir()) return 18;
        int needed = 1000;
        ItemStack product = ItemStack.EMPTY;
        switch (kind) {
            case EXTRACTOR -> {
                if (amount(0) > 7500) return 3;
                if (field == null
                        || field.isRemoved()
                        || field.remaining < 500
                        || world.getBlockEntity(field.getBlockPos()) != field)
                    field = OilField.find(world, unit.getBlockPos(), 0);
                if (field == null) return 19;
            }
            case HEATER -> {
                if (amount(1) > 7000) return 3;
            }
            case REFINERY -> {
                if (amount(1) > 7600 || amount(2) > 7650 || amount(3) > 7750) return 3;
            }
            case SPLITTER -> {
                if (amount(1) > 6000 || amount(2) > 7000) return 3;
            }
            case POLYMER, CHEM -> {
                needed = 200;
                if (kind == CHEM && (!valid(0, unit.stack(0)) || !valid(1, unit.stack(1))))
                    return 0;
                product =
                        new ItemStack(
                                item(
                                        kind == CHEM
                                                ? (mode == 0 ? "aether_g" : "flux_d")
                                                : (mode == 0 ? "plastic" : "synthetic_rubber")),
                                kind == CHEM ? 2 : 4);
                if (!unit.fits(2, product)) return 3;
            }
            case BLENDER -> {
                needed = 100;
                if (!valid(0, unit.stack(0))) return 0;
                if (amount(1 + mode) < 900) return 17;
                if (amount(3) > 7000
                        || amount(3) > 0
                                && cells[3].getFluid()
                                        != (mode == 0
                                                        ? PERFORMANCE_GAS_FUEL
                                                        : PERFORMANCE_DIESEL_FUEL)
                                                .fluid()) return 3;
            }
            default -> throw new IllegalStateException();
        }
        if (kind != EXTRACTOR && amount(0) < needed) return 17;
        if (!unit.charged()) return 10;
        unit.power.energy -= unit.power.limit;
        unit.setChanged();
        if (++unit.cycle.progress < duration()) return 1;
        unit.cycle.progress = 0;
        if (kind != EXTRACTOR) take(0, needed);
        switch (kind) {
            case EXTRACTOR -> {
                if (field.debit()) produce(0, CRUDE_OIL, 500);
            }
            case HEATER -> produce(1, HEATED_CRUDE_OIL, 1000);
            case REFINERY -> {
                produce(1, GASOLINE, 400);
                produce(2, DIESEL, 350);
                produce(3, CHEMICAL_FEEDSTOCK, 250);
            }
            case SPLITTER -> {
                produce(1, HYDROGEN, 2000);
                produce(2, OXYGEN, 1000);
            }
            case POLYMER, CHEM -> {
                if (kind == CHEM) {
                    unit.slots.extractItem(0, 1, false);
                    unit.slots.extractItem(1, 1, false);
                }
                unit.add(2, product);
            }
            case BLENDER -> {
                take(mode + 1, 900);
                unit.slots.extractItem(0, 1, false);
                produce(3, mode == 0 ? PERFORMANCE_GAS_FUEL : PERFORMANCE_DIESEL_FUEL, 1000);
            }
            default -> throw new IllegalStateException();
        }
        return 1;
    }

    void produce(int i, ProcessFluid f, int n) {
        add(i, new FluidStack(f.fluid(), n), n);
    }
}
