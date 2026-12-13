package dusttostars;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.*;

import java.util.*;

final class Hardware extends Item {
    static final String[] PARTS = {
        "silica_dust",
        "raw_silicon",
        "purified_silicon",
        "silicon_ingot",
        "silicon_wafer",
        "primitive_silicon_die",
        "rubber",
        "resistor",
        "capacitor",
        "diode",
        "transistor",
        "copper_contact",
        "circuit_substrate",
        "chip_casing",
        "primitive_circuit_board",
        "p4_100",
        "p4_200",
        "p4_400",
        "g4_100",
        "g4_250",
        "g4_500",
        "m4_32",
        "m4_64",
        "m4_128",
        "primitive_motherboard",
        "improved_primitive_motherboard",
        "primitive_power_supply",
        "improved_primitive_power_supply",
        "heatsink",
        "cooling_fan",
        "computer_casing",
        "server_casing",
        "data_connector",
        "fh_01",
        "fh_02",
        "fh_03"
    };
    static final String KEY = "Hardware";

    enum Kind {
        CPU,
        GPU,
        RAM,
        BOARD
    }

    final Kind kind;
    final int bytes, bits;
    final String model;
    final int speed, minW, maxW;

    Hardware(String id, int speed, int minW, int maxW) {
        bits =
                id.matches("[pgm]16_.*|.*word_motherboard")
                        ? 16
                        : id.matches("[pgm]8_.*|.*octal_motherboard") ? 8 : 4;
        kind =
                id.matches("g(?:4|8|16)_.*")
                        ? Kind.GPU
                        : id.matches("m(?:4|8|16)_.*")
                                ? Kind.RAM
                                : id.endsWith("motherboard") ? Kind.BOARD : Kind.CPU;
        bytes = kind == Kind.RAM ? Integer.parseInt(id.substring(id.indexOf('_') + 1)) : 0;
        model = id.toUpperCase(Locale.ROOT).replace('_', '-');
        this.speed = speed;
        this.minW = minW;
        this.maxW = maxW;
        setMaxStackSize(1);
    }

    static final class Component extends Item {
        final String hint;

        Component(String id) {
            if (id.startsWith("printed_")
                    || id.startsWith("functional_")
                    || id.startsWith("print_")) setMaxStackSize(1);
            switch (id) {
                case "frontier_psu":
                    hint = "720 W supply";
                    break;
                case "liquid_cooler":
                    hint = "720 W cooling / 16 W draw";
                    break;
                case "sulfur":
                    hint = "Wash sulfur ore in an Electric Ore Washer";
                    break;
                case "silica_dust":
                    hint = "Crush Nether Quartz in either crusher";
                    break;
                case "raw_silicon":
                    hint = "Electric Furnace  /  Silica Dust";
                    break;
                case "purified_silicon":
                    hint = "Ore Washer  /  Raw Silicon + water";
                    break;
                case "silicon_ingot":
                    hint = "Electric Furnace  /  Purified Silicon";
                    break;
                case "silicon_wafer":
                    hint = "Steam Roller  /  1 Silicon Ingot makes 4";
                    break;
                case "primitive_silicon_die":
                    hint = "Steam Wire Cutter  /  Silicon Wafer";
                    break;
                case "industrial_psu":
                    hint = "240 W supply";
                    break;
                case "heavy_psu":
                    hint = "480 W supply";
                    break;
                case "tower_cooler":
                    hint = "240 W cooling / 6 W draw";
                    break;
                case "dual_cooler":
                    hint = "480 W cooling / 12 W draw";
                    break;
                case "plastic":
                case "synthetic_rubber":
                    hint = "Chemical Processor / 200 mB feedstock";
                    break;
                case "primitive_power_supply":
                    hint = "Maximum output 60 W";
                    break;
                case "improved_primitive_power_supply":
                    hint = "Maximum output 120 W";
                    break;
                case "heatsink":
                    hint = "Passive cooling up to 48 W";
                    break;
                case "cooling_fan":
                    hint = "Full cooling  /  draws 2 W";
                    break;
                case "computer_casing":
                case "server_casing":
                    hint = "Craft with steel plates and reinforced casing";
                    break;
                case "rubber":
                    hint = "Combine clay and cactus green for 2 rubber";
                    break;
                default:
                    hint =
                            id.startsWith("die_m16")
                                    ? "Assemble 4 dies at the Electronics Assembler"
                                    : id.startsWith("print_")
                                            ? "Reusable photolithography print"
                                            : "Assemble at the Primitive Electronics Workbench";
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, World w, List<String> lines, ITooltipFlag flags) {
            if (s.hasTagCompound() && s.getTagCompound().hasKey("DieModel")) {
                lines.add(
                        "§b"
                                + s.getTagCompound().getString("DieModel")
                                + " / "
                                + s.getTagCompound().getInteger("Density")
                                + " per wafer");
            } else if (hint != null && !hint.isEmpty()) lines.add("§7" + hint);
        }
    }

