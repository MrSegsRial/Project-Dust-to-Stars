package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamWorks.Kind.*;

import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

final class Research extends SavedData {
    record Recipe(String output, int count, LinkedHashMap<String, Integer> inputs, int clicks) {}

    record Project(
            String id,
            String title,
            LinkedHashMap<String, Integer> samples,
            int[] sd,
            int seconds,
            int cpu,
            int gpu,
            int ram,
            int latency,
            int bits,
            String[] requires) {}

    static final Recipe[] recipes = Computing.read("bench", Recipe[].class);
    static final Project[] projects = Computing.read("research", Project[].class);
    static final Map<?, ?> locks = Computing.read("unlocks", Map.class);
    final Set<String> known = new HashSet<>();

    static Research world(SteamUnit u) {
        return ((ServerLevel) u.getLevel())
                .getServer()
                .overworld()
                .getDataStorage()
                .computeIfAbsent(Research::load, Research::new, "dusttostars_research");
    }

    static Research load(CompoundTag tag) {
        Research r = new Research();
        for (Project p : projects) if (tag.getBoolean(p.id)) r.known.add(p.id);
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        for (String id : known) tag.putBoolean(id, true);
        return tag;
    }

    static boolean unlocked(SteamUnit u, String name) {
        return !locks.containsKey(name) || world(u).known.contains(locks.get(name));
    }

