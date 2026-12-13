package dusttostars;

import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;

import java.util.*;

/** Recipe index is shared by all three stages. A wafer's lot is assigned once at exposure. */
final class Fabrication {
    static final String PHOTO = "primitive_photolithography_machine",
            ION = "primitive_ion_implanter",
            DICE = "wafer_dicer",
            GAS = "electrolysis_plant",
            TANK = "massive_fluid_tank";
    static final int[] CHANCE = {98, 50, 20, 10}, LO = {80, 60, 40, 30}, HI = {100, 75, 70, 60};

    static boolean fab(String id) {
        return PHOTO.equals(id) || ION.equals(id) || DICE.equals(id);
    }

    static boolean panel(String id) {
        return fab(id) || GAS.equals(id) || TANK.equals(id) || id.equals("industrial_fluid_tank");
    }

    static int density(Plant t) {
        if (t.id().equals(PHOTO)) {
            ItemStack mask = t.slots.getStackInSlot(1);
            if (!mask.isEmpty()
                    && mask.getItem().getRegistryName().getPath().startsWith("print_m16_"))
                return 4;
            return Math.floorMod(t.selected, 4) + 1;
        }
        NBTTagCompound tag = t.slots.getStackInSlot(0).getTagCompound();
        return tag == null ? 1 : Math.max(1, Math.min(4, tag.getInteger("Density")));
    }

    static int ticks(Plant t) {
        if (GAS.equals(t.id())) return 600;
        return 99 + density(t);
    }

    static boolean accepts(Plant t, int slot, ItemStack s) {
        for (Electronics.Recipe r : t.recipes())
            if (slot < r.inputs.size() && r.part(slot).getItem() == s.getItem()) return true;
        return false;
    }

    static Electronics.Recipe match(Plant t) {
        int index = t.id().equals(PHOTO) ? 1 : 0;
        ItemStack in = t.slots.getStackInSlot(index);
        if (in.isEmpty()) return null;
        for (Electronics.Recipe r : t.recipes())
            if (r.part(index).getItem() == in.getItem()) return r;
        return null;
    }

    static ItemStack processor(ItemStack item, int density, Random rng) {
        Hardware h = (Hardware) item.getItem();
        int i = density - 1;
        boolean failed = rng.nextInt(100) >= CHANCE[i];
        int q = LO[i] + rng.nextInt(HI[i] - LO[i] + 1);
        h.characterize(item, rng);
        NBTTagCompound tag = item.getSubCompound(Hardware.KEY);
        tag.setBoolean("Defective", failed);
        tag.setInteger("Quality", q);
        tag.setInteger("Density", density);
        tag.setInteger(h.kind == Hardware.Kind.CPU ? "ClockKHz" : "KFLOPS", h.speed * q / 100);
        return item;
    }

    static boolean stop(Plant t, int reason) {
        t.stop = reason;
        return t.waitForInput();
    }

    static boolean tick(Plant t, PowerGrid grid) {
        if (GAS.equals(t.id())) return electrolyze(t, grid);
        boolean photo = PHOTO.equals(t.id()), dice = DICE.equals(t.id());
        Electronics.Recipe r = match(t);
        if (r == null) return stop(t, 1);
        if (!t.allowed(r.output)) return stop(t, 2);
        String model =
                photo
                        ? r.output.substring(8)
                        : dice ? r.output.replace("die_", "") : r.output.substring(11);
        boolean ram = model.startsWith("m16");
        int n = ram ? 4 : density(t);
        ItemStack wafer = t.slots.getStackInSlot(0);
        NBTTagCompound lot = wafer.getTagCompound();
        if (!photo
                && (lot == null
                        || !model.equals(lot.getString("DieModel"))
                        || !lot.hasKey("Lot")
                        || lot.getInteger("Density") != n)) return stop(t, 3);
        for (int i = 0; i < r.inputs.size(); i++) {
            ItemStack have = t.slots.getStackInSlot(i);
            if (have.getItem() != r.part(i).getItem() || have.getCount() < (dice && i == 1 ? n : 1))
                return stop(t, 1);
        }
        int outputs = dice && !ram ? n : 1;
        for (int i = 0; i < outputs; i++)
            if (!t.slots.getStackInSlot(8 - i).isEmpty()) return stop(t, 4);
        t.stop = 5;
        if (!t.powerJob(grid)) return false;
        t.stop = 0;
        if (t.progress < ticks(t)) return true;
        if (photo) {
            lot = new NBTTagCompound();
            lot.setString("DieModel", model);
            lot.setInteger("Density", n);
            lot.setLong("Lot", t.getWorld().rand.nextLong());
        }
        Random rng = new Random(lot.getLong("Lot"));
        for (int i = 0; i < outputs; i++) {
            ItemStack product = r.product();
            if (!dice) product.setTagCompound(lot.copy());
            else if (!ram) processor(product, n, rng);
            t.slots.setStackInSlot(8 - i, product);
        }
        for (int i = 0; i < r.inputs.size(); i++)
            if (!photo || i != 1) t.slots.extractItem(i, dice && i == 1 ? n : 1, false);
        finish(t);
        return true;
    }

    static boolean electrolyze(Plant t, PowerGrid grid) {
        if (t.progress == 0 || t.getWorld().getTotalWorldTime() % 20 == 0)
            for (int c = Petroleum.HYDROGEN; c <= Petroleum.OXYGEN; c++) t.store(c);
        if (t.fluids[Petroleum.HYDROGEN] > 6000 || t.fluids[Petroleum.OXYGEN] > 7000)
            return stop(t, 4);
        if (t.water < 1000) {
            for (PipeGraph.Port port : t.connections()) {
                Plant src = t.at(port);
                if (src == null || !src.tank() || src.amount(-1) <= 0) continue;
                int n = src.take(-1, 1000 - t.water);
                t.water += n;
                src.indicate();
                src.markDirty();
                t.markDirty();
                if (t.water >= 1000) break;
            }
        }
        if (t.water < 1000) return stop(t, 6);
        t.stop = 5;
        if (!t.powerJob(grid)) return false;
        t.stop = 0;
        if (t.progress >= ticks(t)) {
            t.water -= 1000;
            t.fluids[Petroleum.HYDROGEN] += 2000;
            t.fluids[Petroleum.OXYGEN] += 1000;
            finish(t);
        }
        return true;
    }

    static void finish(Plant t) {
        t.progress = 0;
        t.markDirty();
        if (t.getWorld() instanceof net.minecraft.world.WorldServer)
            t.getWorld()
                    .playSound(
                            null,
                            t.getPos(),
                            GAS.equals(t.id())
                                    ? SoundEvents.BLOCK_BREWING_STAND_BREW
                                    : SoundEvents.BLOCK_PISTON_EXTEND,
                            SoundCategory.BLOCKS,
                            .35f,
                            ION.equals(t.id()) ? 1.5f : .8f);
    }
}