    static Item part(String id) {
        if (id.matches("[pg]16_[1-4]00")) {
            int n = id.charAt(4) - '0';
            return new Hardware(id, n * 8000, 32 * n, 48 * n);
        }
        if (id.startsWith("m16_")) return new Hardware(id, 120, 6, 10);
        if (id.endsWith("word_motherboard"))
            return new Hardware(id, id.startsWith("expanded") ? 4 : 2, 18, 18);
        if (id.equals("fh_06")) return new HardDisk(262144, 8192, 4096, 8);
        if (id.equals("fh_07")) return new HardDisk(1048576, 16384, 8192, 12);
        if (id.equals("oil_reserve_sensor")) return new Reservoir.Sensor();
        if (id.equals("oil_detector")) return new Reservoir.Detector();
        if (id.equals("industrial_hdd")) return new HardDisk(16384, 2048, 1024, 4);
        if (id.equals("advanced_hdd")) return new HardDisk(65536, 4096, 2048, 6);
        if (id.equals("industrial_ssd")) return new HardDisk(16384, 8192, 4096, 5);
        if (id.equals("advanced_ssd")) return new HardDisk(32768, 16384, 8192, 8);
        if (id.equals("fh_01")) return new HardDisk(128, 32, 16);
        if (id.equals("fh_02")) return new HardDisk(512, 128, 64);
        if (id.equals("fh_03")) return new HardDisk(2048, 512, 256);
        switch (id) {
            case "p8_1000":
                return new Hardware(id, 1000, 22, 30);
            case "p8_2000":
                return new Hardware(id, 2000, 36, 48);
            case "p8_3300":
                return new Hardware(id, 3300, 60, 84);
            case "g8_1000":
                return new Hardware(id, 1000, 32, 44);
            case "g8_2000":
                return new Hardware(id, 2000, 55, 75);
            case "g8_3300":
                return new Hardware(id, 3300, 90, 125);
            case "m8_512":
                return new Hardware(id, 350, 6, 9);
            case "m8_2048":
                return new Hardware(id, 240, 10, 15);
            case "m8_4096":
                return new Hardware(id, 160, 16, 21);
            case "octal_motherboard":
                return new Hardware(id, 2, 10, 10);
            case "expanded_octal_motherboard":
                return new Hardware(id, 4, 16, 16);
            case "p4_100":
                return new Hardware(id, 100, 4, 6);
            case "p4_200":
                return new Hardware(id, 200, 7, 10);
            case "p4_400":
                return new Hardware(id, 400, 12, 16);
            case "g4_100":
                return new Hardware(id, 100, 6, 8);
            case "g4_250":
                return new Hardware(id, 250, 10, 14);
            case "g4_500":
                return new Hardware(id, 500, 18, 24);
            case "m4_32":
                return new Hardware(id, 1000, 1, 2);
            case "m4_64":
                return new Hardware(id, 750, 2, 3);
            case "m4_128":
                return new Hardware(id, 500, 3, 5);
            case "primitive_motherboard":
                return new Hardware(id, 2, 3, 3);
            case "improved_primitive_motherboard":
                return new Hardware(id, 4, 5, 5);
            default:
                return new Component(id);
        }
    }

