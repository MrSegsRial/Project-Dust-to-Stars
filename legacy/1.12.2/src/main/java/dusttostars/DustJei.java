package dusttostars;

import static dusttostars.Petroleum.*;

import mezz.jei.api.*;
import mezz.jei.api.gui.*;
import mezz.jei.api.ingredients.*;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.transfer.*;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

import java.math.BigDecimal;
import java.util.*;

// JEI discovers this class by annotation. The mod's startup path never references it.
@JEIPlugin
public final class DustJei implements IModPlugin {
    static final String BENCH = Electronics.NAME;

    static String uid(String key) {
        return DustToStars.ID + "." + key;
    }

    static ItemStack stack(String id, int count) {
        return new ItemStack(Journal.item(id), count);
    }

    static ItemStack one(String id) {
        return stack(id, 1);
    }

    static List<String> keys() {
        List<String> keys =
                new ArrayList<>(
                        Arrays.asList(
                                "manual_anvil",
                                "hammer_crushing",
                                "coke_oven",
                                "steel_smelter",
                                "improved_steel_smelter",
                                "electric_furnace",
                                "electric_crusher",
                                BENCH));
        for (MachineKind m : MachineKind.values()) keys.add(m.id);
        keys.addAll(Plant.machines.keySet());
        Collections.addAll(keys, BOILER, TOWER, REFINERY, MIXER, A, B, Fabrication.GAS);
        return keys;
    }

    static final class Row implements IRecipeWrapper {
        final List<ItemStack> in, out;
        final String time, info;
        final List<FluidStack> feed = new ArrayList<>(), products = new ArrayList<>();

        Row fluids(int[] input, int... output) {
            for (int n = 0; n < input.length; n += 2)
                feed.add(new FluidStack(Petroleum.fluids[input[n]], input[n + 1]));
            for (int n = 0; n < output.length; n += 2)
                products.add(new FluidStack(Petroleum.fluids[output[n]], output[n + 1]));
            return this;
        }

        Row(String time, String info, List<ItemStack> out, ItemStack... inputs) {
            this.in = Arrays.asList(inputs);
            this.out = out;
            this.time = time;
            Research.Job gate =
                    out.isEmpty()
                            ? null
                            : Technology.required(out.get(0).getItem().getRegistryName().getPath());
            this.info = gate == null ? info : "Requires " + gate.title;
        }

        @Override
        public void getIngredients(IIngredients i) {
            if (!feed.isEmpty()) i.setInputs(VanillaTypes.FLUID, feed);
            if (!products.isEmpty()) i.setOutputs(VanillaTypes.FLUID, products);
            if (!in.isEmpty()) i.setInputs(VanillaTypes.ITEM, in);
            if (!out.isEmpty()) i.setOutputs(VanillaTypes.ITEM, out);
        }

