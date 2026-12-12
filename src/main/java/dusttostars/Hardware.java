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
        "p4_400"
    };
    static final String KEY = "Hardware";
    final String model;
    final int speed, minW, maxW;

    Hardware(String id, int speed, int minW, int maxW) {
        model = id.toUpperCase(Locale.ROOT).replace('_', '-');
        this.speed = speed;
        this.minW = minW;
        this.maxW = maxW;
        setMaxStackSize(1);
    }

    static final class Component extends Item {
        final String hint;

        Component(String id) {
            switch (id) {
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
                case "rubber":
                    hint = "Craft 1 slimeball into 2 rubber";
                    break;
                default:
                    hint = "Assemble at the Primitive Electronics Workbench";
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, World w, List<String> lines, ITooltipFlag flags) {
            lines.add("§7" + hint);
        }
    }

    static Item part(String id) {
        switch (id) {
            case "p4_100":
                return new Hardware(id, 100, 4, 6);
            case "p4_200":
                return new Hardware(id, 200, 7, 10);
            case "p4_400":
                return new Hardware(id, 400, 12, 16);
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
        tag.setInteger("Architecture", 4);
        tag.setInteger("ClockKHz", clock);
        tag.setInteger("Watts", watts);
        tag.setInteger("Quality", quality);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(
            ItemStack stack, World world, List<String> lines, ITooltipFlag flag) {
        NBTTagCompound t = stack.getSubCompound(KEY);
        if (t == null) {
            lines.add("§7Primitive Electronics Workbench");
            lines.add("4-bit  |  " + (speed * 4 / 5) + "-" + (speed * 6 / 5) + " kHz");
            lines.add(minW + "-" + maxW + " W  |  Rated at assembly");
            return;
        }
        int khz = t.getInteger("ClockKHz"), w = t.getInteger("Watts");
        lines.add("§b" + t.getString("Model") + "  |  " + t.getInteger("Architecture") + "-bit");
        lines.add(khz + " kHz  |  " + w + " W");
        lines.add("Quality  " + t.getInteger("Quality") + "%");
        if (w > 0) lines.add(String.format(Locale.ROOT, "§6%.2f kHz/W", khz / (double) w));
    }
}
