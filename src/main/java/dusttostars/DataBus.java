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
        return b == Electrical.station
                || b == Electrical.computer
                || b == Electrical.server
                || b == Electrical.dataCable;
    }

    static class Pool {
        long connected, online, cpu, gpu, bytes, watts, latency;
        boolean wired;
    }

    private static class Network {
        final Set<BlockPos> nodes = new HashSet<>(), servers = new HashSet<>();
        final Set<Long> chunks = new HashSet<>();
        Pool total;
        BlockPos firstStation, owner;
        long lastWork = Long.MIN_VALUE;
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
            if (block == Electrical.station
                    && (n.firstStation == null || pos.compareTo(n.firstStation) < 0))
                n.firstStation = pos;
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

    // Claims are made only after a successful power reservation. A station keeps
    // priority for the next tick, then relinquishes it automatically on a stall.
    boolean available(World w, BlockPos at) {
        Network n = members.get(at);
        long tick = w.getTotalWorldTime();
        return n == null || n.lastWork < tick - 1 || (n.lastWork != tick && at.equals(n.owner));
    }

    void claim(World w, BlockPos at) {
        Network n = members.get(at);
        n.owner = at;
        n.lastWork = w.getTotalWorldTime();
    }

    ResearchTile station(ComputerTile terminal) {
        World w = terminal.getWorld();
        BlockPos p = terminal.getPos();
        if (!terminal.online || terminal.isInvalid() || !w.isBlockLoaded(p) || terminal.server())
            return null;
        Network n = members.get(p);
        if (n == null) n = discover(w, p);
        BlockPos addr = n.lastWork >= w.getTotalWorldTime() - 1 ? n.owner : n.firstStation;
        if (addr == null || !w.isBlockLoaded(addr)) return null;
        TileEntity t = w.getTileEntity(addr);
        return t instanceof ResearchTile && !t.isInvalid() ? (ResearchTile) t : null;
    }

    boolean linked(ComputerTile terminal, ResearchTile station) {
        World w = terminal.getWorld();
        if (terminal.isInvalid()
                || !terminal.online
                || !w.isBlockLoaded(terminal.getPos())
                || terminal.server()
                || station.isInvalid()
                || station.getWorld() != w
                || !w.isBlockLoaded(station.getPos())) return false;
        Network n = members.get(terminal.getPos());
        if (n == null) n = discover(w, terminal.getPos());
        return n.nodes.contains(station.getPos()) && w.getTileEntity(station.getPos()) == station;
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
            p.latency = Math.max(p.latency, s.latency);
        }
        return n.total = p;
    }
}
