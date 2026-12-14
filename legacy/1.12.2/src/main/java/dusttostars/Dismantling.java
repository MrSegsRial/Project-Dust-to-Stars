package dusttostars;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.storage.*;

import java.util.*;

/**
 * Removal can straddle a chunk boundary. Persist only the unloaded offsets and finish them at the
 * end of the tick after their chunk is loaded.
 */
public final class Dismantling extends WorldSavedData {
    private static final String KEY = "dusttostars_dismantling";
    private final Map<Long, Map<BlockPos, String>> pending = new HashMap<>();
    private final Set<Long> ready = new HashSet<>();

    public Dismantling(String name) {
        super(name);
    }

    static Dismantling get(World w) {
        FactoryWorld state = FactoryWorld.get(w);
        if (state.repairs == null) {
            MapStorage storage = w.getPerWorldStorage();
            Dismantling data =
                    storage == null
                            ? null
                            : (Dismantling) storage.getOrLoadData(Dismantling.class, KEY);
            if (data == null) {
                data = new Dismantling(KEY);
                if (storage != null) storage.setData(KEY, data);
            }
            state.repairs = data;
        }
        return state.repairs;
    }

    void defer(BlockPos q, String key) {
        long chunk = ChunkPos.asLong(q.getX() >> 4, q.getZ() >> 4);
        pending.computeIfAbsent(chunk, k -> new HashMap<>()).put(q, key);
        markDirty();
    }

    void loaded(long key) {
        if (pending.containsKey(key)) ready.add(key);
    }

    void drain(World w) {
        if (ready.isEmpty()) return;
        for (long key : ready) {
            Map<BlockPos, String> group = pending.get(key);
            if (group == null || !w.isBlockLoaded(group.keySet().iterator().next())) continue;
            pending.remove(key);
            markDirty();
            group.forEach(
                    (p, expected) -> {
                        IBlockState s = w.getBlockState(p);
                        if (!(s.getBlock() instanceof Heavy.Cell)) return;
                        Heavy.Cell c = (Heavy.Cell) s.getBlock();
                        if (!expected.equals(
                                c.getRegistryName() + "/" + s.getValue(BlockHorizontal.FACING)))
                            return;
                        BlockPos root = c.at(p, s.getValue(BlockHorizontal.FACING), -1);
                        if (w.isBlockLoaded(root)) {
                            IBlockState a = w.getBlockState(root);
                            if (a.getBlock() == c.owner
                                    && a.getValue(Heavy.FORMED)
                                    && a.getValue(BlockHorizontal.FACING)
                                            == s.getValue(BlockHorizontal.FACING)) return;
                        }
                        w.setBlockState(
                                p,
                                (c.owner.manual ? Factory.REINFORCED : Blocks.AIR)
                                        .getDefaultState(),
                                2);
                    });
        }
        ready.clear();
    }

    public void readFromNBT(NBTTagCompound n) {
        ready.clear();
        pending.clear();
        NBTTagList list = n.getTagList("Parts", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            defer(BlockPos.fromLong(t.getLong("Pos")), t.getString("Key"));
        }
        setDirty(false);
    }

    public NBTTagCompound writeToNBT(NBTTagCompound n) {
        NBTTagList list = new NBTTagList();
        for (Map<BlockPos, String> group : pending.values())
            group.forEach(
                    (p, key) -> {
                        NBTTagCompound t = new NBTTagCompound();
                        t.setLong("Pos", p.toLong());
                        t.setString("Key", key);
                        list.appendTag(t);
                    });
        n.setTag("Parts", list);
        return n;
    }
}
