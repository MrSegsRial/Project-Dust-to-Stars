package dusttostars;

import static dusttostars.DustToStars.*;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.*;
import net.minecraftforge.registries.*;

import java.util.*;
import java.util.function.Supplier;

final class SteamWorks {
    enum Kind {
        BOILER("primitive_steam_boiler"),
        PRESS(MachineKind.PRESS),
        CRUSHER(MachineKind.CRUSHER),
        ROLLER(MachineKind.ROLLER),
        CUTTER(MachineKind.CUTTER),
        MIXER(MachineKind.MIXER),
        COMPRESSOR(MachineKind.COMPRESSOR),
        FURNACE(MachineKind.FURNACE),
        WASHER(MachineKind.WASHER),
        PUMP("bronze_pump"),
        TANK("steam_tank_controller"),
        COKE("coke_oven"),
        STEEL("steel_smelter"),
        ADVANCED("improved_steel_smelter"),
        CRATE("storage_crate"),
        EXTRACT("extraction_pipe"),
        INSERT("insertion_pipe"),
        FILTER("item_filter"),
        BELT("mechanical_conveyor"),
        IN("input_hatch"),
        OUT("output_hatch"),
        TURBINE("primitive_steam_turbine", PowerGrid.Role.SOURCE, 200, 2000, null),
        BATTERY("basic_energy_storage", PowerGrid.Role.STORAGE, 400, 60000, null),
        ELECTRIC_FURNACE("electric_furnace", PowerGrid.Role.LOAD, 160, 960, MachineKind.FURNACE),
        ELECTRIC_CRUSHER("electric_crusher", PowerGrid.Role.LOAD, 160, 960, MachineKind.CRUSHER),
        E_PRESS("electric_press", PowerGrid.Role.LOAD, 320, 320, MachineKind.PRESS),
        E_ROLLER("electric_roller", PowerGrid.Role.LOAD, 320, 320, MachineKind.ROLLER),
        E_CUTTER("electric_wire_cutter", PowerGrid.Role.LOAD, 320, 320, MachineKind.CUTTER),
        E_MIXER("electric_mixer", PowerGrid.Role.LOAD, 320, 320, MachineKind.MIXER),
        E_COMPRESSOR("electric_compressor", PowerGrid.Role.LOAD, 320, 320, MachineKind.COMPRESSOR),
        E_WASHER("electric_ore_washer", PowerGrid.Role.LOAD, 320, 320, MachineKind.WASHER),
        PEBF("pebf_01", PowerGrid.Role.LOAD, 3200, 3200, MachineKind.BLAST),
        PARTS("component_fabricator", PowerGrid.Role.LOAD, 320, 320, null),
        CHIPS("electronics_assembler", PowerGrid.Role.LOAD, 320, 320, null),
        COAL("coal_generator", PowerGrid.Role.SOURCE, 600, 6000, null),
        INDUSTRIAL_STORAGE("industrial_energy_storage", PowerGrid.Role.STORAGE, 4800, 600000, null),
        ASSEMBLY("industrial_assembly_machine", PowerGrid.Role.LOAD, 640, 640, null),
        EXTRACTOR("oil_extractor", PowerGrid.Role.LOAD, 320, 320, null),
        HEATER("heating_tower", PowerGrid.Role.LOAD, 700, 700, null),
        REFINERY("oil_refinery", PowerGrid.Role.LOAD, 800, 800, null),
        POLYMER("primitive_chemical_processor", PowerGrid.Role.LOAD, 320, 320, null),
        CHEM("chemical_processor", PowerGrid.Role.LOAD, 320, 320, null),
        BLENDER("chemical_mixer", PowerGrid.Role.LOAD, 640, 640, null),
        PETROL("crude_oil_generator", PowerGrid.Role.SOURCE, 1200, 12000, null),
        DIESEL_ENGINE("diesel_generator", PowerGrid.Role.SOURCE, 1800, 18000, null),
        PUMP_E("industrial_pump", PowerGrid.Role.LOAD, 160, 160, null),
        SPLITTER("electrolysis_plant", PowerGrid.Role.LOAD, 2400, 2400, null),
        BANK("industrial_fluid_tank"),
        VAULT("massive_fluid_tank"),
        PHOTO("primitive_photolithography_machine", PowerGrid.Role.LOAD, 2400, 2400, null),
        ION("primitive_ion_implanter", PowerGrid.Role.LOAD, 1800, 1800, null),
        DICE("wafer_dicer", PowerGrid.Role.LOAD, 960, 960, null),
        HOST("primitive_computer", PowerGrid.Role.LOAD, 720, 720, null),
        SERVER("primitive_server", PowerGrid.Role.LOAD, 720, 720, null),
        LAB("central_research_station", PowerGrid.Role.LOAD, 40, 40, null),
        BENCH("primitive_electronics_workbench"),
        O1("star_quarry_o1", PowerGrid.Role.LOAD, 2400, 2400, null),
        K1("star_quarry_k1", PowerGrid.Role.LOAD, 3200, 3200, null),
        S1("star_quarry_s1", PowerGrid.Role.LOAD, 4800, 4800, null);

