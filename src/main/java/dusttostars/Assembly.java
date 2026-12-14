package dusttostars;

import static dusttostars.DustToStars.item;

import net.minecraft.world.item.*;

enum Assembly {
    DRILLS("diamond_drill", "Drills", 2, 1, 2, 1),
    O1("star_quarry_o1", "O1", 1, 10, 10, 10),
    K1("star_quarry_k1", "K1", 1, 12, 12, 12),
    S1("star_quarry_s1", "S1", 1, 15, 15, 15);
    static final Assembly[] JOBS = values();
    final String product, label;
    final int amount;
    final int[] costs;

    Assembly(String id, String title, int amount, int... costs) {
        product = id;
        label = title;
        this.amount = amount;
        this.costs = costs;
    }

    Item input(int i) {
        return switch (i) {
            case 0 -> this == DRILLS ? Items.DIAMOND : item("diamond_drill");
            case 1 -> item(this == DRILLS ? "hardened_shaft" : "industrial_casing");
            default -> item("precision_bearing");
        };
    }

    int tick(SteamUnit u) {
        for (int i = 0; i < 3; i++)
            if (!u.stack(i).is(input(i)) || u.stack(i).getCount() < costs[i]) return 0;
        var result = new ItemStack(item(product), amount);
        if (!u.fits(3, result)) return 3;
        if (!u.charged()) return 10;
        u.power.energy -= u.power.limit;
        if (++u.cycle.progress >= 100) {
            for (int i = 0; i < 3; i++) u.slots.extractItem(i, costs[i], false);
            u.add(3, result);
            u.cycle.progress = 0;
        }
        u.setChanged();
        return 1;
    }
}
