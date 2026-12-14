package dusttostars;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber(modid = DustToStars.ID)
public class Journal extends Item {
    public Journal() {
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
        if (!w.isRemote) p.openGui(DustToStars.instance, 4, w, 0, 0, 0);
        return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(h));
    }

    static NBTTagCompound data(EntityPlayer p) {
        NBTTagCompound root = p.getEntityData();
        if (!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG))
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        NBTTagCompound tag = root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!tag.hasKey("DustAtlas")) tag.setTag("DustAtlas", new NBTTagCompound());
        return tag.getCompoundTag("DustAtlas");
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        EntityPlayer p = e.player;
        if (!p.world.isRemote) observe(p);
        if (!p.world.isRemote && !data(p).getBoolean("issued")) {
            data(p).setBoolean("issued", true);
            ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(item("quest_book")));
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.player.world.isRemote) observe(event.player);
    }

    private static void observe(EntityPlayer p) {
        p.inventoryContainer.addListener(
                new IContainerListener() {
                    public void sendAllContents(Container c, NonNullList<ItemStack> stacks) {
                        for (int i = 9; i < stacks.size(); i++)
                            sendSlotContents(c, i, stacks.get(i));
                    }

                    public void sendSlotContents(Container c, int i, ItemStack stack) {
                        if (i < 9 || stack.isEmpty()) return;
                        ResourceLocation name = stack.getItem().getRegistryName();
                        if (name == null || !DustToStars.ID.equals(name.getNamespace())) return;
                        Quest q = industrialTargets.get(name.getPath());
                        if (q != null && q.matches(stack))
                            data(p).setBoolean("seen_" + q.target, true);
                    }

                    public void sendWindowProperty(Container c, int i, int v) {}

                    public void sendAllWindowProperties(Container c, IInventory inv) {}
                });
    }

    static Item item(String id) {
        return Item.REGISTRY.getObject(
                new ResourceLocation(id.contains(":") ? id : "dusttostars:" + id));
    }

    static class Quest {
        final String target, title, body, reward;
        final int count;
        final int[] needs;
        final String prefix;
        private Item cached;

        Quest(String t, String name, String b, String r, int n, int... parents) {
            needs = parents;
            target = t;
            prefix =
                    t.matches("(p4|p8|p16|m16|printed_p16|functional_p16)_[0-9]+")
                            ? t.substring(0, t.lastIndexOf('_') + 1)
                            : null;
            title = name;
            body = b;
            reward = r;
            count = n;
        }

        boolean matches(ItemStack s) {
            if (s.isEmpty()) return false;
            ResourceLocation loc = s.getItem().getRegistryName();
            if (cached == null) cached = item(target);
            if (s.getItem() != cached) {
                if (loc == null || !DustToStars.ID.equals(loc.getNamespace())) return false;
                String key = loc.getPath();
                if (!(target.equals("word_motherboard") && key.equals("expanded_word_motherboard")
                        || target.equals("star_quarry_o1") && key.startsWith("star_quarry_")
                        || prefix != null && key.startsWith(prefix))) return false;
            }
            if (s.getItem() instanceof Hardware)
                return ((Hardware) s.getItem()).valid(s.getSubCompound(Hardware.KEY));
            if (target.startsWith("printed_") || target.startsWith("functional_")) {
                NBTTagCompound lot = s.getTagCompound();
                return lot != null
                        && lot.hasKey("Lot")
                        && loc.getPath()
                                .equals(
                                        target.substring(0, target.indexOf('_') + 1)
                                                + lot.getString("DieModel"));
            }
            return true;
        }

        int status(EntityPlayer p) {
            if (data(p).getBoolean(target)) return 2;
            for (int n : needs) if (!data(p).getBoolean(quests[n].target)) return 3;
            if (needs.length > 0 && !Technology.allows(p.world, target, p.isCreative())) return 3;
            return has(p) ? 1 : 0;
        }

        boolean has(EntityPlayer p) {
            if (data(p).getBoolean("seen_" + target)) return true;
            if (matches(p.getHeldItemOffhand())) return true;
            for (ItemStack s : p.inventory.mainInventory) if (matches(s)) return true;
            return false;
        }
    }

    static final Quest[] quests = {
        new Quest(
                "stone_hammer",
                "First strike",
                "Craft a stone hammer. Use it to mine copper and tin ore for dust. Search"
                        + " @dusttostars in JEI for crafting grids.",
                "minecraft:torch",
                6),
        new Quest(
                "copper_dust",
                "Red earth",
                "Mine copper with your hammer or craft a copper ingot with a hammer. Save three"
                        + " dusts for each batch of bronze.",
                "minecraft:coal",
                2),
        new Quest(
                "tin_dust",
                "Soft silver",
                "Look for tin underground. Hammer its ore or combine a tin ingot with a hammer."
                        + " Keep this dust out of the furnace.",
                "minecraft:bread",
                2),
        new Quest(
                "bronze_ingot",
                "An alloy",
                "Mix three copper dusts and one tin dust anywhere in your grid. Smelt the four"
                        + " bronze dusts in a furnace.",
                "minecraft:iron_ingot",
                2),
        new Quest(
                "bronze_plate",
                "At the anvil",
                "Sneak and right-click a vanilla anvil with bronze. Left-click with a stone hammer"
                        + " eight times, a second apart. Collect the plate.",
                "minecraft:coal",
                3),
        new Quest(
                "bronze_assembly",
                "Moving parts",
                "Put a bronze gear above a bronze piston, bearings on both sides and a bronze plate"
                        + " below. Save this assembly for a machine.",
                "bronze_plate",
                1),
        new Quest(
                "primitive_steam_boiler",
                "First fire",
                "Surround a furnace with eight bronze plates. Fill with a water bucket and add"
                        + " coal. Steam starts at 100 C. Clear the ash slot.",
                "minecraft:coal",
                4),
        new Quest(
                "bronze_pipe",
                "Steam main",
                "Fill the top and bottom crafting rows with bronze plates. Sneak to attach pipe to"
                        + " a boiler. Link it to a machine face.",
                "bronze_pipe",
                2),
        new Quest(
                "steam_press",
                "Power stroke",
                "Build a press with a casing and assembly. Feed an ingot into the left slot. Each"
                        + " plate costs 200 mB of steam.",
                "minecraft:iron_ingot",
                2),
        new Quest(
                "steam_crusher",
                "Break it down",
                "Crush ore for two dusts. Try stone and coal separately for the two powders you"
                        + " need to make fireclay.",
                "minecraft:clay_ball",
                4),
        new Quest(
                "bronze_pump",
                "Waterworks",
                "Set a pump directly above still water. Connect bronze pipes to boilers and"
                        + " washers. A bronze valve can close both fluid channels.",
                "bronze_pipe",
                2),
        new Quest(
                "item_pipe",
                "Freight line",
                "Sneak-place an extraction pipe on a source crate and an insertion pipe on a"
                        + " destination. Join with primitive item pipes.",
                "item_pipe",
                3),
        new Quest(
                "item_filter",
                "Sort the line",
                "Replace an end pipe with a filter. Open it and click inventory samples. Choose"
                        + " Insert at a destination. Block excludes listed items.",
                "minecraft:redstone",
                2),
        new Quest(
                "ore_washer",
                "Triple yield",
                "Supply water and steam through a bronze line. Each ore becomes three dusts. Keep"
                        + " an extraction pipe on the washer output.",
                "minecraft:coal",
                2),
        new Quest(
                "steam_furnace",
                "Hot line",
                "Route washed dust into a steam furnace. Supply 500 mB of steam per job. Send the"
                        + " ingots to a roller.",
                "minecraft:iron_ingot",
                2),
        new Quest(
                "copper_wire",
                "Fine strands",
                "Roll copper ingots into rods. Feed each rod to a steam wire cutter for two wires."
                        + " Eight wires around an iron rod make coils.",
                "copper_wire",
                2),
        new Quest(
                "coke",
                "Black gold",
                "Build a hollow 3x3x3 cube of 25 brick blocks and a coke oven at the front center."
                        + " Add coal. Collect both coke and residue.",
                "minecraft:coal",
                3),
        new Quest(
                "steel_ingot",
                "Heart of steel",
                "Mix clay, crushed stone and coal dust. Fire the fireclay. Build the same hollow"
                        + " cube using refractory bricks and a steel smelter. Add iron and coke.",
                "coke",
                1),
        new Quest(
                "dense_steel_plate",
                "Under load",
                "Press steel ingots into plates. Feed four plates to a steam compressor to make one"
                        + " dense plate.",
                "steel_plate",
                1),
        new Quest(
                "mechanical_bearing",
                "Free rotation",
                "Use iron bearings, steel rods and steel plates to craft mechanical bearings. Save"
                        + " some for the rotor and final assembly.",
                "minecraft:iron_ingot",
                2),
        new Quest(
                "steel_rotor",
                "Spin up",
                "Roll steel plates into sheets. Arrange four sheets in a cross around a mechanical"
                        + " bearing to make a rotor.",
                "steel_rod",
                1),
        new Quest(
                "steel_assembly",
                "Heavy industry",
                "Combine steel gears, mechanical bearings, iron pistons and dense steel plates."
                        + " Make extras for the upgraded smelter.",
                "steel_plate",
                1),
        new Quest(
                "improved_steel_smelter",
                "Four at once",
                "Build a hollow 3x3x3 shell with 25 reinforced casings and the upgraded controller."
                        + " Four iron and four coke yield four steel in 30 seconds.",
                "coke",
                2),
        new Quest(
                "steam_revolution_assembly",
                "Steam Revolution",
                "Top row: coil, valve, coil. Middle: steel assembly, rotor, steel assembly. Bottom:"
                        + " bearing, reinforced casing, bearing. Your factory is ready for"
                        + " electricity.",
                "minecraft:diamond",
                1),
        new Quest(
                "primitive_steam_turbine",
                "Steam to current",
                "Pipe steam from your boiler into a turbine. At 100 mB/s it supplies 200 W.",
                "minecraft:redstone",
                4),
        new Quest(
                "primitive_cable",
                "Close the circuit",
                "Connect the turbine to a load. A shared cable limits the whole branch.",
                "minecraft:iron_ingot",
                2,
                24),
        new Quest(
                "basic_energy_storage",
                "Reserve power",
                "Bank surplus energy. A battery can bridge a short gap in steam supply.",
                "minecraft:gold_ingot",
                1,
                25),
        new Quest(
                "electric_furnace",
                "First electric heat",
                "Supply 160 W for three seconds per smelt. Leave space for the finished stack.",
                "minecraft:torch",
                8,
                26),
        new Quest(
                "primitive_electronics_workbench",
                "Fine work",
                "Use the workbench recipe list to prepare components for your first computer.",
                "minecraft:redstone",
                4,
                27),
        new Quest(
                "silicon_wafer",
                "From sand to silicon",
                "Make a silicon wafer. Save a few for the die and circuit recipes.",
                "minecraft:iron_ingot",
                2,
                28),
        new Quest(
                "p4_100",
                "Four bits",
                "Build any working P4 processor. Compare clock speed and power before installing"
                        + " it.",
                "minecraft:gold_ingot",
                1,
                29),
        new Quest(
                "primitive_computer",
                "First boot",
                "Fit a matching board, CPU, RAM, cooling and a PSU. Add storage for Scientific"
                        + " Data.",
                "minecraft:torch",
                8,
                30),
        new Quest(
                "primitive_data_cable",
                "A local network",
                "Run data cable between computers, servers and a station. Supply electricity"
                        + " separately.",
                "minecraft:redstone",
                4,
                31),
        new Quest(
                "primitive_server",
                "Shared compute",
                "Install hardware and a drive. Check the server status before assigning research.",
                "minecraft:iron_ingot",
                2,
                32),
        new Quest(
                "central_research_station",
                "Discovery",
                "Analyze samples for data, then queue technologies. Check the pool for missing"
                        + " resources.",
                "minecraft:gold_ingot",
                1,
                33),
        new Quest(
                "coal_generator",
                "Firm power",
                "Research generation. Feed coal automatically and leave headroom in a battery.",
                "minecraft:torch",
                8,
                34),
        new Quest(
                "industrial_cable",
                "Wider lines",
                "Upgrade the full route. A single primitive span can limit a new generator.",
                "minecraft:redstone",
                4,
                35),
        new Quest(
                "industrial_casing",
                "Industrial grade",
                "Build a casing for electric production. Stock alloy before scaling up.",
                "minecraft:iron_ingot",
                2,
                36),
        new Quest(
                "industrial_item_pipe",
                "Move in bulk",
                "Run a line from extraction to insertion. Add a filter only where sorting matters.",
                "minecraft:gold_ingot",
                1,
                37),
        new Quest(
                "industrial_assembly_machine",
                "Assembly line",
                "Select a mechanical recipe and automate its inputs. Keep the output clear.",
                "minecraft:torch",
                8,
                38),
        new Quest(
                "electric_ore_washer",
                "Wash line",
                "Supply water and power. Feed sulfur ore to recover three sulfur per block.",
                "minecraft:redstone",
                4,
                37),
        new Quest(
                "sulfur",
                "Yellow seams",
                "Look below Y 48 in new Overworld terrain. Save washed sulfur for the fab line.",
                "minecraft:iron_ingot",
                2,
                40),
        new Quest(
                "oil_reserve_sensor",
                "Survey the field",
                "Scan from the surface for underground oil. Work near the indicated deposit.",
                "minecraft:gold_ingot",
                1,
                34),
        new Quest(
                "oil_extractor",
                "Finite reserves",
                "Connect a powered extractor to storage with steel fluid pipes. Monitor remaining"
                        + " oil.",
                "minecraft:torch",
                8,
                42),
        new Quest(
                "industrial_boiler",
                "Heat exchanger",
                "Switch to Oil Heating. Supply fuel and crude oil for a heated batch every seven"
                        + " seconds.",
                "minecraft:redstone",
                4,
                43),
        new Quest(
                "oil_refinery",
                "Three streams",
                "Feed heated crude. Drain gasoline, diesel and feedstock to keep the refinery"
                        + " running.",
                "minecraft:iron_ingot",
                2,
                44),
        new Quest(
                "plastic",
                "Polymer line",
                "Route chemical feedstock to processing. Keep plastic for electronics"
                        + " manufacturing.",
                "minecraft:gold_ingot",
                1,
                45),
        new Quest(
                "diesel_generator",
                "Compression power",
                "Pipe diesel to the B engine. Performance diesel extends runtime at the same"
                        + " output.",
                "minecraft:torch",
                8,
                45),
        new Quest(
                "chemical_mixer",
                "Blending line",
                "Combine fuel, additive and other recipe inputs. Budget 640 W for ten seconds.",
                "minecraft:redstone",
                4,
                47),
        new Quest(
                "electronics_assembler",
                "Automate circuits",
                "Select electronic recipes and feed parts into their matching slots.",
                "minecraft:iron_ingot",
                2,
                46,
                39),
        new Quest(
                "p8_1000",
                "Eight bits",
                "Build any working P8. Upgrade the motherboard and memory to match the"
                        + " architecture.",
                "minecraft:gold_ingot",
                1,
                49),
        new Quest(
                "pebf_01",
                "Beyond steel",
                "Follow the construction layers in the furnace guide. Check formation before"
                        + " powering up.",
                "minecraft:torch",
                8,
                50),
        new Quest(
                "tungsten_ingot",
                "Refractory metal",
                "Run a tungsten batch. Keep ingots for advanced conductors and machinery.",
                "minecraft:redstone",
                4,
                51),
        new Quest(
                "sulfuric_acid",
                "Fab supplies",
                "Combine sulfur, silica dust and glowstone dust for the fictional acid item.",
                "minecraft:iron_ingot",
                2,
                50,
                41),
        new Quest(
                "primitive_photolithography_machine",
                "Pattern transfer",
                "Choose a model print. Reuse it across wafers and set the chip density before"
                        + " exposure.",
                "minecraft:gold_ingot",
                1,
                53),
        new Quest(
                "printed_p16_100",
                "Expose a wafer",
                "Expose any P16 pattern. Start at density one for the most reliable single chip.",
                "minecraft:torch",
                8,
                54),
        new Quest(
                "primitive_ion_implanter",
                "Second pass",
                "Load a printed wafer. Keep the lot and density consistent through processing.",
                "minecraft:redstone",
                4,
                55),
        new Quest(
                "functional_p16_100",
                "Ready to cut",
                "Retrieve a functional P16 wafer. Leave enough dicer output slots for its density.",
                "minecraft:iron_ingot",
                2,
                56),
        new Quest(
                "wafer_dicer",
                "One roll per chip",
                "Supply one package per processor. Each chip receives its own permanent result.",
                "minecraft:gold_ingot",
                1,
                57),
        new Quest(
                "p16_100",
                "Sixteen bits",
                "Recover any working P16 CPU. Defective parts cannot satisfy this objective.",
                "minecraft:torch",
                8,
                58),
        new Quest(
                "m16_16384",
                "Working memory",
                "Dice DRAM and assemble a 16-bit memory module. Check latency and capacity.",
                "minecraft:redstone",
                4,
                58),
        new Quest(
                "word_motherboard",
                "Word architecture",
                "Fit either 16-bit board with matching hardware. Bring the system online for late"
                        + " research.",
                "minecraft:iron_ingot",
                2,
                59,
                60),
        new Quest(
                "advanced_industrial_cable",
                "High throughput",
                "Upgrade the supply route before connecting a quarry. Check generation under load.",
                "minecraft:gold_ingot",
                1,
                61,
                52),
        new Quest(
                "star_quarry_o1",
                "S.T.A.R. mining",
                "Build any quarry. Connect a working 16-bit computer, power and extraction. Keep"
                        + " chunks loaded.",
                "minecraft:torch",
                8,
                62),
        new Quest(
                "electrolysis_plant",
                "Dual outputs",
                "Supply 1000 mB water and 2400 W for 30 seconds. Drain both output tanks.",
                "minecraft:redstone",
                4,
                61),
        new Quest(
                "massive_fluid_tank",
                "Shared reserves",
                "Share 1024 buckets across ten compartments. Enable Send only on the source.",
                "minecraft:iron_ingot",
                2,
                64),
        new Quest(
                "industrial_apex_assembly",
                "Industrial Apex",
                "Research Industrial Apex and build the final assembly. Claim to open the Tier 3"
                        + " tab.",
                "minecraft:diamond",
                2,
                63,
                65,
                48)
    };

    // Resolve variants once, without touching the item registry during mod initialization.
    private static final java.util.Map<String, Quest> industrialTargets = new java.util.HashMap<>();

    static {
        for (int i = 24; i < quests.length; i++) {
            Quest q = quests[i];
            industrialTargets.put(q.target, q);
            if (q.prefix != null) {
                for (String name : Technology.gates.keySet())
                    if (name.startsWith(q.prefix)) industrialTargets.put(name, q);
            }
        }
        for (String model : new String[] {"p4_200", "p4_400"})
            industrialTargets.put(model, industrialTargets.get("p4_100"));
        for (String model : new String[] {"star_quarry_k1", "star_quarry_s1"})
            industrialTargets.put(model, industrialTargets.get("star_quarry_o1"));
        industrialTargets.put(
                "expanded_word_motherboard", industrialTargets.get("word_motherboard"));
    }

    static class Menu extends Container {
        final FactoryBlock.Drive drive;
        final EntityPlayer player;
        final int[] state = new int[quests.length];

        Menu(EntityPlayer p, FactoryBlock.Drive d) {
            player = p;
            drive = d;
            java.util.Arrays.fill(state, -1);
        }

        @Override
        public boolean canInteractWith(EntityPlayer p) {
            if (p != player) return false;
            if (drive == null)
                return p.getHeldItemMainhand().getItem() instanceof Journal
                        || p.getHeldItemOffhand().getItem() instanceof Journal;
            return !drive.isInvalid()
                    && p.world == drive.getWorld()
                    && p.world.isBlockLoaded(drive.getPos())
                    && p.world.getTileEntity(drive.getPos()) == drive
                    && Factory.filter(drive.getBlockType())
                    && p.getDistanceSq(
                                    drive.getPos().getX() + .5,
                                    drive.getPos().getY() + .5,
                                    drive.getPos().getZ() + .5)
                            <= 64;
        }

        @Override
        public void addListener(IContainerListener l) {
            super.addListener(l);
            if (!player.world.isRemote) refresh();
        }

        void refresh() {
            for (int i = 0; i < (drive == null ? quests.length : 19); i++) {
                int v;
                if (drive == null) {
                    Quest q = quests[i];
                    v = q.status(player);
                } else if (i == 18)
                    v =
                            (drive.receiver ? 1 : 0)
                                    | (drive.deny ? 2 : 0)
                                    | (drive.cargo.getStackInSlot(0).isEmpty() ? 0 : 4);
                else {
                    ItemStack s = drive.rule(i / 2);
                    v =
                            s.isEmpty()
                                    ? 0
                                    : i % 2 == 0
                                            ? Item.getIdFromItem(s.getItem())
                                            : s.getMetadata();
                }
                if (state[i] != v) {
                    state[i] = v;
                    for (IContainerListener l : listeners) l.sendWindowProperty(this, i, v);
                }
            }
        }

        @Override
        public void detectAndSendChanges() {
            super.detectAndSendChanges();
            if (!player.world.isRemote && player.ticksExisted % 10 == 0) refresh();
        }

        @Override
        public void updateProgressBar(int i, int v) {
            if (i >= 0 && i < state.length) state[i] = v & 65535;
        }

        @Override
        public boolean enchantItem(EntityPlayer p, int id) {
            if (p.world.isRemote || !canInteractWith(p) || id < 0) return false;
            if (drive == null) {
                if (id >= quests.length) return false;
                Quest q = quests[id];
                if (q.status(p) != 1) return false;
                data(p).setBoolean(q.target, true);
                ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(item(q.reward), q.count));
                p.inventoryContainer.detectAndSendChanges();
            } else {
                if (id == 46 && drive.cargo.getStackInSlot(0).isEmpty())
                    drive.receiver = !drive.receiver;
                else if (id == 47 && drive.getBlockType() == Factory.filter) {
                    for (int i = 0; i < 9; i++) drive.set(i, ItemStack.EMPTY);
                } else if (id == 45) drive.deny = !drive.deny;
                else if (id >= 36 && id < 45) drive.set(id - 36, ItemStack.EMPTY);
                else if (id < 36) {
                    ItemStack s = p.inventory.getStackInSlot(id);
                    if (s.isEmpty()) return false;
                    int first = -1;
                    for (int i = 0; i < 9; i++) {
                        if (ItemStack.areItemsEqual(s, drive.rule(i))) return false;
                        if (first < 0 && drive.rule(i).isEmpty()) first = i;
                    }
                    if (first < 0) return false;
                    drive.set(first, new ItemStack(s.getItem(), 1, s.getMetadata()));
                } else return false;
                drive.schedule();
                drive.markDirty();
            }
            refresh();
            return true;
        }
    }
}
