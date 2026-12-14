package dusttostars;

import static dusttostars.DustToStars.item;

import net.minecraft.world.item.*;

enum Assembly {
    DRILLS("diamond_drill", "minecraft:diamond hardened_shaft precision_bearing", 2, 1, 2, 1),
    O1("star_quarry_o1", "diamond_drill industrial_casing precision_bearing", 1, 10, 10, 10),
    K1("star_quarry_k1", "diamond_drill industrial_casing precision_bearing", 1, 12, 12, 12),
    S1("star_quarry_s1", "diamond_drill industrial_casing precision_bearing", 1, 15, 15, 15),
    COPPER_CONTACT("copper_contact", "copper_sheet copper_wire", 8, 1, 2),
    DATA_CONNECTOR("data_connector", "copper_contact gold_wire rubber", 4, 4, 1, 2),
    CHIP_CASING("chip_casing", "steel_sheet copper_contact synthetic_rubber", 2, 1, 2, 1),
    INDUSTRIAL_CABLE("industrial_cable", "copper_wire rubber gold_wire", 6, 6, 3, 1),
    STEEL_FLUID_PIPE("steel_fluid_pipe", "steel_plate steel_rod", 8, 4, 2),
    INDUSTRIAL_ALLOY("industrial_alloy", "steel_dust bronze_dust", 4, 3, 1),
    HARDENED_SHAFT("hardened_shaft", "industrial_alloy steel_rod", 2, 1, 2),
    PRECISION_BEARING(
            "precision_bearing", "mechanical_bearing hardened_shaft steel_sheet", 2, 1, 1, 2),
    INDUSTRIAL_CASING(
            "industrial_casing", "reinforced_casing industrial_alloy steel_sheet", 1, 1, 4, 2),
    INSULATED_COIL("insulated_coil", "synthetic_rubber copper_coil plastic", 2, 2, 2, 1),
    ETCHED_DIE("etched_die", "primitive_silicon_die gold_wire copper_contact", 2, 2, 1, 2),
    PHOTORESIST_CHEMICAL(
            "photoresist_chemical", "plastic minecraft:black_dye coal_dust", 4, 1, 1, 1),
    SULFURIC_ACID("sulfuric_acid", "silica_dust minecraft:glowstone_dust sulfur", 4, 1, 1, 1),
    PRINT_P16_100("print_p16_100", "etched_die gold_wire minecraft:paper", 1, 1, 2, 1),
    PRINT_G16_100("print_g16_100", "etched_die gold_wire minecraft:paper", 1, 1, 2, 1),
    PRINT_M16_16384("print_m16_16384", "etched_die gold_wire minecraft:paper", 1, 1, 2, 1),
    PRINT_P16_200("print_p16_200", "etched_die gold_wire minecraft:paper", 1, 2, 2, 1),
    PRINT_G16_200("print_g16_200", "etched_die gold_wire minecraft:paper", 1, 2, 2, 1),
    PRINT_M16_32768("print_m16_32768", "etched_die gold_wire minecraft:paper", 1, 2, 2, 1),
    PRINT_P16_300("print_p16_300", "etched_die gold_wire minecraft:paper", 1, 3, 2, 1),
    PRINT_G16_300("print_g16_300", "etched_die gold_wire minecraft:paper", 1, 3, 2, 1),
    PRINT_M16_65536("print_m16_65536", "etched_die gold_wire minecraft:paper", 1, 3, 2, 1),
    PRINT_P16_400("print_p16_400", "etched_die gold_wire minecraft:paper", 1, 4, 2, 1),
    PRINT_G16_400("print_g16_400", "etched_die gold_wire minecraft:paper", 1, 4, 2, 1),
    PRINT_M16_131072("print_m16_131072", "etched_die gold_wire minecraft:paper", 1, 4, 2, 1);
    static final Assembly[] JOBS = values();
    final String product;
    final String[] inputs;
    final int amount;
    final int[] costs;

    Assembly(String id, String title, int amount, int... costs) {
        product = id;
        inputs = title.split(" ");
        this.amount = amount;
        this.costs = costs;
    }

    Item input(int i) {
        String key = inputs[i];
        return switch (key) {
            case "minecraft:diamond" -> Items.DIAMOND;
            case "minecraft:paper" -> Items.PAPER;
            case "minecraft:black_dye" -> Items.BLACK_DYE;
            case "minecraft:glowstone_dust" -> Items.GLOWSTONE_DUST;
            default -> item(key);
        };
    }

    int tick(SteamUnit u) {
        for (int i = 0; i < costs.length; i++)
            if (!u.stack(i).is(input(i)) || u.stack(i).getCount() < costs[i]) return 0;
        var result = new ItemStack(item(product), amount);
        if (!u.fits(3, result)) return 3;
        if (!u.charged()) return 10;
        u.power.energy -= u.power.limit;
        if (++u.cycle.progress >= 100) {
            for (int i = 0; i < costs.length; i++) u.slots.extractItem(i, costs[i], false);
            u.add(3, result);
            u.cycle.progress = 0;
        }
        u.setChanged();
        return 1;
    }
}