        @Override
        public void drawInfo(Minecraft mc, int width, int height, int x, int y) {
            if (!products.isEmpty() || !out.isEmpty())
                mc.fontRenderer.drawString("->", feed.isEmpty() ? 86 : 72, 16, 0x525252);
            else mc.fontRenderer.drawString("-> Power", 68, 16, 0x525252);
            mc.fontRenderer.drawString(time, 2, 43, 0x333333);
            net.minecraft.client.renderer.GlStateManager.pushMatrix();
            float scale = Math.min(1f, 142f / Math.max(1, mc.fontRenderer.getStringWidth(info)));
            net.minecraft.client.renderer.GlStateManager.translate(2, 55, 0);
            net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1);
            mc.fontRenderer.drawString(info, 0, 0, 0x333333);
            net.minecraft.client.renderer.GlStateManager.popMatrix();
        }
    }

    static Row electric(boolean crusher, ItemStack in, ItemStack out) {
        int ticks = crusher ? Electrical.crushTicks : Electrical.ticks;
        long watts = crusher ? Electrical.crushW : Electrical.consumption;
        BigDecimal seconds = BigDecimal.valueOf(ticks).divide(BigDecimal.valueOf(20));
        return new Row(
                seconds.toPlainString() + " s  /  " + watts + " W",
                seconds.multiply(BigDecimal.valueOf(watts)).toPlainString() + " J",
                Collections.singletonList(out),
                in);
    }

    static Map<String, List<Row>> rows() {
        Map<String, List<Row>> table = new LinkedHashMap<>();
        for (String key : keys()) table.put(key, new ArrayList<>());
        for (int i = 0; i < 3; i++) {
            ItemStack hammer =
                    new ItemStack(DustToStars.HAMMERS[i], 1, OreDictionary.WILDCARD_VALUE);
            for (String m : DustToStars.PLATE_METALS)
                if (!m.equals("tungsten"))
                    table.get("manual_anvil")
                            .add(
                                    new Row(
                                            "Sneak-use ingot on anvil",
                                            new int[] {8, 6, 3}[i] + " hammer strikes",
                                            Collections.singletonList(one(m + "_plate")),
                                            one(MachineKind.base(m) + "_ingot"),
                                            hammer));
            for (String m : new String[] {"copper", "tin"}) {
                table.get("hammer_crushing")
                        .add(
                                new Row(
                                        "Craft with hammer",
                                        "4 durability",
                                        Collections.singletonList(one(m + "_dust")),
                                        one(m + "_ingot"),
                                        hammer));
                table.get("hammer_crushing")
                        .add(
                                new Row(
                                        "Mine ore with hammer",
                                        "1-3 dust per block",
                                        Collections.singletonList(one(m + "_dust")),
                                        one(m + "_ore"),
                                        hammer));
            }
        }
        for (MachineKind kind : MachineKind.values()) {
            for (Map.Entry<String, MachineKind.Product> e : kind.recipes.entrySet()) {
                ItemStack input = stack(e.getKey(), kind.inputCount()),
                        out = MachineParts.output(e.getValue());
                ItemStack[] inputs =
                        kind == MachineKind.MIXER
                                ? new ItemStack[] {input, one("tin_dust")}
                                : new ItemStack[] {input};
                table.get(kind.id).add(steam(kind, inputs, out));
                if (kind == MachineKind.CRUSHER)
                    table.get("electric_crusher").add(electric(true, input, out));
            }
        }
        for (Map.Entry<ItemStack, ItemStack> e :
                FurnaceRecipes.instance().getSmeltingList().entrySet()) {
            if (MachineParts.refractory(e.getKey())
                    || e.getKey().isEmpty()
                    || e.getValue().isEmpty()) continue;
            ItemStack in = e.getKey().copy();
            in.setCount(1);
            table.get("steam_furnace")
                    .add(steam(MachineKind.FURNACE, new ItemStack[] {in}, e.getValue()));
            table.get("electric_furnace").add(electric(false, in, e.getValue()));
        }
        table.get("electric_furnace")
                .add(electric(false, one("dense_steel_plate"), one("industrial_alloy")));
        table.get("electric_furnace").add(electric(false, one("silica_dust"), one("raw_silicon")));
        table.get("electric_furnace")
                .add(electric(false, one("purified_silicon"), one("silicon_ingot")));
        table.get("coke_oven")
                .add(
                        new Row(
                                "15 s  /  hollow 3x3x3",
                                "25 brick blocks",
                                Arrays.asList(one("coke"), one("coke_residue")),
                                one("minecraft:coal")));
        for (int n : new int[] {1, 4})
            table.get(n == 1 ? "steel_smelter" : "improved_steel_smelter")
                    .add(
                            new Row(
                                    "30 s  /  hollow 3x3x3",
                                    n == 1 ? "25 refractory bricks" : "25 reinforced casings",
                                    Collections.singletonList(stack("steel_ingot", n)),
                                    stack("minecraft:iron_ingot", n),
                                    stack("coke", n)));
        for (Electronics.Recipe r : Electronics.recipes) {
            ItemStack[] inputs = new ItemStack[r.inputs.size()];
            for (int i = 0; i < inputs.length; i++) inputs[i] = r.part(i).copy();
            table.get(BENCH)
                    .add(
                            new Row(
                                    "Manual  /  " + r.clicks + " clicks",
                                    "No electricity",
                                    Collections.singletonList(r.product()),
                                    inputs));
        }
        Plant.machines.forEach(
                (machine, recipes) -> {
                    for (Electronics.Recipe recipe : recipes) {
                        ItemStack[] inputs = new ItemStack[recipe.inputs.size()];
                        for (int i = 0; i < inputs.length; i++) inputs[i] = recipe.part(i).copy();
                        String detail =
                                Fabrication.fab(machine)
                                        ? Petroleum.watts(machine)
                                                + " W / "
                                                + (machine.equals(Fabrication.PHOTO)
                                                        ? "Reusable print"
                                                        : machine.equals(Fabrication.DICE)
                                                                ? "1 casing per die"
                                                                : "5 s")
                                        : machine.equals("pebf_01")
                                                ? "3200 W / 30 s"
                                                : machine.endsWith("chemical_processor")
                                                        ? "200 mB feedstock"
                                                        : machine.equals("electric_ore_washer")
                                                                ? "250 mB water"
                                                                : "320 W";
                        table.get(machine)
                                .add(
                                        new Row(
                                                detail,
                                                Technology.required(recipe.output) != null
                                                        ? Technology.required(recipe.output).title
                                                        : Technology.required(machine).title,
                                                Collections.singletonList(recipe.product()),
                                                inputs));
                    }
                });
        for (String name : new String[] {"chemical_processor", "primitive_chemical_processor"})
            for (Row row : table.get(name)) row.fluids(new int[] {FEED, 200});
        for (String key : new String[] {BOILER, TOWER, REFINERY, MIXER}) {
            Industry.Batch[] batches =
                    key.equals(MIXER)
                            ? Industry.mixes
                            : new Industry.Batch[] {
                                key.equals(BOILER)
                                        ? Industry.heat
                                        : key.equals(TOWER) ? Industry.tower : Industry.refine
                            };
            for (Industry.Batch b : batches) {
                String duration =
                        b.ticks / 20
                                + " s / "
                                + (key.equals(BOILER) ? "5600 J fuel" : watts(key) + " W");
                Row row =
                        new Row(
                                duration,
                                Research.index.get(b.gate).title,
                                Collections.emptyList(),
                                b.ingredient == null
                                        ? new ItemStack[0]
                                        : new ItemStack[] {one(b.ingredient)});
                table.get(key).add(row.fluids(b.from, b.to));
            }
        }
        Row gas =
                new Row(
                        "30 s / 2400 W",
                        Technology.required(Fabrication.GAS).title,
                        Collections.emptyList());
        gas.feed.add(new FluidStack(FluidRegistry.WATER, 1000));
        table.get(Fabrication.GAS).add(gas.fluids(new int[0], HYDROGEN, 2000, OXYGEN, 1000));
        Row steamRow =
                new Row(
                        "1 s / solid or liquid fuel",
                        Technology.required(BOILER).title,
                        Collections.emptyList());
        steamRow.feed.add(new FluidStack(FluidRegistry.WATER, 120));
        steamRow.products.add(new FluidStack(FluidRegistry.getFluid("steam"), 1200));
        table.get(BOILER).add(steamRow);
        for (String key : new String[] {A, B})
            for (Fuel f : fuels)
                if (f.accepts(key))
                    table.get(key)
                            .add(
                                    new Row(
                                                    watts(key) + " W / " + f.joules + " J",
                                                    Technology.required(key).title,
                                                    Collections.emptyList())
                                            .fluids(new int[] {f.channel, 1000}));
        return table;
    }

    static Row steam(MachineKind k, ItemStack[] in, ItemStack out) {
        return new Row(
                k.ticks / 20 + " s  /  " + k.ticks * MachineKind.STEAM_PER_TICK + " mB steam",
                k == MachineKind.WASHER ? "250 mB water" : "",
                Collections.singletonList(out),
                in);
    }

    static final class Category implements IRecipeCategory<Row> {
        final String key;
        final IDrawable bg, slot;

        Category(IGuiHelper h, String k) {
            key = k;
            bg = h.createBlankDrawable(148, 68);
            slot = h.getSlotDrawable();
        }

        public String getUid() {
            return uid(key);
        }

        public String getModName() {
            return "Project Dust to Stars";
        }

        public String getTitle() {
            return key.equals("manual_anvil")
                    ? "Manual Anvil"
                    : key.equals("hammer_crushing")
                            ? "Hammer Crushing"
                            : key.equals(BENCH)
                                    ? "Electronics Workbench"
                                    : one(key).getDisplayName();
        }

        public IDrawable getBackground() {
            return bg;
        }

        public void setRecipe(IRecipeLayout l, Row row, IIngredients ingredients) {
            IGuiItemStackGroup g = l.getItemStacks();
            if (!row.feed.isEmpty()) {
                IGuiFluidStackGroup liquids = l.getFluidStacks();
                for (int i = 0; i < row.feed.size(); i++) {
                    FluidStack fluid = row.feed.get(i);
                    liquids.init(i, true, 46 - i * 20, 5, 15, 28, fluid.amount, false, null);
                    liquids.set(i, fluid);
                }
                for (int i = 0; i < row.products.size(); i++) {
                    FluidStack fluid = row.products.get(i);
                    liquids.init(4 + i, false, 90 + i * 19, 5, 15, 28, fluid.amount, false, null);
                    liquids.set(4 + i, fluid);
                }
                liquids.addTooltipCallback(
                        (slot, input, stack, lines) -> {
                            for (Fuel fuel : fuels)
                                if (stack.getFluid() == fluids[fuel.channel])
                                    lines.add(fuel.tooltip());
                        });
            }
            for (int i = 0; i < row.in.size(); i++) {
                g.init(i, true, 2 + 20 * (i % 4), 1 + 20 * (i / 4));
                g.setBackground(i, slot);
                g.set(i, row.in.get(i));
            }
            for (int i = 0; i < row.out.size(); i++) {
                g.init(8 + i, false, 106 + i * 20, 11);
                g.setBackground(8 + i, slot);
                g.set(8 + i, row.out.get(i));
            }
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration reg) {
        for (String k : keys())
            reg.addRecipeCategories(new Category(reg.getJeiHelpers().getGuiHelper(), k));
    }

    @Override
    public void register(IModRegistry reg) {
        if (reg.getJeiHelpers() != null && reg.getJeiHelpers().getIngredientBlacklist() != null)
            for (String id :
                    new String[] {"industrial_ssd", "advanced_ssd", "primitive_oil_processor"})
                reg.getJeiHelpers().getIngredientBlacklist().addIngredientToBlacklist(one(id));
        for (String name :
                new String[] {
                    "pebf_01", "primitive_chemical_processor", "oil_extractor", "oil_reserve_sensor"
                }) reg.addIngredientInfo(one(name), ItemStack.class, "dusttostars.info." + name);
        rows().forEach(
                        (key, list) -> {
                            reg.addRecipes(list, uid(key));
                            if (key.equals("hammer_crushing"))
                                for (net.minecraft.item.Item h : DustToStars.HAMMERS)
                                    reg.addRecipeCatalyst(new ItemStack(h), uid(key));
                            else
                                reg.addRecipeCatalyst(
                                        one(key.equals("manual_anvil") ? "minecraft:anvil" : key),
                                        uid(key));
                        });
        reg.getRecipeTransferRegistry()
                .addRecipeTransferHandler(
                        new Transfer(reg.getJeiHelpers().recipeTransferHandlerHelper()),
                        uid(BENCH));
    }

    static class Transfer implements IRecipeTransferHandler<BenchMenu> {
        final IRecipeTransferHandlerHelper errors;

        Transfer(IRecipeTransferHandlerHelper helper) {
            errors = helper;
        }

        public Class<BenchMenu> getContainerClass() {
            return BenchMenu.class;
        }

        public IRecipeTransferError transferRecipe(
                BenchMenu c,
                IRecipeLayout layout,
                EntityPlayer player,
                boolean max,
                boolean commit) {
            IGuiIngredient<ItemStack> out = layout.getItemStacks().getGuiIngredients().get(8);
            if (out == null || out.getDisplayedIngredient() == null)
                return errors.createInternalError();
            for (int i = 0; i < Electronics.recipes.length; i++) {
                if (Electronics.recipes[i].product().getItem()
                        != out.getDisplayedIngredient().getItem()) continue;
                if (!BenchMenu.transfer(c.bench, player.inventory.mainInventory, i, false))
                    return errors.createUserErrorWithTooltip(
                            "Clear unmatched slots and check quantities");
                if (commit)
                    Minecraft.getMinecraft().playerController.sendEnchantPacket(c.windowId, -1 - i);
                return null;
            }
            return errors.createInternalError();
        }
    }
}
