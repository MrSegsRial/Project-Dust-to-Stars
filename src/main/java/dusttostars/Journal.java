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
        if (!p.world.isRemote && !data(p).getBoolean("issued")) {
            data(p).setBoolean("issued", true);
            ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(item("quest_book")));
        }
    }

    static Item item(String id) {
        return Item.REGISTRY.getObject(
                new ResourceLocation(id.contains(":") ? id : "dusttostars:" + id));
    }

    static class Quest {
        final String target, title, body, reward;
        final int count;

        Quest(String t, String name, String b, String r, int n) {
            target = t;
            title = name;
            body = b;
            reward = r;
            count = n;
        }

        boolean has(EntityPlayer p) {
            Item i = item(target);
            for (ItemStack s : p.inventory.mainInventory)
                if (!s.isEmpty() && s.getItem() == i) return true;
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
                1)
    };

    static class Menu extends Container {
        final FactoryBlock.Drive drive;
        final EntityPlayer player;
        final int[] state = new int[24];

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
                    v = data(player).getBoolean(q.target) ? 2 : q.has(player) ? 1 : 0;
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
                if (data(p).getBoolean(q.target) || !q.has(p)) return false;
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
