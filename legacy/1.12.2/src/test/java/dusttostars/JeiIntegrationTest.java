package dusttostars;

import static org.junit.Assert.*;

import mezz.jei.api.*;
import mezz.jei.api.gui.*;
import mezz.jei.api.ingredients.*;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.transfer.*;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

import org.junit.*;

import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;

public class JeiIntegrationTest {
    @BeforeClass
    public static void init() throws Exception {
        FactoryIntegrationTest.bootstrap();
    }

    private static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> method) {
        return type.cast(
                Proxy.newProxyInstance(
                        type.getClassLoader(),
                        new Class[] {type},
                        (p, m, a) -> method.apply(m.getName(), a)));
    }

    @Test
    public void registrationsAndPreviews() {
        Set<String> keys = new HashSet<>(), registered = new HashSet<>();
        List<Object> transfers = new ArrayList<>();
        IGuiHelper gui = mock(IGuiHelper.class, (n, a) -> null);
        Set<String> hidden = new HashSet<>(), info = new HashSet<>();
        IIngredientBlacklist blacklist =
                mock(
                        IIngredientBlacklist.class,
                        (n, a) -> {
                            if (n.equals("addIngredientToBlacklist"))
                                hidden.add(
                                        ((ItemStack) a[0]).getItem().getRegistryName().getPath());
                            return null;
                        });
        IJeiHelpers helpers =
                mock(
                        IJeiHelpers.class,
                        (n, a) ->
                                n.equals("getGuiHelper")
                                        ? gui
                                        : n.equals("getIngredientBlacklist") ? blacklist : null);
        IRecipeTransferRegistry transfer =
                mock(
                        IRecipeTransferRegistry.class,
                        (n, a) -> {
                            transfers.add(a[0]);
                            return null;
                        });
        DustJei plugin = new DustJei();
        plugin.registerCategories(
                mock(
                        IRecipeCategoryRegistration.class,
                        (n, a) -> {
                            if (n.equals("getJeiHelpers")) return helpers;
                            for (IRecipeCategory<?> c : (IRecipeCategory<?>[]) a[0])
                                assertTrue(keys.add(c.getUid()));
                            return null;
                        }));
        plugin.register(
                mock(
                        IModRegistry.class,
                        (n, a) -> {
                            if (n.equals("getJeiHelpers")) return helpers;
                            if (n.equals("getRecipeTransferRegistry")) return transfer;
                            if (n.equals("addIngredientInfo"))
                                info.add(((ItemStack) a[0]).getItem().getRegistryName().getPath());
                            if (n.equals("addRecipes")) {
                                registered.add((String) a[1]);
                                List<?> list = (List<?>) a[0];
                                assertFalse(list.isEmpty());
                                for (Object o : list) {
                                    DustJei.Row row = (DustJei.Row) o;
                                    if (a[1].toString().endsWith("chemical_processor"))
                                        assertEquals("200 mB feedstock", row.time);
                                    else assertTrue(!row.in.isEmpty() || !row.feed.isEmpty());
                                    assertTrue(
                                            !row.out.isEmpty()
                                                    || !row.products.isEmpty()
                                                    || a[1].toString().endsWith("_generator"));
                                    for (net.minecraftforge.fluids.FluidStack f : row.feed)
                                        assertNotNull(f.getFluid());
                                    for (net.minecraftforge.fluids.FluidStack f : row.products)
                                        assertNotNull(f.getFluid());
                                    for (ItemStack s : row.in)
                                        assertFalse(a[1].toString(), s.isEmpty());
                                    for (ItemStack s : row.out) {
                                        assertFalse(s.isEmpty());
                                        assertNull(s.getSubCompound(Hardware.KEY));
                                    }
                                    row.getIngredients(mock(IIngredients.class, (k, v) -> null));
                                }
                            }
                            return null;
                        }));
        assertEquals(
                new HashSet<>(
                        Arrays.asList("industrial_ssd", "advanced_ssd", "primitive_oil_processor")),
                hidden);
        assertTrue(
                info.containsAll(
                        Arrays.asList(
                                "primitive_chemical_processor",
                                "pebf_01",
                                "oil_extractor",
                                "oil_reserve_sensor")));
        assertEquals(23 + Plant.machines.size(), keys.size());
        assertEquals(keys, registered);
        assertEquals(1, transfers.size());
        assertTrue(transfers.get(0) instanceof DustJei.Transfer);
    }

    @Test
    public void allWorkbenchTransfers() {
        FactoryIntegrationTest.TestWorld world = new FactoryIntegrationTest.TestWorld();
        BlockPos p = new BlockPos(2, 64, 2);
        world.put(p, Electronics.BENCH);
        int index = 0;
        for (DustJei.Row row : DustJei.rows().get(DustJei.BENCH)) {
            Electronics.Bench b = new Electronics.Bench();
            b.setWorld(world);
            b.setPos(p);
            List<ItemStack> player = new ArrayList<>();
            for (ItemStack s : row.in) player.add(s.copy());
            assertTrue(BenchMenu.transfer(b, player, index, true));
            assertTrue(b.ready());
            assertEquals(index++, b.selected);
            assertTrue(b.inv.getStackInSlot(8).isEmpty());
            assertFalse(row.out.get(0).hasTagCompound());
        }
        assertEquals(Electronics.recipes.length, index);
    }
}