        boolean steel() {
            return switch (this) {
                case EXTRACTOR,
                        HEATER,
                        REFINERY,
                        POLYMER,
                        CHEM,
                        BLENDER,
                        PETROL,
                        DIESEL_ENGINE,
                        PUMP_E,
                        SPLITTER,
                        BANK,
                        VAULT -> true;
                default -> false;
            };
        }

        boolean engine() {
            return this == PETROL || this == DIESEL_ENGINE;
        }

        boolean reservoir() {
            return this == BANK || this == VAULT;
        }

        boolean chemistry() {
            return this == CHEM || this == POLYMER || this == BLENDER;
        }

        boolean quarry() {
            return this == O1 || this == K1 || this == S1;
        }

        boolean fab() {
            return this == PHOTO || this == ION || this == DICE;
        }

        boolean automated() {
            return this == PARTS || this == CHIPS;
        }

        boolean frontier() {
            return automated()
                    || this == LAB
                    || this == SERVER
                    || this == BENCH
                    || this == ASSEMBLY
                    || quarry()
                    || fab()
                    || this == HOST;
        }

        int width() {
            return this == O1 ? 32 : this == K1 ? 24 : 16;
        }

        int interval() {
            return this == O1 ? 80 : this == K1 ? 40 : 20;
        }

        record Spec(PowerGrid.Role role, int watts, int joules) {}

        final Spec spec;

        Kind(String key, PowerGrid.Role role, int watts, int joules, MachineKind m) {
            id = key;
            machine = m;
            spec = new Spec(role, watts, joules);
        }

        boolean electric() {
            return spec != null;
        }

        boolean battery() {
            return electric() && spec.role == PowerGrid.Role.STORAGE;
        }

        int duration() {
            return switch (this) {
                case ELECTRIC_FURNACE -> 60;
                case ELECTRIC_CRUSHER, E_COMPRESSOR -> 40;
                case E_PRESS, E_ROLLER -> 16;
                case E_CUTTER -> 8;
                case E_MIXER, E_WASHER -> 32;
                case PARTS -> 30;
                case CHIPS -> 100;
                default -> machine.ticks;
            };
        }

        final String id;
        final MachineKind machine;

        Kind(String id) {
            this.id = id;
            spec = null;
            machine = null;
        }

        Kind(MachineKind m) {
            id = m.id;
            spec = null;
            machine = m;
        }

        boolean kiln() {
            return this == COKE || this == STEEL || this == ADVANCED;
        }

        boolean endpoint() {
            return this == EXTRACT || this == INSERT || this == FILTER;
        }

        boolean water() {
            return this == BOILER || this == WASHER || this == E_WASHER;
        }

        boolean fluid() {
            if (electric()) return this == TURBINE || this == E_WASHER;
            return this == PUMP || this == TANK || this == BOILER || machine != null;
        }

        boolean passive() {
            return this == BENCH
                    || battery()
                    || this == CRATE
                    || this == INSERT
                    || this == TANK
                    || this == IN
                    || this == OUT;
        }
    }

