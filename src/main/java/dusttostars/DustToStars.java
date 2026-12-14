package dusttostars;

import com.mojang.serialization.Codec;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Mod(DustToStars.ID)
public final class DustToStars {
    public static final String ID = "dusttostars";
    static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);
    static final Map<String, RegistryObject<Item>> catalog = new LinkedHashMap<>();

    static ResourceLocation id(String path) {
        return new ResourceLocation(ID, path);
    }

    static Item item(String path) {
        return catalog.get(path).get();
    }

    private static void block(String name, Block base) {
        RegistryObject<Block> block =
                BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.copy(base)));
        catalog.put(
                name,
                ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties())));
    }

    private static void hammer(String name, int tier, int durability) {
        catalog.put(name, ITEMS.register(name, () -> new Hammer(tier, durability)));
    }

    public DustToStars() {
        hammer("stone_hammer", 0, 256);
        hammer("iron_hammer", 1, 576);
        hammer("diamond_hammer", 2, 576);
        for (String ore : List.of("tin", "lead", "sulfur", "tungsten"))
            block(ore + "_ore", Blocks.IRON_ORE);
        for (String name :
                List.of(
                        "copper_dust",
                        "tin_dust",
                        "bronze_dust",
                        "tin_ingot",
                        "lead_ingot",
                        "bronze_ingot",
                        "copper_plate",
                        "tin_plate",
                        "lead_plate",
                        "iron_plate",
                        "gold_plate",
                        "bronze_plate",
                        "iron_gear",
                        "iron_bearing",
                        "iron_piston",
                        "bronze_gear",
                        "bronze_bearing",
                        "bronze_piston",
                        "bronze_assembly")) {
            catalog.put(name, ITEMS.register(name, () -> new Item(new Item.Properties())));
        }
        block("bronze_machine_casing", Blocks.IRON_BLOCK);
        MODIFIERS.register("hammer_crushing", () -> Hammer.Drops.CODEC);
        TABS.register(
                "industry",
                () ->
                        CreativeModeTab.builder()
                                .title(Component.translatable("itemGroup.dusttostars"))
                                .icon(() -> new ItemStack(item("bronze_assembly")))
                                .displayItems(
                                        (params, out) ->
                                                catalog.values()
                                                        .forEach(entry -> out.accept(entry.get())))
                                .build());
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        SteamWorks.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        MODIFIERS.register(bus);
        TABS.register(bus);
    }
}
