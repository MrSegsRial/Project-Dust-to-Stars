package dusttostars;

import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.storage.*;

import java.util.*;

/**
 * One record per field, including depleted fields. Positions are never initialized by placement.
 */
public class Reservoir extends WorldSavedData {
    static final String KEY = "dusttostars_fields";
    static Block seep;
    static final Map<World, Reservoir> cache = new WeakHashMap<>();

    static final class Field {
        final BlockPos center;
        int remaining;

        Field(BlockPos c, int n) {
            center = c;
            remaining = n;
        }
    }

    final Map<Long, Field> fields = new HashMap<>();

    public Reservoir(String key) {
        super(key);
    }

    static Reservoir at(World w) {
        return cache.computeIfAbsent(
                w,
                world -> {
                    MapStorage store = world.getMapStorage();
                    Reservoir r =
                            store == null
                                    ? null
                                    : (Reservoir) store.getOrLoadData(Reservoir.class, KEY);
                    if (r == null) {
                        r = new Reservoir(KEY);
                        if (store != null) store.setData(KEY, r);
                    }
                    return r;
                });
    }

    static long key(BlockPos p) {
        return ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4);
    }

    void record(BlockPos p, int n) {
        if (fields.putIfAbsent(key(p), new Field(p, n)) == null) markDirty();
    }

    static BlockPos center(World w, int x, int z) {
        Random rng = new Random(w.getSeed() ^ x * 341873128712L ^ z * 132897987541L);
        return rng.nextInt(5) != 0
                ? null
                : new BlockPos(
                        x * 16 + 3 + rng.nextInt(10),
                        8 + rng.nextInt(26),
                        z * 16 + 3 + rng.nextInt(10));
    }

    static boolean near(BlockPos p, BlockPos c) {
        int dx = p.getX() - c.getX(), dz = p.getZ() - c.getZ();
        return dx * dx + dz * dz <= 5;
    }

    // One indexed depth per chunk, shared by the controller and the surface survey.
    static BlockPos bore(World w, BlockPos p) {
        if (w.provider.getDimension() != 0 || !w.isBlockLoaded(p)) return null;
        Field f = at(w).fields.get(key(p));
        BlockPos c = f == null ? center(w, p.getX() >> 4, p.getZ() >> 4) : f.center;
        if (c == null || c.getY() >= p.getY() || !near(p, c)) return null;
        BlockPos tap = new BlockPos(p.getX(), c.getY(), p.getZ());
        return w.getBlockState(tap).getBlock() == Plant.deposit && access(w, tap, false)
                ? tap
                : null;
    }

    static boolean access(World w, BlockPos p, boolean debit) {
        if (!w.isBlockLoaded(p) || w.provider.getDimension() != 0) return false;
        Block b = w.getBlockState(p).getBlock();
        if (b != seep && b != Plant.deposit) return false;
        Reservoir r = at(w);
        Field f = r.fields.get(key(p));
        if (f == null) {
            BlockPos c = center(w, p.getX() >> 4, p.getZ() >> 4);
            if (c == null || b != Plant.deposit || !near(p, c) || p.getY() != c.getY())
                return false;
            r.record(c, 1000000);
            f = r.fields.get(key(p));
        }
        if (!near(p, f.center)
                || b == Plant.deposit && p.getY() != f.center.getY()
                || f.remaining < 500) return false;
        if (debit) {
            f.remaining -= 500;
            r.markDirty();
        }
        return true;
    }

    static void generate(World w, int x, int z) {
        BlockPos at = center(w, x, z);
        if (at == null || !w.isBlockLoaded(at)) return;
        boolean found = false;
        for (int i = -2; i <= 2; i++)
            for (int j = -2; j <= 2; j++) {
                BlockPos p = at.add(i, 0, j);
                if (near(p, at) && w.getBlockState(p).getBlock() == net.minecraft.init.Blocks.STONE)
                    found |= w.setBlockState(p, Plant.deposit.getDefaultState(), 2);
            }
        if (!found) return;
        boolean surface = Math.floorMod(at.toLong() ^ w.getSeed() ^ (at.getX() * 31L), 4) == 0;
        int placed = 0;
        if (surface) {
            BlockPos top = w.getHeight(at).down();
            for (int i = -1; i <= 1; i++)
                for (int j = -1; j <= 1; j++) {
                    BlockPos p = top.add(i, 0, j);
                    Block b = w.getBlockState(p).getBlock();
                    if ((b == net.minecraft.init.Blocks.GRASS
                                    || b == net.minecraft.init.Blocks.SAND
                                    || b == net.minecraft.init.Blocks.DIRT)
                            && w.isAirBlock(p.up())
                            && w.canSeeSky(p.up())
                            && w.setBlockState(p, seep.getDefaultState(), 2)) placed++;
                }
        }
        at(w).record(at, placed > 0 ? 2000000 : 1000000);
    }

    @Override
    public void readFromNBT(NBTTagCompound n) {
        fields.clear();
        NBTTagList list = n.getTagList("Fields", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            BlockPos p = BlockPos.fromLong(t.getLong("Center"));
            fields.put(key(p), new Field(p, Math.max(0, t.getInteger("Remaining"))));
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound n) {
        NBTTagList list = new NBTTagList();
        for (Field f : fields.values()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setLong("Center", f.center.toLong());
            t.setInteger("Remaining", f.remaining);
            list.appendTag(t);
        }
        n.setTag("Fields", list);
        return n;
    }

    static class Seep extends Block {
        Seep() {
            super(Material.ROCK);
            setHardness(1);
            setRegistryName(DustToStars.ID, "oil_seep");
            setTranslationKey("dusttostars.oil_seep");
            setCreativeTab(DustToStars.TAB);
        }

        public int quantityDropped(Random r) {
            return 0;
        }
    }

    static String scan(World w, BlockPos p) {
        return scan(w, p, false);
    }

    static String scan(World w, BlockPos p, boolean precise) {
        if (w.provider.getDimension() != 0) return "No petroleum signal here";
        Reservoir r = at(w);
        Field best = null;
        BlockPos target = null;
        double range = 64;
        for (int x = (p.getX() - 64) >> 4; x <= (p.getX() + 64) >> 4; x++)
            for (int z = (p.getZ() - 64) >> 4; z <= (p.getZ() + 64) >> 4; z++) {
                Field f = r.fields.get(ChunkPos.asLong(x, z));
                BlockPos c = f == null ? center(w, x, z) : f.center;
                if (c == null || !w.isBlockLoaded(c) || f != null && f.remaining < 500) continue;
                double d = Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ());
                if (precise ? c.getY() >= p.getY() || d > range + 3 : d > range) continue;
                boolean found = false;
                for (int a = -2; a <= 2 && !found; a++)
                    for (int b = -2; b <= 2 && !found; b++) {
                        BlockPos test = c.add(a, 0, b);
                        if (!near(test, c)
                                || !w.isBlockLoaded(test)
                                || w.getBlockState(test).getBlock() != Plant.deposit) continue;
                        if (!precise) found = access(w, test, false);
                        else {
                            double distance =
                                    Math.hypot(test.getX() - p.getX(), test.getZ() - p.getZ());
                            if (distance <= range && access(w, test, false)) {
                                best = r.fields.get(key(c));
                                target = test;
                                range = distance;
                            }
                        }
                    }
                if (found) {
                    best = r.fields.get(key(c));
                    range = d;
                }
            }
        if (best == null) return "No oil within 64 blocks in loaded terrain";
        if (precise)
            return (range == 0
                            ? "Drill here"
                            : "Place extractor at X " + target.getX() + " Z " + target.getZ())
                    + "  /  "
                    + (p.getY() - target.getY())
                    + " blocks below scan level  /  "
                    + best.remaining
                    + " mB";
        int dx = best.center.getX() - p.getX(), dz = best.center.getZ() - p.getZ();
        String direction =
                range <= 2
                        ? "Below"
                        : new String[] {"E", "SE", "S", "SW", "W", "NW", "N", "NE"}
                                [
                                Math.floorMod(
                                        (int) Math.round(Math.atan2(dz, dx) * 4 / Math.PI), 8)];
        return "Oil  /  "
                + direction
                + "  "
                + Math.round(range)
                + " blocks  /  Y ~"
                + best.center.getY()
                + "  /  ~"
                + (best.remaining / 1000d)
                + " buckets";
    }

    static final class Sensor extends Detector {
        @Override
        String read(World w, BlockPos p) {

            return scan(w, p, true);
        }
    }

    static class Detector extends Item {
        String read(World w, BlockPos p) {
            return scan(w, p);
        }

        Detector() {
            setMaxStackSize(1);
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
            if (!w.isRemote && !p.getCooldownTracker().hasCooldown(this)) {
                p.getCooldownTracker().setCooldown(this, 60);
                p.sendStatusMessage(new TextComponentString(read(w, p.getPosition())), false);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(h));
        }
    }
}
