package dusttostars;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

final class Catalog {
    private static final Map<String, Integer> ORDER = new LinkedHashMap<>();

    static {
        // The first three rows of the nine-column Creative inventory.
        add("stone_hammer", "iron_hammer", "diamond_hammer", "copper_ore", "tin_ore", "lead_ore",
                "crushed_stone", "coal_dust", "fireclay");
        add("primitive_steam_boiler", "bronze_pipe", "steam_tank_casing", "steam_tank_controller",
                "bronze_machine_casing", "steam_press", "steam_crusher", "steam_roller", "steam_wire_cutter");
        add("bronze_bearing", "bronze_piston", "iron_bearing", "iron_piston", "ash",
                "coke_oven", "coke", "refractory_bricks", "steel_smelter");

        for (String metal : new String[]{"copper", "tin", "bronze", "iron", "gold", "lead", "steel", "tungsten"}) {
            if (metal.equals("tungsten")) add("tungsten_ore");
            add(metal + "_dust");
            if (!metal.equals("iron") && !metal.equals("gold")) add(metal + "_ingot");
            for (String form : new String[]{"plate", "sheet", "rod", "wire", "gear"}) add(metal + "_" + form);
        }
    }

    private static void add(String... names) {
        for (String name : names) {
            if (ORDER.put(name, ORDER.size()) != null) throw new IllegalStateException("Duplicate entry " + name);
        }
    }

    static int rank(String name) {
        return ORDER.getOrDefault(name, Integer.MAX_VALUE);
    }

    static java.util.Set<String> entries() {
        return Collections.unmodifiableSet(ORDER.keySet());
    }
}
