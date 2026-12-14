package dusttostars;

import static dusttostars.DustToStars.*;
import static dusttostars.SteamWorks.Kind.*;

import com.google.gson.Gson;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class Computing {
    static <T> T read(String key, Class<T> type) {
        try (var in =
                new InputStreamReader(
                        Objects.requireNonNull(
                                Computing.class.getResourceAsStream(
                                        "/dusttostars/" + key + ".json")),
                        StandardCharsets.UTF_8)) {
            return new Gson().fromJson(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static final Map<String, Disk> disks =
            Map.of(
                    "fh_01",
                    new Disk(128, 32),
                    "fh_02",
                    new Disk(512, 128),
                    "fh_03",
                    new Disk(2048, 512),
                    "industrial_hdd",
                    new Disk(16384, 2048),
                    "advanced_hdd",
                    new Disk(65536, 4096),
                    "fh_06",
                    new Disk(262144, 8192),
                    "fh_07",
                    new Disk(1048576, 16384));

    record Disk(int size, int read) {}

    static int bytes(ItemStack s, int c) {
        var n = s.getTag();
        return n == null ? 0 : Math.max(0, n.getInt("SD" + c));
    }

    static int free(ItemStack s) {
        var d = disks.get(key(s));
        return d == null ? 0 : Math.max(0, d.size - bytes(s, 0) - bytes(s, 1) - bytes(s, 2));
    }

    static String key(ItemStack s) {
        return s.isEmpty()
                ? ""
                : net.minecraft.core.registries.BuiltInRegistries.ITEM
                        .getKey(s.getItem())
                        .getPath();
    }

    static int bits(String key) {
        if (key.endsWith("motherboard"))
            return key.contains("word") ? 16 : key.contains("octal") ? 8 : 4;
        if (key.length() < 4) return 0;
        return key.startsWith("16_", 1)
                ? 16
                : key.startsWith("8_", 1) ? 8 : key.startsWith("4_", 1) ? 4 : 0;
    }

    static final class Part extends Item {
        final String name;

        Part(String k) {
            super(new Properties().stacksTo(disks.containsKey(k) || bits(k) > 0 ? 1 : 64));
            name = k;
        }

        @Override
        public void appendHoverText(ItemStack s, Level w, List<Component> lines, TooltipFlag f) {
            var d = disks.get(name);
            if (d != null) {
                lines.add(
                        Component.literal(
                                free(s)
                                        + " / "
                                        + d.size
                                        + " B free  |  "
                                        + d.read
                                        + " R · "
                                        + d.read / 2
                                        + " W B/s"));
                lines.add(
                        Component.literal(
                                "SD   "
                                        + bytes(s, 0)
                                        + " M   "
                                        + bytes(s, 1)
                                        + " E   "
                                        + bytes(s, 2)
                                        + " D"));
            } else if (s.hasTag() && s.getTag().contains("Speed"))
                lines.add(
                        Component.literal(
                                s.getTag().getInt("Speed")
                                        + (name.startsWith("p") ? " kHz" : " kFLOPS")
                                        + "  |  "
                                        + s.getTag().getInt("Quality")
                                        + "%"));
        }
    }

    static void register() {
        for (String k : read("parts", String[].class))
            catalog.put(k, ITEMS.register(k, () -> new Part(k)));
    }

    static int psu(String k) {
        return switch (k) {
            case "primitive_power_supply" -> 60;
            case "improved_primitive_power_supply" -> 120;
            case "industrial_psu" -> 240;
            case "heavy_psu" -> 480;
            case "frontier_psu" -> 720;
            default -> 0;
        };
    }

    static boolean accepts(int slot, ItemStack s) {
        String k = key(s);
        int b = bits(k);
        if (!(s.getItem() instanceof Part
                || s.getItem() instanceof Fabrication.Part
                || s.is(item("frontier_psu"))
                || s.is(item("word_motherboard"))
                || s.is(item("expanded_word_motherboard")))) return false;
        return switch (slot) {
            case 0 -> k.endsWith("motherboard");
            case 1, 4 -> b > 0
                    && !k.endsWith("motherboard")
                    && k.startsWith(slot == 1 ? "p" : "g")
                    && (b != 16
                            || s.hasTag()
                                    && s.getTag().getInt("Speed") > 0
                                    && k.equals(s.getTag().getString("DieModel"))
                                    && s.getTag().contains("Defective")
                                    && !s.getTag().getBoolean("Defective"));
            case 2 -> b > 0 && k.startsWith("m");
            case 3 -> psu(k) > 0;
            case 5 -> k.endsWith("cooler") || k.equals("heatsink") || k.equals("cooling_fan");
            default -> disks.containsKey(k);
        };
    }

    static int speed(ItemStack s) {
        if (s.isEmpty()) return 0;
        if (s.hasTag() && s.getTag().contains("Speed")) return s.getTag().getInt("Speed");
        return Integer.parseInt(key(s).split("_")[1]);
    }

    static void rate(ItemStack s, Level w) {
        String k = key(s);
        if (bits(k) > 0 && (k.startsWith("p") || k.startsWith("g")) && !k.endsWith("motherboard")) {
            int q = 85 + w.random.nextInt(16);
            s.getOrCreateTag().putInt("Quality", q);
            s.getOrCreateTag().putInt("Speed", speed(s) * q / 100);
        }
    }

    int arch, cpu, gpu, ram, latency, space, read, watts, problem;
    long claimed = Long.MIN_VALUE;
    boolean dirty = true;

    int configure(SteamUnit u) {
        for (int i = 0; i < 4; i++) if (!accepts(i, u.stack(i))) return 0;
        arch = bits(key(u.stack(0)));
        if (arch != bits(key(u.stack(1)))
                || arch != bits(key(u.stack(2)))
                || !u.stack(4).isEmpty() && arch != bits(key(u.stack(4)))) return 20;
        cpu = speed(u.stack(1));
        gpu = speed(u.stack(4));
        ram = Integer.parseInt(key(u.stack(2)).split("_")[1]);
        latency = arch == 16 ? 120 : arch == 8 ? 350 : ram == 32 ? 1000 : ram == 64 ? 750 : 500;
        read = space = 0;
        int drives = 0;
        for (int i = 6; i < u.slots.getSlots(); i++) {
            ItemStack disk = u.stack(i);
            if (disk.isEmpty()) continue;
            drives++;
            int n = free(disk);
            space += n;
            if (n > 0) read += disks.get(key(disk)).read;
        }
        watts =
                arch == 16
                        ? 240 + (gpu > 0 ? 160 : 0)
                        : arch == 8 ? 48 + (cpu + gpu) / 42 : 8 + (cpu + gpu) / 22;
        watts += drives * 2;
        if (psu(key(u.stack(3))) < watts) return 21;
        if (u.stack(5).isEmpty() && watts > 60 && arch != 16) {
            cpu /= 2;
            gpu /= 2;
        }
        return u.kind == SERVER && space == 0 ? 22 : 1;
    }

    int tick(SteamUnit u) {
        if (dirty) {
            arch = cpu = gpu = ram = latency = space = read = watts = 0;
            problem = configure(u);
            dirty = false;
        }
        u.online = Long.MIN_VALUE;
        if (problem != 1) return problem;
        if (!consume(u, watts)) return 10;
        u.online = u.getLevel().getGameTime();
        return 1;
    }

    static boolean consume(SteamUnit u, int draw) {
        if (!PowerGrid.grid(u.getLevel()).supply(u.getLevel(), u.getBlockPos(), u.power, draw))
            return false;
        u.power.energy -= draw;
        return true;
    }
}
