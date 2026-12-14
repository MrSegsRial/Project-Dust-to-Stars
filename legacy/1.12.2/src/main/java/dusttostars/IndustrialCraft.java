package dusttostars;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.crafting.*;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public final class IndustrialCraft extends ShapelessRecipes {
    final String output;

    static NonNullList<Ingredient> ingredients(Electronics.Recipe r) {
        NonNullList<Ingredient> list = NonNullList.create();
        r.inputs.forEach(
                (key, n) -> {
                    Ingredient part = Ingredient.fromItem(Journal.item(key));
                    for (int i = 0; i < n; i++) list.add(part);
                });
        return list;
    }

    IndustrialCraft(Electronics.Recipe r) {
        super("", r.product(), ingredients(r));
        output = r.output;
        setRegistryName(DustToStars.ID, output);
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> e) {
        for (Electronics.Recipe r : Electronics.recipes)
            if (r.output.equals("steel_fluid_pipe"))
                e.getRegistry().register(new IndustrialCraft(r));
    }

    @Override
    public boolean matches(InventoryCrafting inv, World w) {
        if (!super.matches(inv, w)) return false;
        if (w.isRemote || Technology.allows(w, output, false)) return true;
        for (EntityPlayer p : w.playerEntities)
            if (p.isCreative() && p.openContainer != null)
                for (Slot slot : p.openContainer.inventorySlots)
                    if (slot.inventory == inv) return true;
        return false;
    }
}
