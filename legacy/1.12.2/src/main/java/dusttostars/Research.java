package dusttostars;

import com.google.gson.Gson;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import java.io.*;
import java.util.*;

final class Research {
    static final String[] FIELDS = {"Material", "Engineering", "Computational"};
    static final String[] STAGES = {
        "Theoretical calculations", "Simulation", "Error correction", "Validation"
    };
    static final int IDLE = 5, ACTIVE = 40;
    static final List<Job> analyses = new ArrayList<>(), projects = new ArrayList<>();
    static final Map<String, Job> index = new LinkedHashMap<>();

    static {
        try (Reader reader =
                new InputStreamReader(
                        Research.class.getResourceAsStream("/assets/dusttostars/research.json"),
                        "UTF-8")) {
            for (Job job : new Gson().fromJson(reader, Job[].class)) {
                if (job.id == null
                        || index.containsKey(job.id)
                        || job.seconds < 1
                        || job.seconds > 86400
                        || job.cpu < 1
                        || job.ram < 1
                        || job.gpu < 0
                        || job.latency < 0
                        || job.sd.length != 3
                        || Arrays.stream(job.sd).anyMatch(n -> n < 0))
                    throw new IllegalArgumentException(job.id);
                if (job.analysis()) {
                    if (job.samples.isEmpty()
                            || job.samples.size() > 4
                            || job.samples.values().stream().anyMatch(n -> n < 1 || n > 64))
                        throw new IllegalArgumentException(job.id);
                    analyses.add(job);
                } else {
                    for (String key : job.requires) {
                        Job pre = index.get(key);
                        if (pre == null || pre.analysis()) throw new IllegalArgumentException(key);
                        job.parents |= pre.bit;
                    }
                    if (job.tier >= 3 || job.bits == 0 && !job.legacy)
                        job.bits = Math.max(16, job.bits);
                    job.bit = 1L << projects.size();
                    projects.add(job);
                }
                index.put(job.id, job);
            }
            if (projects.size() > 60 || analyses.size() > 60)
                throw new IllegalArgumentException("Research menu capacity");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // Resolve only after Forge has registered all sample items.
    private static final class Samples {
        static final Map<String, Item> items = new HashMap<>();

        static {
            for (Job j : analyses)
                for (String id : j.samples.keySet()) items.put(id, Journal.item(id));
        }
    }

    static boolean sample(ItemStack s) {
        return !s.isEmpty() && s.getMetadata() == 0 && Samples.items.containsValue(s.getItem());
    }

    enum State {
        IDLE("Ready"),
        RUN("Running"),
        PAUSED("Paused"),
        POWER("No station power"),
        GRID("Need more power"),
        SERVER("No online server"),
        CPU("More CPU required"),
        GPU("More GPU required"),
        MEMORY("More RAM required"),
        DELAY("RAM too slow"),
        PRIOR("Prerequisite locked"),
        DATA("Insufficient SD"),
        SAMPLE("Missing samples"),
        BUSY("Network in use"),
        DONE("Discovered"),
        FULL("Storage full"),
        DISK("Server HDD space"),
        ARCH("Newer CPU required");
        final String text;

        State(String s) {
            text = s;
        }
    }

    static class Job {
        String id, title, icon;
        String[] requires = {};
        LinkedHashMap<String, Integer> samples;
        int[] sd;
        boolean legacy;
        int bits, tier;
        int previous, seconds, cpu, gpu, ram, latency;
        long bit, parents;

        int category() {
            return sd[2] > sd[0] && sd[2] > sd[1] ? 2 : sd[1] > sd[0] ? 1 : 0;
        }

        boolean find(int cat, String query) {
            return category() == cat
                    && (title + " " + samples.keySet())
                            .toLowerCase(Locale.ROOT)
                            .replace('_', ' ')
                            .contains(query.toLowerCase(Locale.ROOT));
        }

        int eta(DataBus.Pool p) {
            return remaining(p, 0);
        }

        int remaining(DataBus.Pool p, long work) {
            if (p.bits < bits
                    || p.online == 0
                    || p.cpu < cpu * 100L
                    || p.gpu < gpu * 100L
                    || p.bytes < ram
                    || p.free < space()
                    || latency > 0 && p.latency > latency * 100L) return -1;
            long ticks = 0;
            for (int i = stage(work) + 1; i <= 4; i++) {
                long rate = speed(p, work);
                long n = (total() * i / 4 - work + rate - 1) / rate;
                work += n * rate;
                ticks += n;
            }
            return (int) ((ticks + 19) / 20);
        }

        boolean analysis() {
            return samples != null;
        }

        long total() {
            return seconds * 20L * 100;
        }

        int stage(long work) {
            return (int) Math.min(3, 4 * work / total());
        }

        State check(DataBus.Pool pool, long unlocked, long[] balance, IItemHandler items) {
            if ((bit & unlocked) != 0) return State.DONE;
            if ((parents & unlocked) != parents) return State.PRIOR;
            for (int i = 0; i < 3; i++) {
                if (!analysis() && balance[i] < sd[i]) return State.DATA;
                if (analysis() && balance[i] > Long.MAX_VALUE - sd[i]) return State.FULL;
            }
            if (analysis() && !matches(items)) return State.SAMPLE;
            if (pool.online == 0) return State.SERVER;
            if (pool.bits < bits) return State.ARCH;
            if (pool.cpu < cpu * 100L) return State.CPU;
            if (pool.gpu < gpu * 100L) return State.GPU;
            if (pool.bytes < ram) return State.MEMORY;
            if (latency > 0 && pool.latency > latency * 100L) return State.DELAY;
            if (pool.free < space()) return State.DISK;
            return State.RUN;
        }

        boolean matches(IItemHandler items) {
            for (Map.Entry<String, Integer> e : samples.entrySet()) {
                int need = e.getValue();
                for (int i = 0; i < 4; i++) {
                    ItemStack s = items.getStackInSlot(i);
                    if (matches(s, e.getKey())) need -= s.getCount();
                }
                if (need > 0) return false;
            }
            return true;
        }

        static boolean matches(ItemStack s, String id) {
            return !s.isEmpty() && s.getMetadata() == 0 && s.getItem() == Samples.items.get(id);
        }

        // One network lease reserves the workspace. No temporary SD items are created.
        int space() {
            return 2 * ram;
        }

        // Simulation writes intermediate results. Validation reads them back.
        // Ratios use hundredths of base speed and never amplify CPU/GPU performance.
        long speed(DataBus.Pool p, long progress) {

            long c = Math.max(100, Math.min(300, p.cpu / (analysis() ? Math.max(120, cpu) : cpu))),
                    g = Math.min(300, p.gpu / (gpu == 0 ? 60 : gpu));
            switch (stage(progress)) {
                case 0:
                case 2:
                    return c;
                case 1:
                    return Math.min(
                            Math.max(100, (c + 3 * g) / 4), Math.max(1, p.write * 200 / ram));
                default:
                    return Math.min(Math.max(100, (c + g) / 2), Math.max(1, p.read * 100 / ram));
            }
        }
    }
}
