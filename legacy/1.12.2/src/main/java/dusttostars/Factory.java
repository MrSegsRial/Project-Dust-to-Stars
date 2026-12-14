package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.*;

final class Factory {
    static Block sulfurOre;
    static Block line, pull, push, filter, large;

    static boolean pipe(Block b) {
        return b == ITEM_PIPE || b == line;
    }

    static boolean filter(Block b) {
        return b == FILTER || b == filter;
    }

    static Block EXTRACT,
            INSERT,
            ITEM_PIPE,
            FILTER,
            BELT,
            CRATE,
            INPUT,
            OUTPUT,
            PUMP,
            VALVE,
            REINFORCED,
            IMPROVED;
    static final String[] COMPONENTS = {
        "bronze_assembly",
        "steel_assembly",
        "mechanical_bearing",
        "steel_rotor",
        "copper_coil",
        "dense_iron_plate",
        "dense_steel_plate",
        "coke_residue",
        "steam_revolution_assembly"
    };
    static final List<Block> blocks = new ArrayList<>();
    static final List<Item> items = new ArrayList<>();

    static void register(IForgeRegistry<Block> registry) {
        Collections.addAll(
                blocks,
                ITEM_PIPE = new BronzePipe("item_pipe"),
                FILTER = new FactoryBlock.Nozzle("item_filter"),
                EXTRACT = new FactoryBlock.Nozzle("extraction_pipe"),
                INSERT = new FactoryBlock.Nozzle("insertion_pipe"),
                BELT = new FactoryBlock.Conveyor(),
                CRATE = new FactoryBlock("storage_crate"),
                INPUT = new FactoryBlock("input_hatch"),
                OUTPUT = new FactoryBlock("output_hatch"),
                PUMP = new FactoryBlock("bronze_pump"),
                VALVE = new FactoryBlock("bronze_valve"),
                REINFORCED =
                        new Block(Material.IRON)
                                .setHardness(5)
                                .setCreativeTab(DustToStars.TAB)
                                .setRegistryName(DustToStars.ID, "reinforced_casing")
                                .setTranslationKey("dusttostars.reinforced_casing"),
                IMPROVED = new Kiln(true, "improved_steel_smelter"));
        sulfurOre =
                new Block(Material.ROCK)
                        .setHardness(2.5f)
                        .setResistance(5)
                        .setCreativeTab(DustToStars.TAB)
                        .setRegistryName(DustToStars.ID, "sulfur_ore")
                        .setTranslationKey("dusttostars.sulfur_ore");
        sulfurOre.setHarvestLevel("pickaxe", 1);
        blocks.add(sulfurOre);
        Electrical.register(blocks);
        Plant.register(blocks);
        blocks.add(Electronics.BENCH);
        for (Block b : blocks) {
            registry.register(b);
            if (b instanceof Heavy)
                for (Heavy.Cell cell : ((Heavy) b).cells) registry.register(cell);
        }
    }

    static void prepare(List<Item> pending) {
        items.add(DustToStars.preparePart(pending, new Journal(), "quest_book"));
        for (Block b : blocks)
            pending.add(
                    (b == Plant.deposit || b == Reservoir.seep
                                    ? new ItemBlock(b) {
                                        @Override
                                        public net.minecraft.util.EnumActionResult onItemUse(
                                                net.minecraft.entity.player.EntityPlayer p,
                                                net.minecraft.world.World w,
                                                net.minecraft.util.math.BlockPos pos,
                                                net.minecraft.util.EnumHand h,
                                                net.minecraft.util.EnumFacing face,
                                                float x,
                                                float y,
                                                float z) {
                                            return net.minecraft.util.EnumActionResult.FAIL;
                                        }
                                    }
                                    : b instanceof Heavy
                                            ? new Heavy.Placement((Heavy) b)
                                            : new ItemBlock(b))
                            .setRegistryName(b.getRegistryName()));
        for (String id : Products.items)
            items.add(
                    DustToStars.preparePart(pending, Hardware.part(id), id)
                            .setCreativeTab(id.endsWith("_ssd") ? null : DustToStars.TAB));
        for (String name : Hardware.PARTS)
            items.add(DustToStars.preparePart(pending, Hardware.part(name), name));
        for (String name : COMPONENTS)
            items.add(DustToStars.preparePart(pending, new Item(), name));
    }

    static void tiles() {
        Electrical.tiles();
        GameRegistry.registerTileEntity(
                Quarry.Tile.class, new ResourceLocation("dusttostars:quarry"));
        GameRegistry.registerTileEntity(
                FactoryBlock.Large.class, new ResourceLocation("dusttostars:large"));
        GameRegistry.registerTileEntity(Plant.class, new ResourceLocation("dusttostars:plant"));
        GameRegistry.registerTileEntity(
                Electronics.Bench.class, new ResourceLocation("dusttostars:electronics_bench"));
        GameRegistry.registerTileEntity(
                FactoryBlock.Drive.class, new ResourceLocation("dusttostars:drive"));
        GameRegistry.registerTileEntity(
                FactoryBlock.Hatch.class, new ResourceLocation("dusttostars:hatch"));
        GameRegistry.registerTileEntity(
                FactoryBlock.Crate.class, new ResourceLocation("dusttostars:crate"));
    }
}