    static final Map<Kind, RegistryObject<Block>> units = new EnumMap<>(Kind.class);
    static final DeferredRegister<BlockEntityType<?>> entities =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    static final DeferredRegister<MenuType<?>> menus =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    static final DeferredRegister<FluidType> types =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, ID);
    static final DeferredRegister<Fluid> fluids =
            DeferredRegister.create(ForgeRegistries.FLUIDS, ID);
    static final RegistryObject<FluidType> gas = types.register("steam", () -> new SteamType());
    static final RegistryObject<FlowingFluid> steam =
            fluids.register("steam", () -> new ForgeFlowingFluid.Source(properties()));
    static final RegistryObject<FlowingFluid> flow =
            fluids.register("flowing_steam", () -> new ForgeFlowingFluid.Flowing(properties()));

    private static ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(gas, steam, flow);
    }

    static final RegistryObject<BlockEntityType<SteamUnit>> type =
            entities.register(
                    "steam_unit",
                    () ->
                            BlockEntityType.Builder.of(
                                            SteamUnit::new,
                                            units.values().stream()
                                                    .map(RegistryObject::get)
                                                    .toArray(Block[]::new))
                                    .build(null));
    static final RegistryObject<MenuType<SteamMenu>> menu =
            menus.register(
                    "steam",
                    () ->
                            IForgeMenuType.create(
                                    (id, inv, buf) ->
                                            new SteamMenu(
                                                    id,
                                                    inv,
                                                    (SteamUnit)
                                                            inv.player
                                                                    .level()
                                                                    .getBlockEntity(
                                                                            buf.readBlockPos()))));

    static RegistryObject<Block> block(String name, Supplier<Block> factory) {
        var entry = BLOCKS.register(name, factory);
        catalog.put(
                name,
                ITEMS.register(name, () -> new BlockItem(entry.get(), new Item.Properties())));
        return entry;
    }

    static Block block(String key) {
        return Block.byItem(item(key));
    }

    static void part(String name) {
        if (!catalog.containsKey(name))
            catalog.put(name, ITEMS.register(name, () -> new Item(new Item.Properties())));
    }

    static void register(IEventBus bus) {
        for (String metal : MachineKind.METALS)
            if (!metal.equals("tungsten"))
                for (String suffix : List.of("plate", "rod", "sheet", "wire", "dust", "gear"))
                    part(metal + "_" + suffix);
        for (String name :
                List.of(
                        "ash",
                        "coke",
                        "fireclay",
                        "crushed_stone",
                        "coal_dust",
                        "coke_residue",
                        "steel_ingot",
                        "dense_iron_plate",
                        "dense_steel_plate",
                        "mechanical_bearing",
                        "copper_coil",
                        "steel_assembly",
                        "steel_rotor",
                        "steam_revolution_assembly")) part(name);
        for (String name : List.of("steam_tank_casing", "refractory_bricks", "reinforced_casing"))
            block(name, () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
        block("bronze_pipe", () -> new LineBlock(true));
        block("item_pipe", () -> new LineBlock(false));
        block("bronze_valve", LineBlock.Valve::new);
        block("primitive_cable", () -> new LineBlock.Cable(400));
        block("industrial_cable", () -> new LineBlock.Cable(4800));
        for (String id :
                List.of(
                        "silica_dust",
                        "raw_silicon",
                        "purified_silicon",
                        "silicon_ingot",
                        "primitive_silicon_die",
                        "sulfur",
                        "copper_contact",
                        "etched_die",
                        "industrial_alloy",
                        "insulated_coil")) part(id);
        for (String form : List.of("ingot", "plate", "rod", "sheet", "wire", "gear"))
            part("tungsten_" + form);
        block("advanced_industrial_cable", () -> new LineBlock.Cable(12000));
        part("rubber");
        part("data_connector");
        ProcessFluid.register();
        OilField.register();
        for (String key :
                List.of("aether_g", "flux_d", "fuel_catalyst", "plastic", "synthetic_rubber"))
            part(key);
        block("steel_fluid_pipe", LineBlock.Steel::new);
        Fabrication.register();
        Computing.register();
        block("primitive_data_cable", LineBlock.Data::new);
        for (Kind kind : Kind.values()) units.put(kind, block(kind.id, () -> new SteamBlock(kind)));
        types.register(bus);
        fluids.register(bus);
        entities.register(bus);
        menus.register(bus);
    }
}
