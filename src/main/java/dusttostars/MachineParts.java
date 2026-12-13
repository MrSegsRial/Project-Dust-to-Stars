package dusttostars;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import java.util.List;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

final class MachineParts {
    static final Map<String, Item> added = new LinkedHashMap<>();

    static void prepare(List<Item> pending) {
        for (String metal : MachineKind.METALS) {
            for (String form : new String[]{"gear","bearing","piston"}) {
                if (!form.equals("gear") && !metal.equals("bronze") && !metal.equals("iron")) continue;
                String part = metal + "_" + form;
                added.put(part, DustToStars.preparePart(pending, new Item(), part));
            }
            for (String form : new String[]{"rod", "sheet", "wire", "plate", "dust"}) {
                if (form.equals("plate") && !metal.equals("steel")) continue;
                if (form.equals("dust") && (metal.equals("copper") || metal.equals("tin") || metal.equals("bronze"))) continue;
                String name = metal + "_" + form;
                added.put(name, DustToStars.preparePart(pending, new Item(), name));
            }
        }
    }

    static void init() {
        added.forEach((name, item) -> {
            String[] parts = name.split("_");
            String metal = parts[0], form = parts[1];
            OreDictionary.registerOre(form + DustToStars.cap(metal), item);
            if (!metal.equals("tungsten") && form.equals("dust")) {
                Item ingot = Item.REGISTRY.getObject(new ResourceLocation(MachineKind.base(metal) + "_ingot"));
                GameRegistry.addSmelting(item, new ItemStack(ingot), 0.5F);
            }
        });
    }

    static MachineKind.Product recipe(MachineKind kind, ItemStack input) {
        if (input.isEmpty() || input.getMetadata() != 0) return null;
        return kind.recipes.get(input.getItem().getRegistryName().toString());
    }

    static boolean refractory(ItemStack in) {
        if(in.isEmpty())return false;
        ResourceLocation id=in.getItem().getRegistryName();
        return id!=null && DustToStars.ID.equals(id.getNamespace()) && id.getPath().startsWith("tungsten_");
    }

    static ItemStack result(MachineKind kind, ItemStack in) {
        if (in.isEmpty()||refractory(in)) return ItemStack.EMPTY;
        if (kind == MachineKind.FURNACE)
            return net.minecraft.item.crafting.FurnaceRecipes.instance().getSmeltingResult(in).copy();
        MachineKind.Product product = recipe(kind,in);
        return product == null ? ItemStack.EMPTY : output(product);
    }

    static ItemStack output(MachineKind.Product product) {
        Item item = Item.REGISTRY.getObject(new ResourceLocation(DustToStars.ID, product.name));
        return new ItemStack(item, product.count);
    }
}