    static Item ingredient(String name) {
        return name.startsWith("minecraft:")
                ? net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                        new net.minecraft.resources.ResourceLocation(name))
                : item(name);
    }

    private static final Recipe[] components =
            Arrays.stream(recipes)
                    .filter(
                            r ->
                                    r.output.matches(
                                            "resistor|capacitor|diode|transistor|copper_contact|circuit_substrate|chip_casing|primitive_circuit_board|logic_gate|logic_board|octal_substrate|etched_die"))
                    .toArray(Recipe[]::new);
    private static final Recipe[] electronics =
            Arrays.stream(recipes)
                    .filter(
                            r ->
                                    r.output.matches(
                                            "[pgm][48]_.*|.*motherboard|m16_.*|.*power_supply|.*_psu|fh_.*|.*_hdd"))
                    .toArray(Recipe[]::new);

    static final class Console {
        final Recipe[] recipes;

        Console(SteamWorks.Kind kind) {
            recipes =
                    switch (kind) {
                        case PARTS -> components;
                        case CHIPS -> electronics;
                        default -> Research.recipes;
                    };
        }

        int selected, step, percent, cpu, gpu, ram, read;
        final List<Integer> queue = new ArrayList<>();
        int running = -1;

        int points(SteamUnit u, int c) {
            int n = 0;
            for (int i = 4; i < 8; i++) n += Computing.bytes(u.stack(i), c);
            return n;
        }

        void save(CompoundTag n) {
            n.putInt("Selection", selected);
            n.putInt("Work", step);
            n.putInt("Running", running);
            n.putIntArray("Queue", queue);
        }

        void load(CompoundTag n, boolean bench) {
            int count = bench ? recipes.length : projects.length;
            selected = Math.floorMod(n.getInt("Selection"), count);
            running = n.contains("Running") ? n.getInt("Running") : -1;
            queue.clear();
            for (int i : n.getIntArray("Queue"))
                if (i >= 0 && i < count && !queue.contains(i) && queue.size() < 8) queue.add(i);
            if (!queue.contains(running)) running = -1;
            step = Math.max(0, n.getInt("Work"));
        }

        Map<String, Integer> inputs(boolean bench) {
            return bench ? recipes[selected].inputs : projects[selected].samples;
        }

        boolean valid(SteamUnit u, int i, ItemStack s) {
            boolean bench = u.kind != LAB;
            if (!bench && i >= 4)
                return s.getItem() instanceof Computing.Part
                        && Computing.disks.containsKey(Computing.key(s));
            var map = inputs(bench);
            if (map == null) return false;
            for (String k : map.keySet()) if (i-- == 0) return s.is(ingredient(k));
            return false;
        }

        boolean matches(SteamUnit u, Map<String, Integer> inputs) {
            int i = 0;
            for (var e : inputs.entrySet()) {
                var stack = u.stack(i++);
                if (!stack.is(ingredient(e.getKey())) || stack.getCount() < e.getValue())
                    return false;
            }
            return true;
        }

        void spend(SteamUnit u, Map<String, Integer> inputs) {
            int i = 0;
            for (int count : inputs.values()) u.slots.extractItem(i++, count, false);
        }

        int produce(SteamUnit u) {
            Recipe r = recipes[selected];
            if (!matches(u, r.inputs)) return 0;
            if (!unlocked(u, r.output)) return 23;
            ItemStack out = u.stack(8);
            if (!out.isEmpty()
                    && (!out.is(item(r.output))
                            || out.hasTag()
                            || out.getCount() + r.count > out.getMaxStackSize())) return 3;
            if (!u.charged()) return 10;
            u.power.energy -= u.power.limit;
            if (++step >= u.kind.duration()) {
                ItemStack result = new ItemStack(item(r.output), r.count);
                Computing.rate(result, u.getLevel());
                spend(u, r.inputs);
                u.add(8, result);
                step = 0;
            }
            u.setChanged();
            return 1;
        }

        int craft(SteamUnit u) {
            var r = recipes[selected];
            if (!unlocked(u, r.output)) return 23;
            if (!matches(u, r.inputs)) return 0;
            if (!u.stack(8).isEmpty()) return 3;
            if (++step >= r.clicks) {
                var result = new ItemStack(item(r.output), r.count);
                Computing.rate(result, u.getLevel());
                spend(u, r.inputs);
                u.slots.setStackInSlot(8, result);
                step = 0;
            }
            return 1;
        }

        boolean button(SteamUnit u, int id) {
            boolean bench = u.kind != LAB;
            if (id >= 10 && id < 10 + (bench ? recipes.length : projects.length)) {
                if (id - 10 != selected && bench) {
                    if (u.kind.automated() && step > 0 && matches(u, recipes[selected].inputs))
                        return false;
                    step = 0;
                }
                selected = id - 10;
            } else if (id == 0) {
                if (u.kind.automated()) return false;
                if (bench) u.status = craft(u);
                else if (queue.size() < 8
                        && !queue.contains(selected)
                        && !world(u).known.contains(projects[selected].id)) queue.add(selected);
            } else if (!bench && id == 1 && queue.contains(selected)) {
                queue.remove(Integer.valueOf(selected));
                if (running == selected) {
                    running = -1;
                    step = 0;
                }
            } else if (!bench && id == 2 && queue.indexOf(selected) > 0)
                Collections.swap(queue, queue.indexOf(selected), queue.indexOf(selected) - 1);
            else return false;
            u.setChanged();
            if (u.kind != BENCH) u.wake();
            return true;
        }

        int ready(SteamUnit u, Project p, Research r) {
            if (p.requires != null)
                for (String id : p.requires) if (!r.known.contains(id)) return 23;
            if (p.samples != null) {
                if (!matches(u, p.samples)) return 0;
                int free = 0;
                for (int i = 4; i < 8; i++) free += Computing.free(u.stack(i));
                if (free < p.sd[0] + p.sd[1] + p.sd[2]) return 22;
            } else for (int c = 0; c < 3; c++) if (points(u, c) < p.sd[c]) return 24;
            return 1;
        }

        void finish(SteamUnit u, Project p, Research r) {
            boolean analysis = p.samples != null;
            if (analysis) spend(u, p.samples);
            for (int c = 0; c < 3; c++) {
                int left = p.sd[c];
                for (int i = 4; i < 8 && left > 0; i++) {
                    var disk = u.stack(i);
                    int stored = Computing.bytes(disk, c);
                    int n = Math.min(left, analysis ? Computing.free(disk) : stored);
                    if (n > 0) {
                        var copy = disk.copy();
                        copy.getOrCreateTag().putInt("SD" + c, stored + (analysis ? n : -n));
                        u.slots.setStackInSlot(i, copy);
                        left -= n;
                    }
                }
            }
            if (!analysis) {
                r.known.add(p.id);
                r.setDirty();
            }
            queue.remove(Integer.valueOf(running));
            running = -1;
            step = 0;
            percent = 0;
        }

        final ArrayList<Computing> pool = new ArrayList<>();

        int tick(SteamUnit u) {
            if (queue.isEmpty()) return 25;
            var r = world(u);
            if (queue.removeIf(i -> r.known.contains(projects[i].id))) {
                if (!queue.contains(running)) {
                    running = -1;
                    step = 0;
                }
                u.setChanged();
            }
            int reason = 25;
            if (running < 0) {
                for (int i : queue) {
                    reason = ready(u, projects[i], r);
                    if (reason == 1) {
                        running = i;
                        break;
                    }
                }
                if (running < 0) return reason;
            }
            Project p = projects[running];
            int state = ready(u, p, r);
            if (state != 1) return state;
            long now = u.getLevel().getGameTime();
            cpu = gpu = ram = read = 0;
            int space = 0;
            pool.clear();
            for (var port : SteamRoutes.ports(u)) {
                SteamUnit server = SteamRoutes.unit(u.getLevel(), port.pos());
                if (server == null || server.kind != SERVER || server.online < now - 1) continue;
                var h = server.computer;
                if (h.dirty
                        || h.claimed == now
                        || h.arch < p.bits
                        || p.latency > 0 && h.latency > p.latency) continue;
                pool.add(h);
                cpu += h.cpu;
                gpu += h.gpu;
                ram += h.ram;
                space += h.space;
                read += h.read;
            }
            if (cpu < p.cpu || gpu < p.gpu || ram < p.ram) return 26;
            if (space < 2 * p.ram) return 22;
            if (!Computing.consume(u, 40)) return 10;
            for (var h : pool) h.claimed = now;
            double speed =
                    Math.min(
                            3,
                            Math.min(
                                    cpu / (double) p.cpu,
                                    Math.min(
                                            p.gpu == 0 ? 3 : gpu / (double) p.gpu,
                                            read / (double) p.ram)));
            percent = (int) Math.max(1, 100 * speed);
            step += percent;
            if (step >= p.seconds * 2000) finish(u, p, r);
            u.setChanged();
            return 1;
        }
    }
}
