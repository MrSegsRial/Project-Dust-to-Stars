package dusttostars;

import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

final class SteamMenu extends AbstractContainerMenu {
    final SteamUnit unit;
    final SimpleContainerData data = new SimpleContainerData(66);
    final int count, base;

    SteamMenu(int id, Inventory inv, SteamUnit u) {
        super(SteamWorks.menu.get(), id);
        unit = u;
        base =
                u.console != null || u.computer != null
                        ? 148
                        : u.plant != null
                                ? 142
                                : u.kind == CRATE
                                        ? 135
                                        : u.kind.quarry() || u.kind == PEBF ? 130 : 106;
        switch (u.kind) {
            case EXTRACTOR,
                    HEATER,
                    REFINERY,
                    PETROL,
                    DIESEL_ENGINE,
                    PUMP_E,
                    SPLITTER,
                    BANK,
                    VAULT -> {}
            case CHEM, POLYMER, BLENDER -> {
                if (u.kind != POLYMER) machine(0, 14, 96);
                if (u.kind == CHEM) machine(1, 34, 96);
                if (u.kind != BLENDER) machine(2, 60, 96);
            }
            case BOILER -> {
                for (int n = 0; n < 3; n++) machine(n, 38 + n * 20, 64);
                machine(3, 135, 64);
            }
            case CRATE -> {
                for (int i = 0; i < 54; i++) machine(i, 18 + i % 9 * 18, 18 + i / 9 * 18);
            }
            case FILTER -> {
                for (int i = 0; i < 9; i++)
                    addSlot(
                            new SlotItemHandler(u.rules, i, 18 + 18 * i, 37) {
                                @Override
                                public boolean mayPickup(Player p) {
                                    return false;
                                }

                                @Override
                                public boolean mayPlace(ItemStack s) {
                                    return false;
                                }
                            });
            }
            case O1, K1, S1 -> {
                for (int i = 0; i < 20; i++) machine(i, 18 + (i % 7) * 18, 56 + (i / 7) * 18);
            }
            case HOST, SERVER -> {
                for (int i = 0; i < 6; i++) machine(i, 19 + 28 * i, 39);
                for (int i = 6; i < u.slots.getSlots(); i++) machine(i, 19 + 28 * (i - 6), 77);
            }
            case BENCH, PARTS, CHIPS -> {
                for (int i = 0; i < 8; i++) machine(i, 17 + i * 18, 72);
                machine(8, 162, 103);
            }
            case LAB -> {
                for (int i = 0; i < 4; i++) {
                    machine(i, 12 + 18 * i, 78);
                    machine(i + 4, 112 + 18 * i, 78);
                }
            }
            case ASSEMBLY, PHOTO, ION, DICE -> {
                for (int i = 0; i < (u.kind == DICE ? 2 : 3); i++) machine(i, 12 + 19 * i, 43);
                for (int i = 0; i < (u.kind == DICE ? 4 : 1); i++) machine(3 + i, 111 + i * 19, 43);
            }
            case TANK, TURBINE, BATTERY, INDUSTRIAL_STORAGE -> {}
            case COAL -> machine(0, 18, 44);
            default -> {
                machine(0, 44, 44);
                if (u.kind.machine == MachineKind.MIXER || u.kind == STEEL || u.kind == ADVANCED)
                    machine(1, 64, 44);
                machine(2, 133, 44);
                if (u.kind == COKE) machine(3, 153, 44);
            }
        }
        count = slots.size();
        for (int i = 0; i < 36; i++)
            addSlot(
                    new Slot(
                            inv,
                            i < 27 ? i + 9 : i - 27,
                            18 + i % 9 * 18,
                            base + (i < 27 ? i / 9 * 18 : 58)));
        addDataSlots(data);
    }

    @Override
    public void setData(int index, int value) {
        super.setData(index, value);
        if (index == 14 && unit.plant != null) unit.plant.mode = value;
        if (index == 14 && unit.console != null) unit.console.selected = value;
        if (index == 14 && unit.kind == ASSEMBLY && value >= 0 && value < Assembly.JOBS.length)
            unit.job = Assembly.JOBS[value];
    }

    private void machine(int i, int x, int y) {
        addSlot(new SlotItemHandler(unit.slots, i, x, y));
    }

    @Override
    public boolean stillValid(Player p) {
        var w = p.level();
        var pos = unit.getBlockPos();
        return !unit.isRemoved()
                && unit.getLevel() == w
                && w.hasChunkAt(pos)
                && w.getBlockEntity(pos) == unit
                && p.distanceToSqr(pos.getCenter()) <= 64;
    }

