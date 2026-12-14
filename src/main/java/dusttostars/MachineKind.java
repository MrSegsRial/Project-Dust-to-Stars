package dusttostars;

import java.util.LinkedHashMap;
import java.util.Map;

enum MachineKind {
    PRESS("steam_press", 40),
    CRUSHER("steam_crusher", 60),
    ROLLER("steam_roller", 40),
    CUTTER("steam_wire_cutter", 20),
    MIXER("steam_mixer", 80),
    COMPRESSOR("steam_compressor", 100),
    FURNACE("steam_furnace", 100),
    WASHER("ore_washer", 80),
    BLAST("pebf_01", 600);

    static final int STEAM_PER_TICK = 5;
    static final String[] METALS = {
        "iron", "gold", "copper", "tin", "bronze", "lead", "tungsten", "steel"
    };
    final String id;
    final int ticks;
    final Map<String, Product> recipes = new LinkedHashMap<>();

    MachineKind(String id, int ticks) {
        this.id = id;
        this.ticks = ticks;
    }

    static String base(String metal) {
        return ("iron".equals(metal) || "gold".equals(metal) || "copper".equals(metal)
                        ? "minecraft:"
                        : "dusttostars:")
                + metal;
    }

    int inputCount() {
        return this == MIXER ? 3 : this == COMPRESSOR ? 4 : 1;
    }

    static {
        BLAST.recipes.put("dusttostars:tungsten_ore", new Product("tungsten_ingot", 1));
        CRUSHER.recipes.put("minecraft:quartz", new Product("silica_dust", 1));
        WASHER.recipes.put("dusttostars:raw_silicon", new Product("purified_silicon", 1));
        WASHER.recipes.put("dusttostars:sulfur_ore", new Product("sulfur", 3));
        ROLLER.recipes.put("dusttostars:silicon_ingot", new Product("silicon_wafer", 4));
        CUTTER.recipes.put("dusttostars:silicon_wafer", new Product("primitive_silicon_die", 1));
        MIXER.recipes.put("dusttostars:copper_dust", new Product("bronze_dust", 4));
        COMPRESSOR.recipes.put("dusttostars:iron_plate", new Product("dense_iron_plate", 1));
        COMPRESSOR.recipes.put("dusttostars:steel_plate", new Product("dense_steel_plate", 1));
        CRUSHER.recipes.put("minecraft:cobblestone", new Product("crushed_stone", 1));
        CRUSHER.recipes.put("minecraft:stone", new Product("crushed_stone", 1));
        CRUSHER.recipes.put("minecraft:coal", new Product("coal_dust", 1));
        for (String metal : METALS) {
            if (metal.equals("tungsten")) continue;
            String ingot = base(metal) + "_ingot";
            String part = "dusttostars:" + metal;
            PRESS.recipes.put(ingot, new Product(metal + "_plate", 1));
            CRUSHER.recipes.put(ingot, new Product(metal + "_dust", 1));
            if (!metal.equals("bronze") && !metal.equals("steel")) {
                if (base(metal).startsWith("minecraft:"))
                    for (String source :
                            new String[] {
                                "minecraft:raw_" + metal, "minecraft:deepslate_" + metal + "_ore"
                            }) {
                        WASHER.recipes.put(source, new Product(metal + "_dust", 3));
                        CRUSHER.recipes.put(source, new Product(metal + "_dust", 2));
                    }
                WASHER.recipes.put(base(metal) + "_ore", new Product(metal + "_dust", 3));
                CRUSHER.recipes.put(base(metal) + "_ore", new Product(metal + "_dust", 2));
            }
            ROLLER.recipes.put(ingot, new Product(metal + "_rod", 2));
            ROLLER.recipes.put(part + "_plate", new Product(metal + "_sheet", 1));
            CUTTER.recipes.put(part + "_rod", new Product(metal + "_wire", 2));
        }
    }

    private final Map<String, Product> industrial = new LinkedHashMap<>();

    static {
        PRESS.industrial.put("dusttostars:tungsten_ingot", new Product("tungsten_plate", 1));
        ROLLER.industrial.put("dusttostars:tungsten_ingot", new Product("tungsten_rod", 2));
        ROLLER.industrial.put("dusttostars:tungsten_plate", new Product("tungsten_sheet", 1));
        CUTTER.industrial.put("dusttostars:tungsten_rod", new Product("tungsten_wire", 2));
    }

    Product product(String name, boolean electric) {
        var standard = recipes.get(name);
        return standard == null && electric ? industrial.get(name) : standard;
    }

    static final class Product {
        final String name;
        final int count;

        Product(String name, int count) {
            this.name = name;
            this.count = count;
        }
    }
}
