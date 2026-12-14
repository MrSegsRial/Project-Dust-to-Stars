package dusttostars;

import com.google.gson.Gson;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

import java.io.*;
import java.util.*;

public class Electronics extends Block {
    static final String NAME = "primitive_electronics_workbench";
    static final Electronics BENCH = new Electronics();
    static final Recipe[] recipes = load();

    static Recipe[] load() {
        try (Reader in =
                new InputStreamReader(
                        Electronics.class.getResourceAsStream("/assets/dusttostars/assembly.json"),
                        "UTF-8")) {
            Recipe[] all = new Gson().fromJson(in, Recipe[].class);
            Set<String> ids = new HashSet<>();
            for (Recipe r : all) {
                if (!ids.add(r.output)
                        || r.clicks < 1
                        || r.clicks > 32767
                        || r.count < 1
                        || r.count > 64
                        || r.inputs.isEmpty()
                        || r.inputs.size() > 8) throw new IllegalArgumentException(r.output);
                if (r.output.matches("([pgm]4_.*|.*motherboard)") && r.count != 1)
                    throw new IllegalArgumentException(r.output);
                for (int count : r.inputs.values())
                    if (count < 1 || count > 64) throw new IllegalArgumentException(r.output);
            }
            return all;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    static java.util.List<Integer> search(
            String query, java.util.function.Function<Recipe, String> title) {
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        java.util.List<Integer> found = new java.util.ArrayList<>();
        for (int i = 0; i < recipes.length; i++) {
            Recipe r = recipes[i];
            if (title.apply(r).toLowerCase(java.util.Locale.ROOT).contains(q)
                    || r.output.replace('_', ' ').contains(q)) found.add(i);
        }
        return found;
    }

    static final class Recipe {
        String output;
        int count, clicks;
        LinkedHashMap<String, Integer> inputs;
        transient ItemStack[] parts;

        transient net.minecraft.item.Item cached;

        net.minecraft.item.Item item() {
            if (cached == null) cached = Journal.item(output);
            return cached;
        }

        ItemStack product() {
            return new ItemStack(item(), count);
        }

        ItemStack part(int i) {
            if (parts == null) {
                parts = new ItemStack[8];
                Arrays.fill(parts, ItemStack.EMPTY);
                int n = 0;
                for (Map.Entry<String, Integer> e : inputs.entrySet())
                    parts[n++] = new ItemStack(Journal.item(e.getKey()), e.getValue());
            }
            return parts[i];
        }
    }

    private Electronics() {
        super(Material.IRON);
        setHardness(3);
        setRegistryName(DustToStars.ID, NAME);
        setTranslationKey(DustToStars.ID + "." + NAME);
        setCreativeTab(DustToStars.TAB);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World w, IBlockState s) {
        return new Bench();
    }

    @Override
    public boolean onBlockActivated(
            World w,
            BlockPos p,
            IBlockState state,
            EntityPlayer player,
            EnumHand hand,
            EnumFacing side,
            float x,
            float y,
            float z) {
        if (!w.isRemote) player.openGui(DustToStars.instance, 6, w, p.getX(), p.getY(), p.getZ());
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos p, IBlockState state) {
        TileEntity t = w.getTileEntity(p);
        if (!w.isRemote && t instanceof Bench)
            for (int i = 0; i < 9; i++)
                InventoryHelper.spawnItemStack(
                        w, p.getX(), p.getY(), p.getZ(), ((Bench) t).inv.getStackInSlot(i));
        super.breakBlock(w, p, state);
    }

    public static class Bench extends TileEntity {
        int selected, progress;

        Recipe recipe() {
            return recipes[selected];
        }

        final ItemStackHandler inv =
                new ItemStackHandler(9) {
                    @Override
                    public boolean isItemValid(int slot, ItemStack stack) {
                        return slot < 8
                                && !stack.isEmpty()
                                && ItemStack.areItemsEqual(recipe().part(slot), stack);
                    }

                    @Override
                    protected void onContentsChanged(int slot) {
                        if (slot < 8) progress = 0;
                        markDirty();
                    }
                };

        boolean ready() {
            if (!inv.getStackInSlot(8).isEmpty()) return false;
            for (int i = 0; i < 8; i++) {
                ItemStack want = recipe().part(i), have = inv.getStackInSlot(i);
                if (!ItemStack.areItemsEqual(want, have) || have.getCount() < want.getCount())
                    return false;
            }
            return true;
        }

        boolean action(int id) {
            return action(id, false);
        }

        boolean action(int id, boolean creative) {
            if (world == null || world.isRemote || isInvalid()) return false;
            if (id == 0 || id == 1) {
                selected = Math.floorMod(selected + (id == 0 ? -1 : 1), recipes.length);
                progress = 0;
                markDirty();
                return true;
            }
            if (id != 2 || !ready() || !Technology.allows(world, recipe().output, creative))
                return false;
            Recipe r = recipe();
            if (++progress >= r.clicks) {
                ItemStack product = r.product();
                if (product.getItem() instanceof Hardware)
                    ((Hardware) product.getItem()).characterize(product, world.rand);
                for (int i = 0; i < 8; i++)
                    if (!r.part(i).isEmpty()) inv.extractItem(i, r.part(i).getCount(), false);
                inv.setStackInSlot(8, product);
                progress = 0;
            }
            markDirty();
            return true;
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound t) {
            t.setTag("Inventory", inv.serializeNBT());
            t.setString("Recipe", recipe().output);
            t.setInteger("Progress", progress);
            return super.writeToNBT(t);
        }

        @Override
        public void readFromNBT(NBTTagCompound t) {
            super.readFromNBT(t);
            NBTTagCompound items = t.getCompoundTag("Inventory");
            items.setInteger("Size", 9);
            inv.deserializeNBT(items);
            selected = progress = 0;
            for (int i = 0; i < recipes.length; i++)
                if (recipes[i].output.equals(t.getString("Recipe"))) {
                    selected = i;
                    progress = Math.min(Math.max(0, t.getInteger("Progress")), recipe().clicks - 1);
                    break;
                }
        }
    }
}
