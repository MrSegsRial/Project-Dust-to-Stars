package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.*;

final class Fabrication {
    static final int[] ODDS = {98, 50, 20, 10}, LOW = {80, 60, 40, 30}, HIGH = {100, 75, 70, 60};

    static final class Part extends Item {
        final String stage, model;

        Part(String stage, String model) {
            super(new Properties().stacksTo(stage.equals("die_") ? 64 : 1));
            this.stage = stage;
            this.model = model;
        }

        boolean memory() {
            return model.startsWith("m");
        }

        @Override
        public void appendHoverText(
                ItemStack stack, Level level, List<Component> lines, TooltipFlag flags) {
            var tag = stack.getTag();
            if (tag == null) {
                if (stage.isEmpty() && !memory())
                    lines.add(Component.literal("Unrated • fabricate to use"));
                return;
            }
            if (tag.contains("Density"))
                lines.add(Component.literal("Dies per wafer: " + tag.getInt("Density")));
            if (tag.contains("Quality")) {
                lines.add(
                        Component.literal(
                                tag.getBoolean("Defective") ? "§cDefective" : "§aFunctional"));
                lines.add(Component.literal("Quality: " + tag.getInt("Quality") + "%"));
                lines.add(
                        Component.literal(
                                tag.getInt("Speed")
                                        + (model.startsWith("p") ? " kHz" : " kFLOPS")));
            }
        }
    }

    static void register() {
        for (String name :
                List.of(
                        "chip_casing",
                        "silicon_wafer",
                        "photoresist_chemical",
                        "sulfuric_acid",
                        "frontier_psu",
                        "word_motherboard",
                        "expanded_word_motherboard",
                        "diamond_drill",
                        "octal_substrate",
                        "hardened_shaft",
                        "precision_bearing",
                        "industrial_casing")) SteamWorks.part(name);
        for (int i = 1; i <= 4; i++)
            for (String model :
                    List.of("p16_" + i * 100, "g16_" + i * 100, "m16_" + (16384 << (i - 1)))) {
                for (String prefix : List.of("print_", "printed_", "functional_", "", "die_")) {
                    if (prefix.equals("die_") && !model.startsWith("m")) continue;
                    String id = prefix + model;
                    catalog.put(id, ITEMS.register(id, () -> new Part(prefix, model)));
                }
            }
    }

    static boolean accepts(SteamWorks.Kind kind, int slot, ItemStack s) {
        if (kind.quarry() || slot < 0) return false;
        if (kind == HOST) {
            if (slot == 0)
                return s.is(item("word_motherboard")) || s.is(item("expanded_word_motherboard"));
            if (slot == 3) return s.is(item("frontier_psu"));
            if (!(s.getItem() instanceof Part p) || !p.stage.isEmpty()) return false;
            if (slot == 2) return p.memory();
            CompoundTag tag = s.getTag();
            return slot == 1
                    && p.model.startsWith("p")
                    && tag != null
                    && tag.contains("Defective")
                    && !tag.getBoolean("Defective")
                    && tag.getInt("Speed") > 0
                    && p.model.equals(tag.getString("DieModel"));
        }
        if (kind == PHOTO && slot == 0) return s.is(item("silicon_wafer"));
        if (slot == 2)
            return kind == PHOTO
                    ? s.is(item("photoresist_chemical"))
                    : kind == ION && s.is(Items.REDSTONE);
        if (slot == 1 && kind != PHOTO)
            return s.is(item(kind == ION ? "sulfuric_acid" : "chip_casing"));
        return slot == (kind == PHOTO ? 1 : 0)
                && s.getItem() instanceof Part p
                && p.stage.equals(
                        kind == PHOTO ? "print_" : kind == ION ? "printed_" : "functional_");
    }

    static int density(SteamUnit u) {
        if (u.kind == PHOTO)
            return u.stack(1).getItem() instanceof Part mask && mask.memory() ? 4 : u.density;
        var tag = u.stack(0).getTag();
        return tag == null ? 1 : Math.max(1, Math.min(4, tag.getInt("Density")));
    }

    static boolean equipped(SteamUnit u) {
        for (int i = 0; i < 4; i++) if (!accepts(HOST, i, u.stack(i))) return false;
        return true;
    }

    static int tick(SteamUnit u) {
        if (u.kind == HOST) {
            if (!equipped(u)) {
                u.online = Long.MIN_VALUE;
                return 0;
            }
            if (!u.charged()) {
                u.online = Long.MIN_VALUE;
                return 10;
            }
            u.power.energy -= u.power.limit;
            u.online = u.getLevel().getGameTime();
            u.setChanged();
            return 1;
        }
        boolean photo = u.kind == PHOTO, dice = u.kind == DICE;
        int count = dice ? 2 : 3;
        for (int i = 0; i < count; i++) {
            if (u.stack(i).isEmpty()) return 0;
            if (!accepts(u.kind, i, u.stack(i))) return 8;
        }
        Part p = (Part) u.stack(photo ? 1 : 0).getItem();
        int n = density(u);
        CompoundTag tag = u.stack(0).getTag();
        if (!photo
                && (tag == null
                        || !tag.hasUUID("Lot")
                        || !p.model.equals(tag.getString("DieModel"))
                        || tag.getInt("Density") != n
                        || p.memory() && n != 4)) return 8;
        if (dice && u.stack(1).getCount() < n) return 0;
        int outputs = dice && !p.memory() ? n : 1;
        for (int i = 0; i < outputs; i++) if (!u.stack(3 + i).isEmpty()) return 3;
        if (!p.model.equals(u.cycle.input)
                || u.jobDensity != n
                || !photo && !tag.getUUID("Lot").equals(u.lot)) {
            u.cycle.progress = 0;
            u.cycle.input = p.model;
            u.jobDensity = n;
            u.lot = photo ? null : tag.getUUID("Lot");
            u.setChanged();
        }
        if (!u.charged()) return 10;
        u.power.energy -= u.power.limit;
        u.setChanged();
        if (++u.cycle.progress < 99 + n) return 1;
        if (photo) {
            tag = new CompoundTag();
            tag.putUUID("Lot", UUID.randomUUID());
            tag.putString("DieModel", p.model);
            tag.putInt("Density", n);
        }
        UUID lot = tag.getUUID("Lot");
        Random rng = new Random(lot.getMostSignificantBits() ^ lot.getLeastSignificantBits());
        for (int i = 0; i < outputs; i++) {
            ItemStack out =
                    new ItemStack(
                            item(
                                    (photo
                                                    ? "printed_"
                                                    : !dice
                                                            ? "functional_"
                                                            : p.memory() ? "die_" : "")
                                            + p.model),
                            dice && p.memory() ? 4 : 1);
            if (!dice) out.setTag(tag.copy());
            else if (!p.memory()) {
                CompoundTag stats = tag.copy();
                stats.putInt("Index", i);
                stats.putBoolean("Defective", rng.nextInt(100) >= ODDS[n - 1]);
                int quality = LOW[n - 1] + rng.nextInt(HIGH[n - 1] - LOW[n - 1] + 1);
                stats.putInt("Quality", quality);
                stats.putInt("Speed", (p.model.charAt(4) - '0') * 8000 * quality / 100);
                out.setTag(stats);
            }
            u.slots.setStackInSlot(3 + i, out);
        }
        for (int i = 0; i < count; i++)
            if (!photo || i != 1) u.slots.extractItem(i, dice && i == 1 ? n : 1, false);
        u.cycle.progress = 0;
        return 1;
    }
}
