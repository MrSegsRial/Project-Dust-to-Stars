package dusttostars;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.*;

/** One cached network per loaded connected component. No tile or World references retained. */
final class DataBus {
    static boolean link(Block b) {
        return b == Electrical.computer || b == Electrical.server || b == Electrical.dataCable;
    }

    static class Pool {
        long connected, online, cpu, gpu, bytes, watts;
        boolean wired;
    }

    private static class Network {
        final Set<BlockPos> nodes = new HashSet<>(), servers = new HashSet<>();
        final Set<Long> chunks = new HashSet<>();
        Pool total;
        boolean wired;
    }

    private final Map<BlockPos, Network> members = new HashMap<>();

    void dirty(BlockPos p) {
        Network n = members.get(p);
        if (n != null) n.total = null;
    }

    private void remove(Network n) {
        if (n != null) for (BlockPos p : n.nodes) members.remove(p, n);
    }

    void changed(BlockPos p) {
        remove(members.get(p));
        for (EnumFacing f : EnumFacing.values()) remove(members.get(p.offset(f)));
    }

    void chunk(long key) {
        for (Network n : new HashSet<>(members.values())) if (n.chunks.contains(key)) remove(n);
    }

    private Network discover(World w, BlockPos start) {
        Network n = new Network();
        Deque<BlockPos> q = new ArrayDeque<>();
        q.add(start);
        n.nodes.add(start);
        while (!q.isEmpty()) {
            BlockPos pos = q.remove();
            Block block = w.getBlockState(pos).getBlock();
            if (block == Electrical.server) n.servers.add(pos);
            boolean wire = block == Electrical.dataCable;
            n.wired |= wire;
            members.put(pos, n);
            for (EnumFacing f : EnumFacing.values()) {
                BlockPos p = pos.offset(f);
                n.chunks.add(ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4));
                if (n.nodes.contains(p) || !w.isBlockLoaded(p)) continue;
                Block b = w.getBlockState(p).getBlock();
                if (link(b) && (wire || b == Electrical.dataCable)) {
                    n.nodes.add(p);
                    q.add(p);
                }
            }
        }
        return n;
    }

    Pool totals(World w, BlockPos start) {
        if (!w.isBlockLoaded(start)) return new Pool();
        Network n = members.get(start);
        if (n == null) n = discover(w, start);
        if (n.total != null) return n.total;
        Pool p = new Pool();
        p.wired = n.wired;
        for (BlockPos at : n.servers) {
            if (!w.isBlockLoaded(at)) continue;
            TileEntity t = w.getTileEntity(at);
            if (!(t instanceof ComputerTile) || t.isInvalid()) continue;
            p.connected++;
            ComputerTile host = (ComputerTile) t;
            if (!host.online) continue;
            ComputerTile.Stats s = host.stats();
            p.online++;
            p.cpu += s.cpu;
            p.gpu += s.gpu;
            p.bytes += s.bytes;
            p.watts += s.watts;
        }
        return n.total = p;
    }
}
