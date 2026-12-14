package dusttostars;

import net.minecraft.nbt.*;
import net.minecraftforge.fluids.*;
import net.minecraftforge.fluids.capability.*;

import java.util.*;

/** Ten independent compartments. A fluid and its optional Forge tag form the key. */
final class FluidBank {
    static final int SLOTS = 10, SMALL = 32000, SHARED = 1024000;
    final FluidStack[] slots = new FluidStack[SLOTS];
    int used, revision;
    private final Plant owner;
    boolean export;

    FluidBank(Plant owner) {
        this.owner = owner;
    }

    boolean large() {
        return Fabrication.TANK.equals(owner.id());
    }

    int index(Fluid f, NBTTagCompound tag) {
        int empty = -1;
        for (int i = 0; i < SLOTS; i++) {
            FluidStack a = slots[i];
            if (a == null) {
                if (empty < 0) empty = i;
            } else if (a.getFluid() == f && Objects.equals(tag, a.tag)) return i;
        }
        return empty;
    }

    int room(int i) {
        return i < 0
                ? 0
                : large() ? SHARED - used : SMALL - (slots[i] == null ? 0 : slots[i].amount);
    }

    int amount(Fluid f) {
        int i = index(f, null);
        return i < 0 || slots[i] == null ? 0 : slots[i].amount;
    }

    int add(Fluid f, NBTTagCompound tag, int n, boolean commit) {
        if (f == null || n <= 0 || FluidRegistry.getFluid(f.getName()) != f) return 0;
        int i = index(f, tag);
        int accepted = Math.min(n, room(i));
        if (commit && accepted > 0) {
            if (slots[i] == null)
                slots[i] = new FluidStack(f, accepted, tag == null ? null : tag.copy());
            else slots[i].amount += accepted;
            used += accepted;
            changed();
        }
        return accepted;
    }

    int take(int i, int n) {
        if (i < 0 || n <= 0 || slots[i] == null) return 0;
        int moved = Math.min(n, slots[i].amount);
        slots[i].amount -= moved;
        used -= moved;
        if (slots[i].amount == 0) slots[i] = null;
        changed();
        return moved;
    }

    FluidStack drain(FluidStack wanted, int n, boolean commit) {
        if (n <= 0) return null;
        for (int i = 0; i < SLOTS; i++) {
            FluidStack a = slots[i];
            if (a == null || wanted != null && !wanted.isFluidEqual(a)) continue;
            FluidStack out = a.copy();
            out.amount = Math.min(n, a.amount);
            if (commit) take(i, n);
            return out;
        }
        return null;
    }

    void changed() {
        revision++;
        owner.markDirty();
        owner.indicate();
        if (export && used > 0) owner.wake();
    }

    IFluidTankProperties[] properties() {
        IFluidTankProperties[] props = new IFluidTankProperties[SLOTS];
        for (int i = 0; i < SLOTS; i++) {
            FluidStack a = slots[i];
            props[i] =
                    new FluidTankProperties(
                            a == null ? null : a.copy(), room(i) + (a == null ? 0 : a.amount));
        }
        return props;
    }

    // An exporting tank never receives from another exporter. No circulation or pipe tiles.
    void route(PowerGrid grid) {
        if (!export || used == 0) return;
        int left = 1000;
        for (PipeGraph.Port link : owner.connections()) {
            Plant target = owner.at(link);
            if (target == null || !target.tank() || target.bank().export) continue;
            for (int i = 0; i < SLOTS && left > 0; i++) {
                FluidStack a = slots[i];
                if (a == null) continue;
                left -=
                        take(
                                i,
                                target.bank()
                                        .add(a.getFluid(), a.tag, Math.min(left, a.amount), true));
            }
            if (left == 0 || used == 0) break;
        }
        if (used > 0) grid.retry(owner.getPos());
    }

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean("Export", export);
        for (int i = 0; i < SLOTS; i++)
            if (slots[i] != null) tag.setTag("Slot" + i, slots[i].writeToNBT(new NBTTagCompound()));
        return tag;
    }

    void load(NBTTagCompound tag) {
        used = 0;
        revision++;
        export = tag.getBoolean("Export");
        for (int i = 0; i < SLOTS; i++) {
            FluidStack a = FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("Slot" + i));
            slots[i] = a != null && a.amount > 0 ? a : null;
            if (slots[i] != null) used += a.amount;
        }
    }
}