    @Override
    public void broadcastChanges() {
        if (unit.getLevel() != null && !unit.getLevel().isClientSide) {
            data.set(0, unit.boiler.water);
            data.set(1, unit.cycle.steam);
            data.set(2, unit.boiler.heat);
            data.set(3, unit.kind.kiln() ? unit.kiln.progress : unit.cycle.progress);
            data.set(4, unit.status);
            if (unit.computer != null) {
                var c = unit.computer;
                int i = 47;
                for (int v : new int[] {c.arch, c.cpu, c.gpu, c.ram, c.space, c.read, c.watts}) {
                    data.set(i++, v & 65535);
                    data.set(i++, v >>> 16);
                }
            }
            if (unit.console != null) {
                var c = unit.console;
                data.set(14, c.selected);
                data.set(47, c.step & 65535);
                data.set(48, c.step >>> 16);
                if (unit.kind == LAB) {
                    for (int i = 0; i < 3; i++) {
                        int v = c.points(unit, i);
                        data.set(49 + i * 2, v & 65535);
                        data.set(50 + i * 2, v >>> 16);
                    }
                    data.set(55, c.running);
                    data.set(56, c.percent);
                    for (int i = 0; i < 8; i++)
                        data.set(57 + i, i < c.queue.size() ? c.queue.get(i) : -1);
                    data.set(
                            65,
                            Research.world(unit).known.contains(Research.projects[c.selected].id())
                                    ? 1
                                    : 0);
                } else
                    data.set(65, Research.unlocked(unit, c.recipes[c.selected].output()) ? 1 : 0);
            }
            if (unit.plant != null) {
                var plant = unit.plant;
                data.set(14, plant.mode);
                for (int i = 0; i < plant.cells.length; i++) {
                    var fluid = plant.cells[i];
                    int n = fluid.getAmount(), offset = 17 + i * 3;
                    data.set(
                            offset,
                            fluid.isEmpty()
                                    ? -1
                                    : net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(
                                            fluid.getFluid()));
                    data.set(offset + 1, n & 65535);
                    data.set(offset + 2, n >>> 16);
                }
            }
            if (unit.kind == ASSEMBLY) data.set(14, unit.job.ordinal());
            if (unit.kind.fab()) data.set(14, Fabrication.density(unit));
            if (unit.quarry != null) {
                data.set(15, unit.quarry.cursor & 65535);
                data.set(16, unit.quarry.cursor >>> 16);
            }
            for (int i = 0; i < 3; i++) data.set(5 + i, Math.min(32767, unit.boiler.burn[i]));
            if (unit.power != null) {
                int joules = (int) (unit.power.energy / 20);
                data.set(9, joules & 65535);
                data.set(10, joules >>> 16);
            }
            if (unit.kind == PEBF) {
                unit.structure();
                for (int row = 0; row < 4; row++)
                    data.set(17 + row, BlastShell.layer(unit.casingMask, row));
            }
            if (unit.kind == TANK) {
                data.set(8, unit.structure());
                int n = unit.tank.getFluidAmount();
                data.set(9, n & 65535);
                data.set(10, n >>> 16);
                data.set(
                        11,
                        unit.tank.isEmpty()
                                ? -1
                                : net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(
                                        unit.tank.getFluid().getFluid()));
            }
            data.set(12, unit.receiver ? 1 : 0);
            data.set(13, unit.deny ? 1 : 0);
        }
        super.broadcastChanges();
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (unit.kind != FILTER) {
            super.clicked(index, button, type, player);
            return;
        }
        if (!stillValid(player)
                || type != ClickType.PICKUP
                || index < 0
                || index >= slots.size()
                || player.level().isClientSide) return;
        if (index < count) unit.rules.setStackInSlot(index, ItemStack.EMPTY);
        else {
            ItemStack s = slots.get(index).getItem();
            if (s.isEmpty()) return;
            int free = -1;
            for (int i = 0; i < count; i++) {
                ItemStack a = unit.rules.getStackInSlot(i);
                if (a.is(s.getItem())) return;
                if (a.isEmpty() && free < 0) free = i;
            }
            if (free >= 0) unit.rules.setStackInSlot(free, s.copyWithCount(1));
        }
        unit.setChanged();
        broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player p, int id) {
        if (!stillValid(p) || p.level().isClientSide) return false;
        if (unit.console != null) {
            boolean ok = unit.console.button(unit, id);
            broadcastChanges();
            return ok;
        }
        if (unit.plant != null && unit.plant.modes() > 1 && id == 0 && unit.cycle.progress == 0) {
            unit.plant.mode = 1 - unit.plant.mode;
            unit.setChanged();
            unit.wake();
            broadcastChanges();
            return true;
        }
        if (unit.kind == ASSEMBLY && (id == 0 || id == 1) && unit.cycle.progress == 0) {
            unit.job =
                    Assembly.JOBS[
                            Math.floorMod(
                                    unit.job.ordinal() + (id == 0 ? 1 : -1), Assembly.JOBS.length)];
            unit.setChanged();
            unit.wake();
            broadcastChanges();
            return true;
        }
        if (unit.kind == PHOTO && id == 0 && unit.cycle.progress == 0) {
            unit.density = unit.density % 4 + 1;
            unit.setChanged();
            unit.wake();
            broadcastChanges();
            return true;
        }
        if (unit.kind != FILTER) return false;
        if (id == 0 && unit.stack(0).isEmpty()) unit.receiver = !unit.receiver;
        else if (id == 1) unit.deny = !unit.deny;
        else if (id == 2) for (int i = 0; i < 9; i++) unit.rules.setStackInSlot(i, ItemStack.EMPTY);
        else return false;
        unit.setChanged();
        if (!unit.receiver) unit.wake();
        broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        if (i < 0 || i >= slots.size() || unit.kind == FILTER || count == 0) return ItemStack.EMPTY;
        Slot slot = slots.get(i);
        ItemStack stack = slot.getItem(), old = stack.copy();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        if (i < count) {
            if (!moveItemStackTo(stack, count, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            // Never merge a player's stack into an output slot.
            boolean moved = false;
            for (int j = 0; j < count && !stack.isEmpty(); j++)
                if (slots.get(j).mayPlace(stack)) moved |= moveItemStackTo(stack, j, j + 1, false);
            if (!moved) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(p, stack);
        unit.setChanged();
        unit.wake();
        return old;
    }
}