    // Called only by successful server assembly. Display stacks stay uncharacterized.
    void characterize(ItemStack chip, Random random) {
        if (chip.getSubCompound(KEY) != null) return;
        int quality = 60 + random.nextInt(41);
        double grade = (quality - 60) / 40.0;
        int clock = (int) Math.round(speed * (.8 + .4 * (.8 * grade + .2 * random.nextDouble())));
        int watts =
                maxW - (int) Math.round((maxW - minW) * (.75 * grade + .25 * random.nextDouble()));
        NBTTagCompound tag = chip.getOrCreateSubCompound(KEY);
        tag.setInteger("Version", 1);
        tag.setString("Model", model);
        tag.setInteger("Architecture", bits);
        switch (kind) {
            case CPU:
                tag.setInteger("ClockKHz", clock);
                break;
            case GPU:
                tag.setInteger("KFLOPS", clock);
                break;
            case RAM:
                tag.setInteger("Bytes", bytes);
                tag.setInteger("Latency", speed * 2 - clock);
                break;
            case BOARD:
                tag.setInteger("CpuPct", retention(grade, random));
                tag.setInteger("GpuPct", retention(grade, random));
                tag.setInteger("Penalty", 100 - retention(grade, random));
                break;
        }
        tag.setInteger("Watts", watts);
        tag.setInteger("Quality", quality);
    }

    boolean valid(NBTTagCompound t) {
        if (t == null
                || t.getBoolean("Defective")
                || !model.equals(t.getString("Model"))
                || t.getInteger("Version") != 1
                || t.getInteger("Architecture") != bits
                || !range(t, "Quality", bits == 16 ? 30 : 60, 100)
                || !range(t, "Watts", minW, maxW)) return false;
        if (kind == Kind.BOARD)
            return range(t, "CpuPct", 75, 100)
                    && range(t, "GpuPct", 75, 100)
                    && range(t, "Penalty", 0, 25);
        if (kind == Kind.RAM && bytes != t.getInteger("Bytes")) return false;
        return range(
                t,
                kind == Kind.RAM ? "Latency" : kind == Kind.GPU ? "KFLOPS" : "ClockKHz",
                bits == 16 && kind != Kind.RAM ? speed * 3 / 10 : speed * 4 / 5,
                speed * 6 / 5);
    }

    private static boolean range(NBTTagCompound t, String k, int lo, int hi) {
        int i = t.getInteger(k);
        return t.hasKey(k, 3) && lo <= i && i <= hi;
    }

    private static int retention(double grade, Random r) {
        return 75 + (int) Math.round(25 * (grade * .8 + r.nextDouble() * .2));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(
            ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        NBTTagCompound t = stack.getSubCompound(KEY);
        if (t != null && t.getBoolean("Defective")) lines.add("§c§lDEFECTIVE");
        if (bits == 16 && (kind == Kind.CPU || kind == Kind.GPU))
            lines.add("Nominal " + speed / 1000 + (kind == Kind.CPU ? " MHz" : " MFLOPS"));
        String unit = kind == Kind.GPU ? "KFLOPS" : "kHz";
        if (kind == Kind.BOARD) {
            lines.add(bits + "-bit  |  1 CPU  /  1 GPU  /  " + speed + " RAM");
            lines.add(
                    t == null
                            ? "CPU / GPU retention 75-100%"
                            : "CPU "
                                    + t.getInteger("CpuPct")
                                    + "%  /  GPU "
                                    + t.getInteger("GpuPct")
                                    + "% retained");
            lines.add("RAM latency +" + (t == null ? "0-25" : t.getInteger("Penalty")) + "%");
            lines.add(minW + " W");
        } else {
            lines.add("§b" + model + "  |  " + bits + "-bit");
            if (kind == Kind.RAM)
                lines.add(
                        Units.memory(bytes)
                                + "  |  "
                                + (t == null
                                        ? (speed * 4 / 5) + "-" + (speed * 6 / 5)
                                        : t.getInteger("Latency"))
                                + " ns");
            else if (t == null)
                lines.add(
                        Units.rate(speed * (bits == 16 ? 30L : 80L), kind == Kind.GPU)
                                + " - "
                                + Units.rate(speed * (bits == 16 ? 100L : 120L), kind == Kind.GPU));
            else {
                int value = t.getInteger(kind == Kind.GPU ? "KFLOPS" : "ClockKHz"),
                        watts = t.getInteger("Watts");
                lines.add(Units.rate(value * 100L, kind == Kind.GPU));
                if (watts > 0)
                    lines.add(
                            String.format(
                                    Locale.ROOT, "§6%.2f %s/W", value / (double) watts, unit));
            }
            lines.add((t == null ? minW + "-" + maxW : t.getInteger("Watts")) + " W");
        }
        lines.add(
                t == null
                        ? bits == 16 && (kind == Kind.CPU || kind == Kind.GPU)
                                ? "Wafer Dicer / 30-100%"
                                : "Quality 60-100%  /  Assemble to rate"
                        : "Quality  " + t.getInteger("Quality") + "%");
    }
}
